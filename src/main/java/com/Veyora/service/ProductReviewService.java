package com.Veyora.service;

import com.Veyora.dto.ProductReviewRequest;
import com.Veyora.dto.ProductReviewResponse;
import com.Veyora.dto.ProductReviewSummaryResponse;
import com.Veyora.entity.Product;
import com.Veyora.entity.ProductReview;
import com.Veyora.entity.User;
import com.Veyora.exception.ResourceNotFoundException;
import com.Veyora.repository.ProductRepository;
import com.Veyora.repository.ProductReviewRepository;
import com.Veyora.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class ProductReviewService {

    private final ProductRepository productRepository;
    private final ProductReviewRepository productReviewRepository;
    private final UserRepository userRepository;

    public ProductReviewService(ProductRepository productRepository,
                                ProductReviewRepository productReviewRepository,
                                UserRepository userRepository) {
        this.productRepository = productRepository;
        this.productReviewRepository = productReviewRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public ProductReviewSummaryResponse getSummary(Long productId, String email) {
        productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));
        List<ProductReview> reviews = productReviewRepository.findByProduct_IdOrderByCreatedAtDescIdDesc(productId);
        List<ProductReviewResponse> items = reviews.stream().map(this::toResponse).toList();
        BigDecimal average = reviews.isEmpty() ? BigDecimal.ZERO.setScale(1)
                : BigDecimal.valueOf(reviews.stream().mapToInt(ProductReview::getRating).average().orElse(0))
                    .setScale(1, RoundingMode.HALF_UP);
        User user = userRepository.findByEmail(email).orElse(null);
        boolean canReview = user != null && "CUSTOMER".equals(user.getRole())
                && !productReviewRepository.existsByProduct_IdAndUser_Id(productId, user.getId());
        return new ProductReviewSummaryResponse(average, items.size(), canReview, items);
    }

    @Transactional
    public ProductReviewResponse create(Long productId, ProductReviewRequest request, String email) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User account was not found"));
        if (!"CUSTOMER".equals(user.getRole())) {
            throw new IllegalArgumentException("Only customer accounts can submit product reviews");
        }
        if (productReviewRepository.existsByProduct_IdAndUser_Id(productId, user.getId())) {
            throw new IllegalArgumentException("You have already reviewed this product");
        }

        ProductReview review = new ProductReview();
        review.setProduct(product);
        review.setUser(user);
        review.setRating(request.rating());
        review.setComment(request.comment().trim());
        return toResponse(productReviewRepository.save(review));
    }

    private ProductReviewResponse toResponse(ProductReview review) {
        String name = review.getUser().getName();
        String displayName = (name == null || name.isBlank()) ? "Veyora customer" : name;
        return new ProductReviewResponse(review.getId(), displayName, review.getRating(),
                review.getComment(), review.getCreatedAt());
    }
}
