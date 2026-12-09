package com.Veyora.service;

import com.Veyora.dto.OrderItemResponse;
import com.Veyora.dto.OrderResponse;
import com.Veyora.entity.*;
import com.Veyora.event.OrderPlacedEvent;
import com.Veyora.event.OrderStatusUpdatedEvent;
import com.Veyora.exception.ResourceNotFoundException;
import com.Veyora.exception.PaymentReconciliationException;
import com.Veyora.repository.CartItemRepository;
import com.Veyora.repository.CartRepository;
import com.Veyora.repository.OrderRepository;
import com.Veyora.repository.ProductRepository;
import com.Veyora.repository.UserRepository;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final MeterRegistry meterRegistry;

    public OrderService(OrderRepository orderRepository, CartRepository cartRepository,
                        CartItemRepository cartItemRepository, ProductRepository productRepository,
                        UserRepository userRepository, ApplicationEventPublisher eventPublisher,
                        MeterRegistry meterRegistry) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.eventPublisher = eventPublisher;
        this.meterRegistry = meterRegistry;
    }

    @Transactional
    public OrderResponse checkout(String email) {
        return checkoutInternal(email, null);
    }

    @Transactional
    public OrderResponse checkout(String email, BigDecimal expectedTotal) {
        return checkoutInternal(email, expectedTotal);
    }

    private OrderResponse checkoutInternal(String email, BigDecimal expectedTotal) {
        User user = getUser(email);
        Cart cart = cartRepository.findByUser_Id(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Your shopping cart is empty"));
        List<CartItem> cartItems = cartItemRepository.findByCart_IdOrderByIdAsc(cart.getId());
        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("Your shopping cart is empty");
        }

        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PLACED);
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {
            Long productId = cartItem.getProduct().getId();
            Product product = productRepository.findByIdForUpdate(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));
            int quantity = cartItem.getQuantity();
            if (quantity < 1) {
                throw new IllegalArgumentException("Invalid cart quantity for " + product.getName());
            }
            if (quantity > product.getStock()) {
                throw new IllegalArgumentException("Insufficient stock for product: " + product.getName());
            }

            BigDecimal unitPrice = product.getPrice().setScale(2, RoundingMode.HALF_UP);
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
            totalAmount = totalAmount.add(lineTotal);

            order.addItem(new OrderItem(order, product, product.getName(), quantity, unitPrice));
            product.setStock(product.getStock() - quantity);
            productRepository.save(product);
        }

        totalAmount = totalAmount.setScale(2, RoundingMode.HALF_UP);
        if (expectedTotal != null && totalAmount.compareTo(expectedTotal.setScale(2, RoundingMode.HALF_UP)) != 0) {
            throw new PaymentReconciliationException(
                    "The cart total changed before the paid order could be created. The captured payment has been flagged for refund review.");
        }

        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.saveAndFlush(order);
        cartItemRepository.deleteAll(cartItems);
        OrderResponse response = toResponse(savedOrder);
        meterRegistry.counter("veyora.orders.placed").increment();
        eventPublisher.publishEvent(new OrderPlacedEvent(user.getEmail(), response));
        return response;
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(String email) {
        User user = getUser(email);
        return orderRepository.findByUser_IdOrderByOrderDateDesc(user.getId())
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(String email, Long orderId) {
        User user = getUser(email);
        Order order = orderRepository.findByUser_IdAndId(user.getId(), orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAllByOrderByOrderDateDesc()
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("Order status is required");
        }
        Order order = orderRepository.findWithItemsById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));
        OrderStatus current = order.getStatus();
        if (current == newStatus) return toResponse(order);
        if (!isAllowedStatusTransition(current, newStatus)) {
            throw new IllegalArgumentException("Order status cannot change from " + current + " to " + newStatus);
        }
        if (newStatus == OrderStatus.CANCELLED) {
            for (OrderItem item : order.getItems()) {
                Product product = productRepository.findByIdForUpdate(item.getProduct().getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Product not found for order item"));
                product.setStock(product.getStock() + item.getQuantity());
                productRepository.save(product);
            }
        }
        order.setStatus(newStatus);
        Order savedOrder = orderRepository.save(order);
        OrderResponse response = toResponse(savedOrder);
        eventPublisher.publishEvent(new OrderStatusUpdatedEvent(order.getUser().getEmail(), response));
        meterRegistry.counter("veyora.orders.status.changed", "status", newStatus.name()).increment();
        return response;
    }

    private boolean isAllowedStatusTransition(OrderStatus current, OrderStatus next) {
        return switch (current) {
            case PLACED -> next == OrderStatus.CONFIRMED || next == OrderStatus.CANCELLED;
            case CONFIRMED -> next == OrderStatus.PROCESSING || next == OrderStatus.CANCELLED;
            case PROCESSING -> next == OrderStatus.SHIPPED || next == OrderStatus.CANCELLED;
            case SHIPPED -> next == OrderStatus.DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(item -> new OrderItemResponse(
                        item.getProduct().getId(), item.getProductName(), item.getQuantity(), item.getUnitPrice(),
                        item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())).setScale(2, RoundingMode.HALF_UP)))
                .toList();
        return new OrderResponse(order.getId(), order.getOrderDate(), order.getStatus().name(), order.getTotalAmount(), items);
    }
}
