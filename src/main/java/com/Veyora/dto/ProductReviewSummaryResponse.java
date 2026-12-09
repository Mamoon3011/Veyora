package com.Veyora.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProductReviewSummaryResponse(
        BigDecimal averageRating,
        int totalReviews,
        boolean canReview,
        List<ProductReviewResponse> reviews
) {}
