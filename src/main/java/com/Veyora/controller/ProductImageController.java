package com.Veyora.controller;

import com.Veyora.dto.ProductImageRequest;
import com.Veyora.dto.ProductImageResponse;
import com.Veyora.service.ProductImageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/products/{productId}/images")
public class ProductImageController {

    private final ProductImageService productImageService;

    public ProductImageController(ProductImageService productImageService) {
        this.productImageService = productImageService;
    }

    @GetMapping
    public ResponseEntity<List<ProductImageResponse>> getImages(@PathVariable Long productId) {
        return ResponseEntity.ok(productImageService.findImages(productId));
    }

    @PostMapping
    public ResponseEntity<ProductImageResponse> addImage(@PathVariable Long productId,
                                                          @Valid @RequestBody ProductImageRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productImageService.addImage(productId, request));
    }
}
