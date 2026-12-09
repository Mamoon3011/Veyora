package com.Veyora.service;

import com.Veyora.dto.ProductRequest;
import com.Veyora.dto.ProductResponse;
import com.Veyora.entity.Category;
import com.Veyora.entity.Product;
import com.Veyora.exception.ResourceNotFoundException;
import com.Veyora.repository.CartItemRepository;
import com.Veyora.repository.CategoryRepository;
import com.Veyora.repository.OrderItemRepository;
import com.Veyora.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.RoundingMode;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderItemRepository orderItemRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository,
                          CartItemRepository cartItemRepository, OrderItemRepository orderItemRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.cartItemRepository = cartItemRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return productRepository.findAllByOrderByNameAsc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return toResponse(getProduct(id));
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        Category category = getCategory(request.categoryId());
        Product product = new Product(
                request.name().trim(), request.description(),
                request.price().setScale(2, RoundingMode.HALF_UP), request.stock(), category);
        product.setImageUrl(normalizeImageUrl(request.imageUrl()));
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = getProduct(id);
        Category category = getCategory(request.categoryId());
        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.setPrice(request.price().setScale(2, RoundingMode.HALF_UP));
        product.setStock(request.stock());
        product.setCategory(category);
        if (request.imageUrl() != null) {
            product.setImageUrl(normalizeImageUrl(request.imageUrl()));
        }
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        Product product = getProduct(id);
        if (orderItemRepository.existsByProduct_Id(id)) {
            throw new IllegalArgumentException("Cannot delete a product that appears in an order history");
        }
        cartItemRepository.deleteByProduct_Id(id);
        productRepository.delete(product);
    }

    private Product getProduct(Long id) {
        return productRepository.findWithCategoryById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
    }

    private Category getCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getDescription(),
                product.getPrice(), product.getStock(), product.getCategory().getId(),
                product.getCategory().getCategoryName(), product.getImageUrl());
    }

    private String normalizeImageUrl(String imageUrl) {
        if (imageUrl == null) {
            return null;
        }
        String trimmed = imageUrl.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
