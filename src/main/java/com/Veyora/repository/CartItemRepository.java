package com.Veyora.repository;

import com.Veyora.entity.CartItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    @EntityGraph(attributePaths = "product")
    List<CartItem> findByCart_IdOrderByIdAsc(Long cartId);

    @EntityGraph(attributePaths = "product")
    Optional<CartItem> findByCart_IdAndProduct_Id(Long cartId, Long productId);

    @EntityGraph(attributePaths = {"product", "cart", "cart.user"})
    Optional<CartItem> findByIdAndCart_Id(Long id, Long cartId);

    void deleteByProduct_Id(Long productId);
}
