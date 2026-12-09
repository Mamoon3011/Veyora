package com.Veyora.service;

import com.Veyora.dto.ProductImageRequest;
import com.Veyora.dto.ProductImageResponse;
import com.Veyora.entity.Product;
import com.Veyora.entity.ProductImage;
import com.Veyora.exception.ResourceNotFoundException;
import com.Veyora.repository.ProductImageRepository;
import com.Veyora.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProductImageService {

    private final ProductRepository productRepository;
    private final ProductImageRepository productImageRepository;

    public ProductImageService(ProductRepository productRepository, ProductImageRepository productImageRepository) {
        this.productRepository = productRepository;
        this.productImageRepository = productImageRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductImageResponse> findImages(Long productId) {
        Product product = productRepository.findWithCategoryById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));
        List<ProductImageResponse> response = new ArrayList<>();
        if (product.getImageUrl() != null && !product.getImageUrl().isBlank()) {
            response.add(new ProductImageResponse(null, product.getImageUrl(), product.getName(), 0));
        }
        productImageRepository.findByProduct_IdOrderByDisplayOrderAscIdAsc(productId).forEach(image -> {
            boolean duplicate = response.stream().anyMatch(existing -> existing.imageUrl().equals(image.getImageUrl()));
            if (!duplicate) {
                response.add(new ProductImageResponse(image.getId(), image.getImageUrl(), image.getAltText(), image.getDisplayOrder()));
            }
        });
        return response;
    }

    @Transactional
    public ProductImageResponse addImage(Long productId, ProductImageRequest request) {
        Product product = productRepository.findWithCategoryById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));
        String path = request.imageUrl().trim();
        if (!(path.startsWith("/") && !path.startsWith("//")) && !path.startsWith("https://") && !path.startsWith("http://")) {
            throw new IllegalArgumentException("Image path must be a local absolute path or an HTTP(S) URL");
        }
        boolean alreadyExists = productImageRepository.findByProduct_IdOrderByDisplayOrderAscIdAsc(productId)
                .stream().anyMatch(image -> image.getImageUrl().equals(path));
        if (alreadyExists || (product.getImageUrl() != null && product.getImageUrl().equals(path))) {
            throw new IllegalArgumentException("This image is already attached to the product");
        }
        ProductImage image = new ProductImage();
        image.setProduct(product);
        image.setImageUrl(path);
        image.setAltText(request.altText().trim());
        image.setDisplayOrder(request.displayOrder());
        ProductImage saved = productImageRepository.save(image);
        return new ProductImageResponse(saved.getId(), saved.getImageUrl(), saved.getAltText(), saved.getDisplayOrder());
    }
}
