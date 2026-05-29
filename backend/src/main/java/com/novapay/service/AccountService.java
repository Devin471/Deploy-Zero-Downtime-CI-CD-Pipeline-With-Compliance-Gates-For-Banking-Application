package com.novapay.service;

import com.novapay.dto.AccountDto;
import com.novapay.dto.CreateAccountDto;
import com.novapay.entity.Account;
import com.novapay.entity.User;
import com.novapay.exception.ResourceNotFoundException;
import com.novapay.exception.InvalidOperationException;
import com.novapay.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Account Service - Business logic for account operations
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserService userService;
    private final ModelMapper modelMapper;

    /**
     * Create a new account
     */
    public AccountDto createAccount(Long userId, CreateAccountDto createAccountDto) {
        log.info("Creating new account for user: {}", userId);

        User user = userService.getUserEntityById(userId);

        // Generate unique account number
        String accountNumber = generateAccountNumber();

        Account account = Account.builder()
                .accountNumber(accountNumber)
                .accountType(createAccountDto.getAccountType())
                .balance(BigDecimal.ZERO)
                .availableBalance(BigDecimal.ZERO)
                .currency(createAccountDto.getCurrency() != null ? createAccountDto.getCurrency() : "USD")
                .user(user)
                .isActive(true)
                .isPrimary(createAccountDto.getIsPrimary() != null ? createAccountDto.getIsPrimary() : false)
                .accountStatus("ACTIVE")
                .build();

        // If this is the first account, set it as primary
        List<Account> userAccounts = accountRepository.findByUserId(userId);
        if (userAccounts.isEmpty()) {
            account.setIsPrimary(true);
        }

        Account savedAccount = accountRepository.save(account);
        log.info("Account created successfully with account number: {}", accountNumber);

        return modelMapper.map(savedAccount, AccountDto.class);
    }

    /**
     * Get account by ID
     */
    @Transactional(readOnly = true)
    public AccountDto getAccountById(Long accountId) {
        log.debug("Fetching account with id: {}", accountId);

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));

        return modelMapper.map(account, AccountDto.class);
    }

    /**
     * Get account entity by ID (internal use)
     */
    @Transactional(readOnly = true)
    public Account getAccountEntityById(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));
    }

    /**
     * Get account by account number
     */
    @Transactional(readOnly = true)
    public AccountDto getAccountByAccountNumber(String accountNumber) {
        log.debug("Fetching account with number: {}", accountNumber);

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with number: " + accountNumber));

        return modelMapper.map(account, AccountDto.class);
    }

    /**
     * Get all accounts for a user
     */
    @Transactional(readOnly = true)
    public List<AccountDto> getUserAccounts(Long userId) {
        log.debug("Fetching all accounts for user: {}", userId);

        userService.getUserEntityById(userId); // Verify user exists

        List<Account> accounts = accountRepository.findByUserIdAndIsActiveTrue(userId);

        return accounts.stream()
                .map(account -> modelMapper.map(account, AccountDto.class))
                .collect(Collectors.toList());
    }

    /**
     * Get account balance
     */
    @Transactional(readOnly = true)
    public BigDecimal getAccountBalance(Long accountId) {
        log.debug("Fetching balance for account: {}", accountId);

        Account account = getAccountEntityById(accountId);

        if (!account.getIsActive()) {
            throw new InvalidOperationException("Cannot access inactive account");
        }

        return account.getBalance();
    }

    /**
     * Update account balance
     */
    public void updateAccountBalance(Long accountId, BigDecimal amount) {
        Account account = getAccountEntityById(accountId);

        account.setBalance(account.getBalance().add(amount));
        account.setAvailableBalance(account.getBalance());
        account.setLastTransactionDate(LocalDateTime.now());

        accountRepository.save(account);
    }

    /**
     * Deposit money to account
     */
    public AccountDto depositMoney(Long accountId, BigDecimal amount) {
        log.info("Depositing {} to account: {}", amount, accountId);

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }

        Account account = getAccountEntityById(accountId);

        if (!account.getIsActive() || !account.getAccountStatus().equals("ACTIVE")) {
            throw new InvalidOperationException("Cannot deposit to inactive account");
        }

        account.setBalance(account.getBalance().add(amount));
        account.setAvailableBalance(account.getBalance());
        account.setLastTransactionDate(LocalDateTime.now());

        Account updatedAccount = accountRepository.save(account);
        log.info("Deposit successful. New balance: {}", updatedAccount.getBalance());

        return modelMapper.map(updatedAccount, AccountDto.class);
    }

    /**
     * Withdraw money from account
     */
    public AccountDto withdrawMoney(Long accountId, BigDecimal amount) {
        log.info("Withdrawing {} from account: {}", amount, accountId);

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }

        Account account = getAccountEntityById(accountId);

        if (!account.getIsActive() || !account.getAccountStatus().equals("ACTIVE")) {
            throw new InvalidOperationException("Cannot withdraw from inactive account");
        }

        if (account.getBalance().compareTo(amount) < 0) {
            throw new InvalidOperationException("Insufficient funds. Available balance: " + account.getBalance());
        }

        account.setBalance(account.getBalance().subtract(amount));
        account.setAvailableBalance(account.getBalance());
        account.setLastTransactionDate(LocalDateTime.now());

        Account updatedAccount = accountRepository.save(account);
        log.info("Withdrawal successful. New balance: {}", updatedAccount.getBalance());

        return modelMapper.map(updatedAccount, AccountDto.class);
    }

    /**
     * Check if user owns the account
     */
    @Transactional(readOnly = true)
    public boolean isAccountOwner(Long userId, Long accountId) {
        Account account = getAccountEntityById(accountId);
        return account.getUser().getId().equals(userId);
    }

    /**
     * Generate unique account number
     */
    private String generateAccountNumber() {
        return "ACC" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
