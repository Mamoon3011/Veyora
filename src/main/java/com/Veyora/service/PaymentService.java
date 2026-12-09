
package com.Veyora.service;

import com.Veyora.dto.OrderResponse;
import com.Veyora.dto.PaymentAdminResponse;
import com.Veyora.dto.PaymentOrderResponse;
import com.Veyora.dto.PaymentReconciliationRequest;
import com.Veyora.dto.PaymentVerificationRequest;
import com.Veyora.entity.*;
import com.Veyora.exception.InvalidPaymentException;
import com.Veyora.exception.PaymentGatewayUnavailableException;
import com.Veyora.exception.PaymentReconciliationException;
import com.Veyora.exception.ResourceNotFoundException;
import com.Veyora.repository.*;
import com.razorpay.Entity;
import com.razorpay.Payment;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    private final ObjectProvider<RazorpayClient> razorpayClientProvider;
    private final PaymentAttemptRepository paymentAttemptRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final OrderService orderService;
    private final OrderRepository orderRepository;
    private final String keyId;
    private final String keySecret;

    public PaymentService(ObjectProvider<RazorpayClient> razorpayClientProvider,
                          PaymentAttemptRepository paymentAttemptRepository,
                          UserRepository userRepository,
                          CartRepository cartRepository,
                          CartItemRepository cartItemRepository,
                          ProductRepository productRepository,
                          OrderService orderService,
                          OrderRepository orderRepository,
                          @Value("${razorpay.key-id:}") String keyId,
                          @Value("${razorpay.key-secret:}") String keySecret) {
        this.razorpayClientProvider = razorpayClientProvider;
        this.paymentAttemptRepository = paymentAttemptRepository;
        this.userRepository = userRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.orderService = orderService;
        this.orderRepository = orderRepository;
        this.keyId = keyId;
        this.keySecret = keySecret;
    }

    public PaymentOrderResponse createPaymentOrder(String email) {
        RazorpayClient client = requireClient();
        User user = getUser(email);

        Cart cart = cartRepository.findByUser_Id(user.getId())
            .orElseThrow(() ->
                new IllegalArgumentException("Your shopping cart is empty"));

        List<CartItem> cartItems =
            cartItemRepository.findByCart_IdOrderByIdAsc(cart.getId());

        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException("Your shopping cart is empty");
        }

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : cartItems) {
            Product product = productRepository.findById(item.getProduct().getId())
                .orElseThrow(() ->
                    new ResourceNotFoundException("A cart product no longer exists"));

            if (item.getQuantity() < 1 || item.getQuantity() > product.getStock()) {
                throw new IllegalArgumentException(
                    "Insufficient stock for product: " + product.getName());
            }

            total = total.add(
                product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
            );
        }

        total = total.setScale(2, RoundingMode.HALF_UP);

        long amountPaise = total.movePointRight(2).longValueExact();

        if (amountPaise < 100) {
            throw new IllegalArgumentException(
                "The minimum Razorpay order amount is INR 1.00");
        }

        String receipt = "vyr_" +
            UUID.randomUUID().toString().replace("-", "").substring(0, 20);

        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amountPaise);
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", receipt);

        JSONObject notes = new JSONObject();
        notes.put("customer_email", user.getEmail());
        notes.put("application", "Veyora");

        orderRequest.put("notes", notes);

        try {
            com.razorpay.Order gatewayOrder =
                client.orders.create(orderRequest);

            PaymentAttempt attempt = new PaymentAttempt();

            attempt.setUser(user);
            attempt.setRazorpayOrderId(razorpayText(gatewayOrder, "id"));
            attempt.setAmountPaise(amountPaise);
            attempt.setCurrency("INR");
            attempt.setStatus(PaymentAttemptStatus.CREATED);

            attempt = paymentAttemptRepository.save(attempt);

            return new PaymentOrderResponse(
                attempt.getId(),
                attempt.getRazorpayOrderId(),
                keyId,
                amountPaise,
                "INR",
                "Veyora"
            );

        } catch (RazorpayException exception) {
            throw new PaymentGatewayUnavailableException(
                "Razorpay could not create a payment order", exception);
        }
    }

    public OrderResponse verifyPayment(
        String email,
        PaymentVerificationRequest request) {

        PaymentAttempt attempt =
            paymentAttemptRepository.findByRazorpayOrderIdAndUser_Email(
                    request.razorpayOrderId(), email)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Payment attempt not found"));

        if (attempt.getStatus() == PaymentAttemptStatus.PAID
            && attempt.getLocalOrderId() != null) {

            return orderService.getOrderById(
                email, attempt.getLocalOrderId());
        }

        if (attempt.getStatus() == PaymentAttemptStatus.REFUND_REQUIRED
            || attempt.getStatus() == PaymentAttemptStatus.REFUNDED) {

            throw new PaymentReconciliationException(
                "This payment requires support review and cannot be processed again");
        }

        RazorpayClient client = requireClient();

        JSONObject signatureData = new JSONObject();
        signatureData.put("razorpay_order_id", request.razorpayOrderId());
        signatureData.put("razorpay_payment_id", request.razorpayPaymentId());
        signatureData.put("razorpay_signature", request.razorpaySignature());

        try {
            // Step 1: Verify Razorpay payment signature.
            if (!Utils.verifyPaymentSignature(signatureData, keySecret)) {
                throw new InvalidPaymentException(
                    "Razorpay payment signature is invalid");
            }

            // Step 2: Fetch payment details directly from Razorpay.
            Payment gatewayPayment =
                client.payments.fetch(request.razorpayPaymentId());

            // FIX: Read Razorpay generic Entity fields safely.
            String gatewayOrderId =
                razorpayText(gatewayPayment, "order_id");

            String gatewayStatus =
                razorpayText(gatewayPayment, "status");

            Object amountValue = gatewayPayment.get("amount");

            if (!(amountValue instanceof Number amountNumber)) {
                throw new InvalidPaymentException(
                    "Razorpay returned an invalid payment amount");
            }

            long gatewayAmount = amountNumber.longValue();

            String gatewayCurrency =
                razorpayText(gatewayPayment, "currency");

            // Step 3: Validate payment details.
            if (!request.razorpayOrderId().equals(gatewayOrderId)
                || !"captured".equalsIgnoreCase(gatewayStatus)
                || gatewayAmount != attempt.getAmountPaise()
                || !attempt.getCurrency().equalsIgnoreCase(gatewayCurrency)) {

                attempt.setStatus(PaymentAttemptStatus.FAILED);
                attempt.setRazorpayPaymentId(request.razorpayPaymentId());

                paymentAttemptRepository.save(attempt);

                throw new InvalidPaymentException(
                    "Payment is not captured for the expected amount and order");
            }

        } catch (RazorpayException exception) {
            throw new PaymentGatewayUnavailableException(
                "Could not verify payment with Razorpay", exception);
        }

        // Step 4: Check whether the customer's cart amount has changed.
        BigDecimal currentCartAmount =
            calculateCurrentCartAmount(email);

        long currentCartPaise =
            currentCartAmount.movePointRight(2).longValueExact();

        if (currentCartPaise != attempt.getAmountPaise()) {

            markRefundRequired(
                attempt, request.razorpayPaymentId());

            throw new PaymentReconciliationException(
                "Payment was captured, but the cart changed after payment initiation. " +
                    "An administrator must issue a refund.");
        }

        try {
            // Step 5: Create Veyora order.
            BigDecimal expectedAmount =
                BigDecimal.valueOf(attempt.getAmountPaise(), 2);

            OrderResponse order =
                orderService.checkout(email, expectedAmount);

            // Step 6: Update payment attempt.
            attempt.setRazorpayPaymentId(request.razorpayPaymentId());
            attempt.setLocalOrderId(order.orderId());
            attempt.setStatus(PaymentAttemptStatus.PAID);

            paymentAttemptRepository.save(attempt);

            return order;

        } catch (PaymentReconciliationException exception) {

            markRefundRequired(
                attempt, request.razorpayPaymentId());

            throw exception;

        } catch (RuntimeException exception) {

            markRefundRequired(
                attempt, request.razorpayPaymentId());

            throw new PaymentReconciliationException(
                "Payment was captured but checkout could not be completed. " +
                    "An administrator must review or refund this payment.");
        }
    }

    public List<PaymentAdminResponse> getRefundRequiredPayments() {

        return paymentAttemptRepository
            .findByStatusOrderByCreatedAtAsc(
                PaymentAttemptStatus.REFUND_REQUIRED)
            .stream()
            .map(this::toAdminResponse)
            .toList();
    }

    /**
     * Lists CREATED payment attempts for administrator reconciliation.
     */
    public List<PaymentAdminResponse> getPendingReconciliationPayments() {

        return paymentAttemptRepository
            .findByStatusOrderByCreatedAtAsc(PaymentAttemptStatus.CREATED)
            .stream()
            .filter(attempt -> attempt.getLocalOrderId() == null)
            .map(this::toAdminResponse)
            .toList();
    }

    /**
     * Links an already-created Veyora order to an already-captured payment.
     * This method does not create another order or reduce stock.
     */
    @Transactional
    public PaymentAdminResponse reconcileCapturedPayment(
        Long paymentAttemptId,
        PaymentReconciliationRequest request) {

        PaymentAttempt attempt =
            paymentAttemptRepository.findWithUserById(paymentAttemptId)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Payment attempt not found"));

        if (attempt.getStatus() == PaymentAttemptStatus.PAID
            && request.razorpayPaymentId().equals(attempt.getRazorpayPaymentId())
            && request.localOrderId().equals(attempt.getLocalOrderId())) {

            return toAdminResponse(attempt);
        }

        if (attempt.getStatus() != PaymentAttemptStatus.CREATED
            || attempt.getLocalOrderId() != null) {

            throw new PaymentReconciliationException(
                "Only an unlinked CREATED payment attempt can be reconciled. " +
                    "Current status: " + attempt.getStatus());
        }

        PaymentAttempt paymentAlreadyUsed =
            paymentAttemptRepository
                .findByRazorpayPaymentId(request.razorpayPaymentId())
                .orElse(null);

        if (paymentAlreadyUsed != null
            && !paymentAlreadyUsed.getId().equals(attempt.getId())) {

            throw new PaymentReconciliationException(
                "This Razorpay payment ID is already linked to another payment attempt");
        }

        PaymentAttempt orderAlreadyLinked =
            paymentAttemptRepository
                .findByLocalOrderId(request.localOrderId())
                .orElse(null);

        if (orderAlreadyLinked != null
            && !orderAlreadyLinked.getId().equals(attempt.getId())) {

            throw new PaymentReconciliationException(
                "This Veyora order is already linked to another payment attempt");
        }

        Order existingOrder =
            orderRepository.findWithItemsById(request.localOrderId())
                .orElseThrow(() ->
                    new ResourceNotFoundException("Existing Veyora order not found"));

        if (!existingOrder.getUser().getId().equals(attempt.getUser().getId())) {
            throw new PaymentReconciliationException(
                "The payment attempt and Veyora order belong to different customers");
        }

        if (existingOrder.getStatus() == OrderStatus.CANCELLED) {
            throw new PaymentReconciliationException(
                "A cancelled Veyora order cannot be linked to a captured payment");
        }

        long existingOrderAmountPaise =
            existingOrder.getTotalAmount().movePointRight(2).longValueExact();

        if (existingOrderAmountPaise != attempt.getAmountPaise()
            || !"INR".equalsIgnoreCase(attempt.getCurrency())) {

            throw new PaymentReconciliationException(
                "The existing Veyora order amount or currency does not match the payment attempt");
        }

        RazorpayClient client = requireClient();

        try {
            Payment gatewayPayment =
                client.payments.fetch(request.razorpayPaymentId());

            // FIX: Safely read all String fields from Razorpay Entity.
            String gatewayPaymentId =
                razorpayText(gatewayPayment, "id");

            String gatewayOrderId =
                razorpayText(gatewayPayment, "order_id");

            String gatewayStatus =
                razorpayText(gatewayPayment, "status");

            Object amountValue =
                gatewayPayment.get("amount");

            if (!(amountValue instanceof Number amountNumber)) {
                throw new PaymentReconciliationException(
                    "Razorpay returned an invalid payment amount");
            }

            long gatewayAmountPaise =
                amountNumber.longValue();

            String gatewayCurrency =
                razorpayText(gatewayPayment, "currency");

            if (!request.razorpayPaymentId().equals(gatewayPaymentId)
                || !attempt.getRazorpayOrderId().equals(gatewayOrderId)
                || !"captured".equalsIgnoreCase(gatewayStatus)
                || gatewayAmountPaise != attempt.getAmountPaise()
                || !attempt.getCurrency().equalsIgnoreCase(gatewayCurrency)) {

                throw new PaymentReconciliationException(
                    "Razorpay payment details do not match this captured Veyora payment attempt");
            }

        } catch (RazorpayException exception) {

            throw new PaymentGatewayUnavailableException(
                "Could not fetch the payment from Razorpay. " +
                    "No local payment data was changed",
                exception);
        }

        attempt.setRazorpayPaymentId(request.razorpayPaymentId());
        attempt.setLocalOrderId(existingOrder.getId());
        attempt.setStatus(PaymentAttemptStatus.PAID);

        return toAdminResponse(
            paymentAttemptRepository.save(attempt));
    }

    public PaymentAdminResponse refundPayment(Long paymentAttemptId) {

        PaymentAttempt attempt =
            paymentAttemptRepository.findWithUserById(paymentAttemptId)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Payment attempt not found"));

        if (attempt.getStatus() != PaymentAttemptStatus.REFUND_REQUIRED
            || attempt.getRazorpayPaymentId() == null) {

            throw new IllegalArgumentException(
                "Only captured payments marked REFUND_REQUIRED can be refunded");
        }

        try {
            JSONObject refundRequest = new JSONObject();

            refundRequest.put("amount", attempt.getAmountPaise());
            refundRequest.put("speed", "normal");
            refundRequest.put("receipt", "refund_veyora_" + attempt.getId());

            JSONObject notes = new JSONObject();
            notes.put("reason", "Veyora checkout reconciliation");

            refundRequest.put("notes", notes);

            com.razorpay.Refund refund =
                requireClient().payments.refund(
                    attempt.getRazorpayPaymentId(), refundRequest);

            // FIX: Safely read refund ID.
            attempt.setRefundId(razorpayText(refund, "id"));
            attempt.setStatus(PaymentAttemptStatus.REFUNDED);

            return toAdminResponse(
                paymentAttemptRepository.save(attempt));

        } catch (RazorpayException exception) {

            throw new PaymentGatewayUnavailableException(
                "Razorpay refund could not be created", exception);
        }
    }

    private BigDecimal calculateCurrentCartAmount(String email) {

        User user = getUser(email);

        Cart cart = cartRepository.findByUser_Id(user.getId())
            .orElseThrow(() ->
                new IllegalArgumentException("Your shopping cart is empty"));

        List<CartItem> items =
            cartItemRepository.findByCart_IdOrderByIdAsc(cart.getId());

        if (items.isEmpty()) {
            throw new IllegalArgumentException("Your shopping cart is empty");
        }

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : items) {

            Product product = productRepository.findById(item.getProduct().getId())
                .orElseThrow(() ->
                    new ResourceNotFoundException("Cart product not found"));

            total = total.add(
                product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
            );
        }

        return total.setScale(2, RoundingMode.HALF_UP);
    }

    private void markRefundRequired(
        PaymentAttempt attempt,
        String paymentId) {

        attempt.setRazorpayPaymentId(paymentId);
        attempt.setStatus(PaymentAttemptStatus.REFUND_REQUIRED);

        paymentAttemptRepository.save(attempt);
    }

    private User getUser(String email) {

        return userRepository.findByEmail(email)
            .orElseThrow(() ->
                new ResourceNotFoundException("User not found"));
    }

    private RazorpayClient requireClient() {

        RazorpayClient client =
            razorpayClientProvider.getIfAvailable();

        if (client == null || keyId.isBlank() || keySecret.isBlank()) {

            throw new PaymentGatewayUnavailableException(
                "Payment gateway is not configured. " +
                    "Set RAZORPAY_ENABLED, RAZORPAY_KEY_ID and RAZORPAY_KEY_SECRET.");
        }

        return client;
    }

    /**
     * Safely reads fields from Razorpay SDK Entity objects.
     *
     * Razorpay Entity#get(String) is a generic method.
     * Reading through Object prevents Java from inferring char[]
     * when String.valueOf() overloads are involved.
     */
    private String razorpayText(Entity entity, String key) {

        Object value = entity.get(key);

        return value == null ? "" : value.toString();
    }

    private PaymentAdminResponse toAdminResponse(
        PaymentAttempt attempt) {

        return new PaymentAdminResponse(
            attempt.getId(),
            attempt.getUser().getEmail(),
            attempt.getRazorpayOrderId(),
            attempt.getRazorpayPaymentId(),
            attempt.getAmountPaise(),
            attempt.getCurrency(),
            attempt.getStatus(),
            attempt.getLocalOrderId(),
            attempt.getRefundId(),
            attempt.getCreatedAt()
        );
    }
}
