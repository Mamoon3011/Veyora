package com.Veyora.repository;

import com.Veyora.entity.Order;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = {"items", "items.product"})
    List<Order> findByUser_IdOrderByOrderDateDesc(Long userId);

    @EntityGraph(attributePaths = {"items", "items.product"})
    Optional<Order> findByUser_IdAndId(Long userId, Long orderId);

    @EntityGraph(attributePaths = {"items", "items.product"})
    List<Order> findAllByOrderByOrderDateDesc();

    @EntityGraph(attributePaths = {"items", "items.product"})
    Optional<Order> findWithItemsById(Long id);
}
