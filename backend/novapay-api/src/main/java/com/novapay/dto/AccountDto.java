package com.novapay.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Account DTO - For API operations
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountDto {

    private Long id;

    private String accountNumber;

    @NotBlank(message = "Account type is required")
    private String accountType;

    private BigDecimal balance;

    private BigDecimal availableBalance;

    @Builder.Default
    private String currency = "USD";

    private Boolean isActive;

    private Boolean isPrimary;

    private String accountStatus;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime lastTransactionDate;

    private UserDto userDto;
}
