package com.Veyora.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProductImageRequest(
        @NotBlank(message = "Image path is required")
        @Size(max = 500, message = "Image path must not exceed 500 characters")
        String imageUrl,
        @NotBlank(message = "Image description is required")
        @Size(max = 180, message = "Image description must not exceed 180 characters")
        String altText,
        @Min(value = 0, message = "Display order cannot be negative")
        int displayOrder
) {}
