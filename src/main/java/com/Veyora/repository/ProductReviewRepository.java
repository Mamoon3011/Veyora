package com.Veyora.repository;

import com.Veyora.entity.ProductReview;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductReviewRepository extends JpaRepository<ProductReview, Long> {
    @EntityGraph(attributePaths = "user")
    List<ProductReview> findByProduct_IdOrderByCreatedAtDescIdDesc(Long productId);
    boolean existsByProduct_IdAndUser_Id(Long productId, Long userId);
}
