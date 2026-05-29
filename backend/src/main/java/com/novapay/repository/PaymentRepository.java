package com.novapay.repository;

import com.novapay.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Payment Repository - Data access for Payment entity
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByPaymentId(String paymentId);

    Page<Payment> findByAccountId(Long accountId, Pageable pageable);

    Page<Payment> findByPaymentStatus(String status, Pageable pageable);

    Page<Payment> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    Page<Payment> findByAccountIdAndPaymentStatus(Long accountId, String status, Pageable pageable);

    List<Payment> findByScheduledDateBetweenAndPaymentStatus(LocalDateTime startDate, LocalDateTime endDate, String status);

    boolean existsByPaymentId(String paymentId);
}
