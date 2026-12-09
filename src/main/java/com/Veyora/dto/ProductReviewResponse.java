package com.Veyora.dto;

import java.time.LocalDateTime;

public record ProductReviewResponse(
        Long id,
        String reviewerName,
        int rating,
        String comment,
        LocalDateTime createdAt
) {}
