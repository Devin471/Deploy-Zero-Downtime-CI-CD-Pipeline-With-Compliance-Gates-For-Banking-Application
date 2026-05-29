package com.novapay.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Payment DTO - For API operations
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentDto {

    private Long id;

    private String paymentId;

    @NotNull(message = "Account ID is required")
    private Long accountId;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    private BigDecimal amount;

    private String payeeName;

    private String payeeAccount;

    private String paymentMethod;

    private String purpose;

    private String paymentStatus;

    private LocalDateTime scheduledDate;

    private LocalDateTime processedDate;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private String createdBy;
}
