package com.novapay.controller;

import com.novapay.dto.PaymentDto;
import com.novapay.dto.ApiResponseDto;
import com.novapay.service.PaymentService;
import com.novapay.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Payment Controller - Handles payment operations
 */
@RestController
@RequestMapping("/v1/payments")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Payments", description = "Payment Management APIs")
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
public class PaymentController {

    private final PaymentService paymentService;
    private final UserService userService;

    /**
     * Create a payment
     */
    @PostMapping
    @Operation(summary = "Create a payment", description = "Create a new payment transaction")
    public ResponseEntity<ApiResponseDto<PaymentDto>> createPayment(
            Authentication authentication,
            @Valid @RequestBody PaymentDto paymentDto) {
        log.info("Create payment request for account: {}", paymentDto.getAccountId());

        Long userId = extractUserIdFromAuth(authentication);

        PaymentDto createdPayment = paymentService.createPayment(userId, paymentDto);

        ApiResponseDto<PaymentDto> response = ApiResponseDto.success(
                "Payment created successfully",
                createdPayment
        );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Get payment details
     */
    @GetMapping("/{paymentId}")
    @Operation(summary = "Get payment details", description = "Retrieve details of a specific payment")
    public ResponseEntity<ApiResponseDto<PaymentDto>> getPayment(
            Authentication authentication,
            @PathVariable Long paymentId) {
        log.info("Get payment details for payment: {}", paymentId);

        PaymentDto paymentDto = paymentService.getPaymentById(paymentId);

        ApiResponseDto<PaymentDto> response = ApiResponseDto.success(
                "Payment retrieved successfully",
                paymentDto
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /**
     * Get payment history for an account
     */
    @GetMapping("/account/{accountId}")
    @Operation(summary = "Get payment history", description = "Get payment history for an account")
    public ResponseEntity<ApiResponseDto<Page<PaymentDto>>> getPaymentHistory(
            Authentication authentication,
            @PathVariable Long accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("Get payment history for account: {}", accountId);

        Long userId = extractUserIdFromAuth(authentication);

        Pageable pageable = PageRequest.of(page, size);
        Page<PaymentDto> payments = paymentService.getAccountPaymentHistory(userId, accountId, pageable);

        ApiResponseDto<Page<PaymentDto>> response = ApiResponseDto.success(
                "Payment history retrieved successfully",
                payments
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /**
     * Cancel a payment
     */
    @DeleteMapping("/{paymentId}")
    @Operation(summary = "Cancel payment", description = "Cancel a pending payment")
    public ResponseEntity<ApiResponseDto<PaymentDto>> cancelPayment(
            Authentication authentication,
            @PathVariable Long paymentId) {
        log.info("Cancel payment request for payment: {}", paymentId);

        Long userId = extractUserIdFromAuth(authentication);

        PaymentDto cancelledPayment = paymentService.cancelPayment(userId, paymentId);

        ApiResponseDto<PaymentDto> response = ApiResponseDto.success(
                "Payment cancelled successfully",
                cancelledPayment
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /**
     * Extract user ID from authentication token
     */
    private Long extractUserIdFromAuth(Authentication authentication) {
        // Get email from authentication object (JWT token subject is email)
        String email = authentication.getName();
        
        // Look up user by email to get the actual user ID
        com.novapay.entity.User user = userService.getUserEntityByEmail(email);
        
        return user.getId();
    }
}
