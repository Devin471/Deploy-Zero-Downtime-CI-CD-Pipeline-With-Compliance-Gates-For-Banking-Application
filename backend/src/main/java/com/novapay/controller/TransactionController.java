package com.novapay.controller;

import com.novapay.dto.TransactionDto;
import com.novapay.dto.TransferDto;
import com.novapay.dto.DepositDto;
import com.novapay.dto.WithdrawalDto;
import com.novapay.dto.ApiResponseDto;
import com.novapay.service.TransactionService;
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
 * Transaction Controller - Handles transaction operations
 */
@RestController
@RequestMapping("/v1/transactions")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Transactions", description = "Transaction Management APIs")
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
public class TransactionController {

    private final TransactionService transactionService;
    private final UserService userService;

    /**
     * Transfer money between accounts
     */
    @PostMapping("/transfer")
    @Operation(summary = "Transfer money", description = "Transfer money from one account to another")
    public ResponseEntity<ApiResponseDto<TransactionDto>> transferMoney(
            Authentication authentication,
            @Valid @RequestBody TransferDto transferDto) {
        log.info("Transfer request from account {} to account {}",
                transferDto.getFromAccountId(), transferDto.getToAccountId());

        Long userId = extractUserIdFromAuth(authentication);

        TransactionDto transactionDto = transactionService.transferMoney(userId, transferDto);

        ApiResponseDto<TransactionDto> response = ApiResponseDto.success(
                "Transfer completed successfully",
                transactionDto
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /**
     * Record a deposit transaction
     */
    @PostMapping("/{accountId}/deposit")
    @Operation(summary = "Record deposit", description = "Record a deposit transaction")
    public ResponseEntity<ApiResponseDto<TransactionDto>> recordDeposit(
            Authentication authentication,
            @PathVariable Long accountId,
            @Valid @RequestBody DepositDto depositDto) {
        log.info("Recording deposit to account: {}", accountId);

        Long userId = extractUserIdFromAuth(authentication);

        TransactionDto transactionDto = transactionService.recordDeposit(userId, accountId, depositDto);

        ApiResponseDto<TransactionDto> response = ApiResponseDto.success(
                "Deposit recorded successfully",
                transactionDto
        );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Record a withdrawal transaction
     */
    @PostMapping("/{accountId}/withdraw")
    @Operation(summary = "Record withdrawal", description = "Record a withdrawal transaction")
    public ResponseEntity<ApiResponseDto<TransactionDto>> recordWithdrawal(
            Authentication authentication,
            @PathVariable Long accountId,
            @Valid @RequestBody WithdrawalDto withdrawalDto) {
        log.info("Recording withdrawal from account: {}", accountId);

        Long userId = extractUserIdFromAuth(authentication);

        TransactionDto transactionDto = transactionService.recordWithdrawal(userId, accountId, withdrawalDto);

        ApiResponseDto<TransactionDto> response = ApiResponseDto.success(
                "Withdrawal recorded successfully",
                transactionDto
        );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Get transaction history for an account
     */
    @GetMapping("/account/{accountId}")
    @Operation(summary = "Get transaction history", description = "Get transaction history for an account")
    public ResponseEntity<ApiResponseDto<Page<TransactionDto>>> getTransactionHistory(
            Authentication authentication,
            @PathVariable Long accountId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("Get transaction history for account: {}", accountId);

        Long userId = extractUserIdFromAuth(authentication);

        Pageable pageable = PageRequest.of(page, size);
        Page<TransactionDto> transactions = transactionService.getAccountTransactionHistory(userId, accountId, pageable);

        ApiResponseDto<Page<TransactionDto>> response = ApiResponseDto.success(
                "Transaction history retrieved successfully",
                transactions
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /**
     * Get transaction by ID
     */
    @GetMapping("/{transactionId}")
    @Operation(summary = "Get transaction details", description = "Retrieve details of a specific transaction")
    public ResponseEntity<ApiResponseDto<TransactionDto>> getTransaction(
            Authentication authentication,
            @PathVariable Long transactionId) {
        log.info("Get transaction details for transaction: {}", transactionId);

        TransactionDto transactionDto = transactionService.getTransactionById(transactionId);

        ApiResponseDto<TransactionDto> response = ApiResponseDto.success(
                "Transaction retrieved successfully",
                transactionDto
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
