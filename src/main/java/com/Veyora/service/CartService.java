
package com.Veyora.service;

import com.Veyora.dto.CartItemResponse;
import com.Veyora.dto.CartTotalResponse;

import com.Veyora.entity.Cart;
import com.Veyora.entity.CartItem;
import com.Veyora.entity.Product;
import com.Veyora.entity.User;

import com.Veyora.exception.ResourceNotFoundException;

import com.Veyora.repository.CartItemRepository;
import com.Veyora.repository.CartRepository;
import com.Veyora.repository.ProductRepository;
import com.Veyora.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    // Constructor injection
    public CartService(
        CartRepository cartRepository,
        CartItemRepository cartItemRepository,
        ProductRepository productRepository,
        UserRepository userRepository) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    // ==========================================
    // ADD PRODUCT TO CART
    // ==========================================

    @Transactional
    public CartItemResponse addToCart(
        String email,
        Long productId,
        int quantity) {

        // 1. Validate quantity
        validateQuantity(quantity);

        // 2. Find logged-in customer
        User user = getUser(email);

        // 3. Find product
        Product product = productRepository
            .findWithCategoryById(productId)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Product not found with ID: " + productId));

        // 4. Check requested quantity BEFORE accessing cart repository
        if (quantity > product.getStock()) {
            throw new IllegalArgumentException(
                "Insufficient stock. Available stock: "
                    + product.getStock());
        }

        // 5. Find existing cart or create a new cart
        Cart cart = cartRepository.findByUser_Id(user.getId())
            .orElseGet(() ->
                cartRepository.save(new Cart(user)));

        // 6. Find existing product in cart
        CartItem item = cartItemRepository
            .findByCart_IdAndProduct_Id(
                cart.getId(),
                productId)
            .orElse(null);

        // 7. Calculate new quantity
        int newQuantity = quantity +
            (item == null ? 0 : item.getQuantity());

        // 8. Check combined quantity against available stock
        if (newQuantity > product.getStock()) {
            throw new IllegalArgumentException(
                "Insufficient stock. Available stock: "
                    + product.getStock());
        }

        // 9. Create or update cart item
        if (item == null) {
            item = new CartItem(cart, product, quantity);
        } else {
            item.setQuantity(newQuantity);
        }

        // 10. Save cart item
        CartItem saved = cartItemRepository.save(item);

        // 11. Return response
        return toCartItemResponse(saved);
    }

    // ==========================================
    // GET ALL CART ITEMS
    // ==========================================

    @Transactional(readOnly = true)
    public List<CartItemResponse> getCartItems(String email) {

        // Find customer
        User user = getUser(email);

        // Find customer's cart
        Cart cart = cartRepository.findByUser_Id(user.getId())
            .orElse(null);

        // Return empty list if cart does not exist
        if (cart == null) {
            return List.of();
        }

        // Retrieve and convert cart items
        return cartItemRepository
            .findByCart_IdOrderByIdAsc(cart.getId())
            .stream()
            .map(this::toCartItemResponse)
            .toList();
    }

    // ==========================================
    // GET CART TOTAL
    // ==========================================

    @Transactional(readOnly = true)
    public CartTotalResponse getCartTotal(String email) {

        // Find customer
        User user = getUser(email);

        // Find customer's cart
        Cart cart = cartRepository.findByUser_Id(user.getId())
            .orElse(null);

        // Return zero if cart does not exist
        if (cart == null) {
            return new CartTotalResponse(
                0,
                BigDecimal.ZERO.setScale(2)
            );
        }

        int totalItems = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;

        // Calculate total quantity and amount
        for (CartItem item :
            cartItemRepository.findByCart_IdOrderByIdAsc(
                cart.getId())) {

            totalItems += item.getQuantity();

            BigDecimal itemSubtotal = subtotal(
                item.getProduct().getPrice(),
                item.getQuantity()
            );

            totalAmount = totalAmount.add(itemSubtotal);
        }

        // Return final cart total
        return new CartTotalResponse(
            totalItems,
            totalAmount.setScale(2, RoundingMode.HALF_UP)
        );
    }

    // ==========================================
    // UPDATE CART ITEM QUANTITY
    // ==========================================

    @Transactional
    public CartItemResponse updateCartQuantity(
        String email,
        Long cartItemId,
        int quantity) {

        // Validate quantity
        validateQuantity(quantity);

        // Find customer
        User user = getUser(email);

        // Find customer's cart
        Cart cart = cartRepository.findByUser_Id(user.getId())
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Shopping cart not found"));

        // Find item only inside this customer's cart
        CartItem item = cartItemRepository
            .findByIdAndCart_Id(
                cartItemId,
                cart.getId())
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Cart item not found with ID: "
                        + cartItemId));

        // Get product
        Product product = item.getProduct();

        // Check available stock
        if (quantity > product.getStock()) {
            throw new IllegalArgumentException(
                "Insufficient stock. Available stock: "
                    + product.getStock());
        }

        // Update quantity
        item.setQuantity(quantity);

        // Save updated item
        CartItem saved = cartItemRepository.save(item);

        // Return updated response
        return toCartItemResponse(saved);
    }

    // ==========================================
    // REMOVE PRODUCT FROM CART
    // ==========================================

    @Transactional
    public void removeCartItem(
        String email,
        Long cartItemId) {

        // Find customer
        User user = getUser(email);

        // Find customer's cart
        Cart cart = cartRepository.findByUser_Id(user.getId())
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Shopping cart not found"));

        // Find item only inside customer's cart
        CartItem item = cartItemRepository
            .findByIdAndCart_Id(
                cartItemId,
                cart.getId())
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Cart item not found with ID: "
                        + cartItemId));

        // Delete item
        cartItemRepository.delete(item);
    }

    // ==========================================
    // FIND CUSTOMER
    // ==========================================

    private User getUser(String email) {

        return userRepository.findByEmail(email)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "User not found"));
    }

    // ==========================================
    // VALIDATE QUANTITY
    // ==========================================

    private void validateQuantity(int quantity) {

        if (quantity < 1) {
            throw new IllegalArgumentException(
                "Quantity must be at least 1");
        }
    }

    // ==========================================
    // CALCULATE SUBTOTAL
    // ==========================================

    private BigDecimal subtotal(
        BigDecimal price,
        int quantity) {

        return price
            .multiply(BigDecimal.valueOf(quantity))
            .setScale(2, RoundingMode.HALF_UP);
    }

    // ==========================================
    // CONVERT CART ITEM TO DTO
    // ==========================================

    private CartItemResponse toCartItemResponse(
        CartItem item) {

        BigDecimal itemSubtotal = subtotal(
            item.getProduct().getPrice(),
            item.getQuantity()
        );

        return new CartItemResponse(
            item.getId(),
            item.getProduct().getId(),
            item.getProduct().getName(),
            item.getProduct().getPrice(),
            item.getQuantity(),
            itemSubtotal
        );
    }
}
