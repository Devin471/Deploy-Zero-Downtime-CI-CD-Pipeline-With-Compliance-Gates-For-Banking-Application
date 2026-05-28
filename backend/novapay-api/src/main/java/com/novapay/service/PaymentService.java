package com.novapay.service;

import com.novapay.dto.PaymentDto;
import com.novapay.entity.Account;
import com.novapay.entity.Payment;
import com.novapay.exception.InvalidOperationException;
import com.novapay.exception.ResourceNotFoundException;
import com.novapay.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Payment Service - Business logic for payment operations
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final AccountService accountService;
    private final ModelMapper modelMapper;

    /**
     * Create a payment (can be scheduled or immediate)
     */
    public PaymentDto createPayment(Long userId, PaymentDto paymentDto) {
        log.info("Creating payment for account: {}", paymentDto.getAccountId());

        // Validate payment amount
        if (paymentDto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }

        // Verify user owns the account
        if (!accountService.isAccountOwner(userId, paymentDto.getAccountId())) {
            throw new InvalidOperationException("You do not have permission to access this account");
        }

        Account account = accountService.getAccountEntityById(paymentDto.getAccountId());

        // Check if account is active
        if (!account.getIsActive() || !account.getAccountStatus().equals("ACTIVE")) {
            throw new InvalidOperationException("Account is not active");
        }

        // Check sufficient balance for immediate payments
        if (paymentDto.getScheduledDate() == null) {
            if (account.getBalance().compareTo(paymentDto.getAmount()) < 0) {
                throw new InvalidOperationException("Insufficient funds for payment");
            }
        }

        Payment payment = Payment.builder()
                .paymentId(generatePaymentId())
                .account(account)
                .amount(paymentDto.getAmount())
                .payeeName(paymentDto.getPayeeName())
                .payeeAccount(paymentDto.getPayeeAccount())
                .paymentMethod(paymentDto.getPaymentMethod())
                .purpose(paymentDto.getPurpose())
                .scheduledDate(paymentDto.getScheduledDate())
                .paymentStatus(paymentDto.getScheduledDate() != null ? "PENDING" : "COMPLETED")
                .processedDate(paymentDto.getScheduledDate() == null ? LocalDateTime.now() : null)
                .createdBy(String.valueOf(userId))
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        // If immediate payment, deduct amount from account
        if (paymentDto.getScheduledDate() == null) {
            accountService.withdrawMoney(account.getId(), paymentDto.getAmount());
        }

        log.info("Payment created successfully with ID: {}", savedPayment.getPaymentId());

        return modelMapper.map(savedPayment, PaymentDto.class);
    }

    /**
     * Get payment by ID
     */
    @Transactional(readOnly = true)
    public PaymentDto getPaymentById(Long paymentId) {
        log.debug("Fetching payment with id: {}", paymentId);

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + paymentId));

        return modelMapper.map(payment, PaymentDto.class);
    }

    /**
     * Get payment history for an account
     */
    @Transactional(readOnly = true)
    public Page<PaymentDto> getAccountPaymentHistory(Long userId, Long accountId, Pageable pageable) {
        log.debug("Fetching payment history for account: {}", accountId);

        // Verify user owns the account
        if (!accountService.isAccountOwner(userId, accountId)) {
            throw new InvalidOperationException("You do not have permission to access this account");
        }

        Page<Payment> payments = paymentRepository.findByAccountId(accountId, pageable);

        return payments.map(payment -> modelMapper.map(payment, PaymentDto.class));
    }

    /**
     * Cancel payment
     */
    public PaymentDto cancelPayment(Long userId, Long paymentId) {
        log.info("Cancelling payment with id: {}", paymentId);

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + paymentId));

        if (!payment.getCreatedBy().equals(String.valueOf(userId))) {
            throw new InvalidOperationException("You do not have permission to cancel this payment");
        }

        if (!payment.getPaymentStatus().equals("PENDING")) {
            throw new InvalidOperationException("Cannot cancel a " + payment.getPaymentStatus() + " payment");
        }

        payment.setPaymentStatus("CANCELLED");
        Payment updatedPayment = paymentRepository.save(payment);

        log.info("Payment cancelled successfully");

        return modelMapper.map(updatedPayment, PaymentDto.class);
    }

    /**
     * Process scheduled payments (admin/system operation)
     */
    public void processScheduledPayments() {
        log.info("Processing scheduled payments");

        Page<Payment> scheduledPayments = paymentRepository.findByPaymentStatus("PENDING", 
                org.springframework.data.domain.PageRequest.of(0, 100));

        for (Payment payment : scheduledPayments.getContent()) {
            if (payment.getScheduledDate() != null && LocalDateTime.now().isAfter(payment.getScheduledDate())) {
                try {
                    Account account = payment.getAccount();

                    if (account.getBalance().compareTo(payment.getAmount()) >= 0) {
                        accountService.withdrawMoney(account.getId(), payment.getAmount());
                        payment.setPaymentStatus("COMPLETED");
                        payment.setProcessedDate(LocalDateTime.now());
                    } else {
                        payment.setPaymentStatus("FAILED");
                    }

                    paymentRepository.save(payment);
                } catch (Exception e) {
                    log.error("Error processing payment: {}", payment.getPaymentId(), e);
                    payment.setPaymentStatus("FAILED");
                    paymentRepository.save(payment);
                }
            }
        }

        log.info("Scheduled payments processing completed");
    }

    /**
     * Generate unique payment ID
     */
    private String generatePaymentId() {
        return "PAY" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
