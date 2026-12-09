package com.Veyora.controller;

import com.Veyora.dto.CartItemResponse;
import com.Veyora.dto.CartTotalResponse;
import com.Veyora.service.CartService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @PostMapping("/items")
    public ResponseEntity<CartItemResponse> addToCart(@RequestParam Long productId,
                                                       @RequestParam int quantity,
                                                       Authentication authentication) {
        CartItemResponse response = cartService.addToCart(authentication.getName(), productId, quantity);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/items")
    public ResponseEntity<List<CartItemResponse>> getCartItems(Authentication authentication) {
        return ResponseEntity.ok(cartService.getCartItems(authentication.getName()));
    }

    @GetMapping("/total")
    public ResponseEntity<CartTotalResponse> getCartTotal(Authentication authentication) {
        return ResponseEntity.ok(cartService.getCartTotal(authentication.getName()));
    }

    @PutMapping("/items/{cartItemId}")
    public ResponseEntity<CartItemResponse> updateCartQuantity(@PathVariable Long cartItemId,
                                                                @RequestParam int quantity,
                                                                Authentication authentication) {
        return ResponseEntity.ok(cartService.updateCartQuantity(authentication.getName(), cartItemId, quantity));
    }

    @DeleteMapping("/items/{cartItemId}")
    public ResponseEntity<Void> removeCartItem(@PathVariable Long cartItemId, Authentication authentication) {
        cartService.removeCartItem(authentication.getName(), cartItemId);
        return ResponseEntity.noContent().build();
    }
}
