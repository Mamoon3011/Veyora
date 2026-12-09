package com.Veyora.controller;

import com.Veyora.dto.ProductReviewRequest;
import com.Veyora.dto.ProductReviewResponse;
import com.Veyora.dto.ProductReviewSummaryResponse;
import com.Veyora.service.ProductReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reviews")
public class ProductReviewController {

    private final ProductReviewService productReviewService;

    public ProductReviewController(ProductReviewService productReviewService) {
        this.productReviewService = productReviewService;
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ProductReviewSummaryResponse> getProductReviews(@PathVariable Long productId,
                                                                            Authentication authentication) {
        return ResponseEntity.ok(productReviewService.getSummary(productId, authentication.getName()));
    }

    @PostMapping("/{productId}")
    public ResponseEntity<ProductReviewResponse> createProductReview(@PathVariable Long productId,
                                                                      @Valid @RequestBody ProductReviewRequest request,
                                                                      Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productReviewService.create(productId, request, authentication.getName()));
    }
}
