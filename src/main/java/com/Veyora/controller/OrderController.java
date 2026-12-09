package com.Veyora.controller;

import com.Veyora.dto.OrderResponse;
import com.Veyora.dto.UpdateOrderStatusRequest;
import com.Veyora.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final boolean allowDirectCheckout;

    public OrderController(OrderService orderService,
                           @Value("${orders.allow-direct-checkout:true}") boolean allowDirectCheckout) {
        this.orderService = orderService;
        this.allowDirectCheckout = allowDirectCheckout;
    }

    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse> checkout(Authentication authentication) {
        if (!allowDirectCheckout) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Direct demo checkout is disabled. Use the configured payment checkout.");
        }
        OrderResponse response = orderService.checkout(authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/my-orders")
    public ResponseEntity<List<OrderResponse>> getMyOrders(Authentication authentication) {
        return ResponseEntity.ok(orderService.getMyOrders(authentication.getName()));
    }

    @GetMapping("/admin/all")
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @PatchMapping("/admin/{orderId}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(@PathVariable Long orderId,
                                                             @Valid @RequestBody UpdateOrderStatusRequest request) {
        return ResponseEntity.ok(orderService.updateOrderStatus(orderId, request.status()));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long orderId,
                                                       Authentication authentication) {
        return ResponseEntity.ok(orderService.getOrderById(authentication.getName(), orderId));
    }
}
