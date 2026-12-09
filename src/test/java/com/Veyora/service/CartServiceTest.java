package com.Veyora.service;

import com.Veyora.dto.CartItemResponse;
import com.Veyora.entity.Cart;
import com.Veyora.entity.CartItem;
import com.Veyora.entity.Product;
import com.Veyora.entity.User;
import com.Veyora.repository.CartItemRepository;
import com.Veyora.repository.CartRepository;
import com.Veyora.repository.ProductRepository;
import com.Veyora.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock private CartRepository cartRepository;
    @Mock private CartItemRepository cartItemRepository;
    @Mock private ProductRepository productRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks private CartService cartService;

    @Test
    void addToCartIncreasesExistingQuantityAndCalculatesSubtotal() {
        User user = new User("Customer", "customer@example.com", "hash", "CUSTOMER");
        user.setId(7L);
        Product product = new Product("Wireless Headphones", "Bluetooth headphones",
                new BigDecimal("2499.99"), 10, null);
        product.setId(2L);
        Cart cart = new Cart(user);
        cart.setId(12L);
        CartItem existingItem = new CartItem(cart, product, 2);
        existingItem.setId(4L);

        when(userRepository.findByEmail("customer@example.com")).thenReturn(Optional.of(user));
        when(productRepository.findWithCategoryById(2L)).thenReturn(Optional.of(product));
        when(cartRepository.findByUser_Id(7L)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCart_IdAndProduct_Id(12L, 2L))
                .thenReturn(Optional.of(existingItem));
        when(cartItemRepository.save(any(CartItem.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CartItemResponse response = cartService.addToCart("customer@example.com", 2L, 1);

        assertEquals(3, response.quantity());
        assertEquals(new BigDecimal("7499.97"), response.subtotal());
        verify(cartItemRepository).save(existingItem);
    }

    @Test
    void addToCartRejectsQuantityAboveAvailableStock() {
        User user = new User("Customer", "customer@example.com", "hash", "CUSTOMER");
        user.setId(7L);
        Product product = new Product("USB-C Charger", "Fast charger",
                new BigDecimal("799.99"), 4, null);
        product.setId(3L);

        when(userRepository.findByEmail("customer@example.com")).thenReturn(Optional.of(user));
        when(productRepository.findWithCategoryById(3L)).thenReturn(Optional.of(product));

        assertThrows(IllegalArgumentException.class,
                () -> cartService.addToCart("customer@example.com", 3L, 5));
        verify(cartItemRepository, never()).save(any(CartItem.class));
    }

    @Test
    void updateCartItemCannotAccessAnotherUsersCart() {
        User user = new User("Customer", "customer@example.com", "hash", "CUSTOMER");
        user.setId(7L);
        Cart cart = new Cart(user);
        cart.setId(12L);

        when(userRepository.findByEmail("customer@example.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUser_Id(7L)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByIdAndCart_Id(99L, 12L)).thenReturn(Optional.empty());

        assertThrows(com.Veyora.exception.ResourceNotFoundException.class,
                () -> cartService.updateCartQuantity("customer@example.com", 99L, 2));
    }
}
