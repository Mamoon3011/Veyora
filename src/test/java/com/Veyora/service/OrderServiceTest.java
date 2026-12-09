package com.Veyora.service;

import com.Veyora.dto.OrderResponse;
import com.Veyora.entity.Cart;
import com.Veyora.entity.CartItem;
import com.Veyora.entity.Order;
import com.Veyora.entity.OrderItem;
import com.Veyora.entity.OrderStatus;
import com.Veyora.entity.Product;
import com.Veyora.entity.User;
import com.Veyora.repository.CartItemRepository;
import com.Veyora.repository.CartRepository;
import com.Veyora.repository.OrderRepository;
import com.Veyora.repository.ProductRepository;
import com.Veyora.repository.UserRepository;
import org.springframework.context.ApplicationEventPublisher;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private CartRepository cartRepository;
    @Mock private CartItemRepository cartItemRepository;
    @Mock private ProductRepository productRepository;
    @Mock private UserRepository userRepository;
    @Mock private ApplicationEventPublisher eventPublisher;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderRepository, cartRepository, cartItemRepository,
                productRepository, userRepository, eventPublisher, new SimpleMeterRegistry());
    }

    @Test
    void checkoutCreatesOrderReducesStockAndClearsCart() {
        User user = new User("Customer", "customer@example.com", "hash", "CUSTOMER");
        user.setId(7L);
        Cart cart = new Cart(user);
        cart.setId(12L);
        Product product = new Product("Wireless Headphones", "Bluetooth headphones",
                new BigDecimal("2499.99"), 20, null);
        product.setId(2L);
        CartItem cartItem = new CartItem(cart, product, 2);
        cartItem.setId(5L);
        List<CartItem> cartItems = List.of(cartItem);

        when(userRepository.findByEmail("customer@example.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUser_Id(7L)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCart_IdOrderByIdAsc(12L)).thenReturn(cartItems);
        when(productRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);
        when(orderRepository.saveAndFlush(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(101L);
            return order;
        });

        OrderResponse response = orderService.checkout("customer@example.com");

        assertEquals(101L, response.orderId());
        assertEquals(OrderStatus.PLACED.name(), response.status());
        assertEquals(new BigDecimal("4999.98"), response.totalAmount());
        assertEquals(18, product.getStock());
        assertEquals(1, response.items().size());
        verify(cartItemRepository).deleteAll(cartItems);
    }

    @Test
    void checkoutRejectsInsufficientStockWithoutCreatingOrder() {
        User user = new User("Customer", "customer@example.com", "hash", "CUSTOMER");
        user.setId(7L);
        Cart cart = new Cart(user);
        cart.setId(12L);
        Product product = new Product("USB-C Charger", "Fast charger",
                new BigDecimal("799.99"), 1, null);
        product.setId(3L);
        CartItem cartItem = new CartItem(cart, product, 2);

        when(userRepository.findByEmail("customer@example.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUser_Id(7L)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCart_IdOrderByIdAsc(12L)).thenReturn(List.of(cartItem));
        when(productRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(product));

        assertThrows(IllegalArgumentException.class,
                () -> orderService.checkout("customer@example.com"));
        assertEquals(1, product.getStock());
        verify(orderRepository, never()).saveAndFlush(any(Order.class));
        verify(cartItemRepository, never()).deleteAll(List.of(cartItem));
    }

    @Test
    void cancellingProcessingOrderRestoresStock() {
        Product product = new Product("Wireless Headphones", "Bluetooth headphones",
                new BigDecimal("2499.99"), 18, null);
        product.setId(2L);
        Order order = new Order();
        order.setId(101L);
        order.setUser(new User("Customer", "customer@example.com", "hash", "CUSTOMER"));
        order.setOrderDate(java.time.LocalDateTime.now());
        order.setStatus(OrderStatus.PROCESSING);
        order.setTotalAmount(new BigDecimal("4999.98"));
        order.addItem(new OrderItem(order, product, "Wireless Headphones", 2,
                new BigDecimal("2499.99")));

        when(orderRepository.findWithItemsById(101L)).thenReturn(Optional.of(order));
        when(productRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(product));
        when(productRepository.save(product)).thenReturn(product);
        when(orderRepository.save(order)).thenReturn(order);

        OrderResponse response = orderService.updateOrderStatus(101L, OrderStatus.CANCELLED);

        assertEquals(OrderStatus.CANCELLED.name(), response.status());
        assertEquals(20, product.getStock());
        verify(productRepository).save(product);
    }

    @Test
    void shippedOrderCannotBeCancelled() {
        Order order = new Order();
        order.setId(101L);
        order.setOrderDate(java.time.LocalDateTime.now());
        order.setStatus(OrderStatus.SHIPPED);
        order.setTotalAmount(new BigDecimal("100.00"));

        when(orderRepository.findWithItemsById(101L)).thenReturn(Optional.of(order));

        assertThrows(IllegalArgumentException.class,
                () -> orderService.updateOrderStatus(101L, OrderStatus.CANCELLED));
        verify(orderRepository, never()).save(any(Order.class));
    }
}
