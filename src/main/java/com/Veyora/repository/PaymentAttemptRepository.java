
package com.Veyora.repository;

import com.Veyora.entity.PaymentAttempt;
import com.Veyora.entity.PaymentAttemptStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PaymentAttemptRepository
    extends JpaRepository<PaymentAttempt, Long> {

    Optional<PaymentAttempt> findByRazorpayOrderId(String razorpayOrderId);

    Optional<PaymentAttempt> findByRazorpayPaymentId(String razorpayPaymentId);

    Optional<PaymentAttempt> findByLocalOrderId(Long localOrderId);

    Optional<PaymentAttempt> findByRazorpayOrderIdAndUser_Email(
        String razorpayOrderId, String email);

    @EntityGraph(attributePaths = "user")
    List<PaymentAttempt> findByStatusOrderByCreatedAtAsc(
        PaymentAttemptStatus status);

    @EntityGraph(attributePaths = "user")
    Optional<PaymentAttempt> findWithUserById(Long id);

    // Locks a payment attempt while recovery is being processed.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT p
            FROM PaymentAttempt p
            JOIN FETCH p.user
            WHERE p.id = :id
            """)
    Optional<PaymentAttempt> findByIdForUpdate(@Param("id") Long id);
}
