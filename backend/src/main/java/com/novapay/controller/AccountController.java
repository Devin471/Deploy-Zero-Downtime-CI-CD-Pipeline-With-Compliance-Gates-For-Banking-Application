package com.novapay.controller;

import com.novapay.dto.AccountDto;
import com.novapay.dto.ApiResponseDto;
import com.novapay.dto.CreateAccountDto;
import com.novapay.dto.DepositDto;
import com.novapay.dto.WithdrawalDto;
import com.novapay.service.AccountService;
import com.novapay.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

/**
 * Account Controller - Handles account operations
 */
@RestController
@RequestMapping("/v1/accounts")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Accounts", description = "Bank Account Management APIs")
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
public class AccountController {

    private final AccountService accountService;
    private final UserService userService;

    /**
     * Create a new account
     */
    @PostMapping
    @Operation(summary = "Create a new account", description = "Create a new bank account for the authenticated user")
    public ResponseEntity<ApiResponseDto<AccountDto>> createAccount(
            Authentication authentication,
            @Valid @RequestBody CreateAccountDto createAccountDto) {
        log.info("Create account request for user: {}", authentication.getName());

        // Get user ID from authentication (in real app, extract from token)
        Long userId = extractUserIdFromAuth(authentication);

        AccountDto accountDto = accountService.createAccount(userId, createAccountDto);

        ApiResponseDto<AccountDto> response = ApiResponseDto.success(
                "Account created successfully",
                accountDto
        );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Get user's accounts
     */
    @GetMapping
    @Operation(summary = "Get all user accounts", description = "Retrieve all accounts for the authenticated user")
    public ResponseEntity<ApiResponseDto<List<AccountDto>>> getUserAccounts(
            Authentication authentication) {
        log.info("Get accounts request for user: {}", authentication.getName());

        Long userId = extractUserIdFromAuth(authentication);
        List<AccountDto> accounts = accountService.getUserAccounts(userId);

        ApiResponseDto<List<AccountDto>> response = ApiResponseDto.success(
                "Accounts retrieved successfully",
                accounts
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /**
     * Get account by ID
     */
    @GetMapping("/{accountId}")
    @Operation(summary = "Get account details", description = "Retrieve details of a specific account")
    public ResponseEntity<ApiResponseDto<AccountDto>> getAccountById(
            Authentication authentication,
            @PathVariable Long accountId) {
        log.info("Get account request for account: {}", accountId);

        Long userId = extractUserIdFromAuth(authentication);

        // Verify user owns the account
        if (!accountService.isAccountOwner(userId, accountId)) {
            ApiResponseDto<AccountDto> response = ApiResponseDto.error(
                    "You do not have permission to access this account",
                    "UNAUTHORIZED_ACCESS"
            );
            return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
        }

        AccountDto accountDto = accountService.getAccountById(accountId);

        ApiResponseDto<AccountDto> response = ApiResponseDto.success(
                "Account retrieved successfully",
                accountDto
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /**
     * Get account balance
     */
    @GetMapping("/{accountId}/balance")
    @Operation(summary = "Get account balance", description = "Retrieve the balance of a specific account")
    public ResponseEntity<ApiResponseDto<BigDecimal>> getAccountBalance(
            Authentication authentication,
            @PathVariable Long accountId) {
        log.info("Get balance request for account: {}", accountId);

        Long userId = extractUserIdFromAuth(authentication);

        if (!accountService.isAccountOwner(userId, accountId)) {
            ApiResponseDto<BigDecimal> response = ApiResponseDto.error(
                    "You do not have permission to access this account",
                    "UNAUTHORIZED_ACCESS"
            );
            return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
        }

        BigDecimal balance = accountService.getAccountBalance(accountId);

        ApiResponseDto<BigDecimal> response = ApiResponseDto.success(
                "Balance retrieved successfully",
                balance
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /**
     * Deposit money to account
     */
    @PostMapping("/{accountId}/deposit")
    @Operation(summary = "Deposit money", description = "Deposit money to an account")
    public ResponseEntity<ApiResponseDto<AccountDto>> depositMoney(
            Authentication authentication,
            @PathVariable Long accountId,
            @Valid @RequestBody DepositDto depositDto) {
        log.info("Deposit request for account: {}", accountId);

        Long userId = extractUserIdFromAuth(authentication);

        if (!accountService.isAccountOwner(userId, accountId)) {
            ApiResponseDto<AccountDto> response = ApiResponseDto.error(
                    "You do not have permission to access this account",
                    "UNAUTHORIZED_ACCESS"
            );
            return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
        }

        AccountDto accountDto = accountService.depositMoney(accountId, depositDto.getAmount());

        ApiResponseDto<AccountDto> response = ApiResponseDto.success(
                "Deposit successful",
                accountDto
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /**
     * Withdraw money from account
     */
    @PostMapping("/{accountId}/withdraw")
    @Operation(summary = "Withdraw money", description = "Withdraw money from an account")
    public ResponseEntity<ApiResponseDto<AccountDto>> withdrawMoney(
            Authentication authentication,
            @PathVariable Long accountId,
            @Valid @RequestBody WithdrawalDto withdrawalDto) {
        log.info("Withdrawal request for account: {}", accountId);

        Long userId = extractUserIdFromAuth(authentication);

        if (!accountService.isAccountOwner(userId, accountId)) {
            ApiResponseDto<AccountDto> response = ApiResponseDto.error(
                    "You do not have permission to access this account",
                    "UNAUTHORIZED_ACCESS"
            );
            return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
        }

        AccountDto accountDto = accountService.withdrawMoney(accountId, withdrawalDto.getAmount());

        ApiResponseDto<AccountDto> response = ApiResponseDto.success(
                "Withdrawal successful",
                accountDto
        );

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /**
     * Extract user ID from authentication token
     * In production, this would extract the user ID from the JWT token
     */
    private Long extractUserIdFromAuth(Authentication authentication) {
        // Get email from authentication object (JWT token subject is email)
        String email = authentication.getName();
        
        // Look up user by email to get the actual user ID
        com.novapay.entity.User user = userService.getUserEntityByEmail(email);
        
        return user.getId();
    }
}
