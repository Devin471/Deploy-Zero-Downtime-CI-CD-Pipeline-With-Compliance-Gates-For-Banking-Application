package com.novapay.service;

import com.novapay.dto.TransactionDto;
import com.novapay.dto.TransferDto;
import com.novapay.dto.DepositDto;
import com.novapay.dto.WithdrawalDto;
import com.novapay.entity.Account;
import com.novapay.entity.Transaction;
import com.novapay.exception.InvalidOperationException;
import com.novapay.exception.ResourceNotFoundException;
import com.novapay.repository.TransactionRepository;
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
 * Transaction Service - Business logic for transaction operations
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountService accountService;
    private final ModelMapper modelMapper;

    /**
     * Transfer money between accounts
     */
    public TransactionDto transferMoney(Long userId, TransferDto transferDto) {
        log.info("Processing transfer from account {} to account {}", 
                transferDto.getFromAccountId(), transferDto.getToAccountId());

        // Validate transfer amount
        if (transferDto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }

        // Get accounts
        Account fromAccount = accountService.getAccountEntityById(transferDto.getFromAccountId());
        Account toAccount = accountService.getAccountEntityById(transferDto.getToAccountId());

        // Verify user owns the from account
        if (!accountService.isAccountOwner(userId, transferDto.getFromAccountId())) {
            throw new InvalidOperationException("You do not have permission to transfer from this account");
        }

        // Check if from account is active
        if (!fromAccount.getIsActive() || !fromAccount.getAccountStatus().equals("ACTIVE")) {
            throw new InvalidOperationException("Source account is not active");
        }

        // Check if to account is active
        if (!toAccount.getIsActive() || !toAccount.getAccountStatus().equals("ACTIVE")) {
            throw new InvalidOperationException("Destination account is not active");
        }

        // Check sufficient balance
        if (fromAccount.getBalance().compareTo(transferDto.getAmount()) < 0) {
            throw new InvalidOperationException("Insufficient funds. Available balance: " + fromAccount.getBalance());
        }

        // Perform transfer
        fromAccount.setBalance(fromAccount.getBalance().subtract(transferDto.getAmount()));
        fromAccount.setAvailableBalance(fromAccount.getBalance());
        fromAccount.setLastTransactionDate(LocalDateTime.now());

        toAccount.setBalance(toAccount.getBalance().add(transferDto.getAmount()));
        toAccount.setAvailableBalance(toAccount.getBalance());
        toAccount.setLastTransactionDate(LocalDateTime.now());

        // Save accounts
        accountService.updateAccountBalance(fromAccount.getId(), BigDecimal.ZERO);
        accountService.updateAccountBalance(toAccount.getId(), BigDecimal.ZERO);

        // Create transaction record
        Transaction transaction = Transaction.builder()
                .transactionId(generateTransactionId())
                .fromAccount(fromAccount)
                .toAccount(toAccount)
                .amount(transferDto.getAmount())
                .description(transferDto.getDescription())
                .transactionType("TRANSFER")
                .transactionStatus("COMPLETED")
                .referenceNumber(generateReferenceNumber())
                .notes(transferDto.getNotes())
                .createdBy(String.valueOf(userId))
                .build();

        Transaction savedTransaction = transactionRepository.save(transaction);
        log.info("Transfer completed successfully. Transaction ID: {}", savedTransaction.getTransactionId());

        return modelMapper.map(savedTransaction, TransactionDto.class);
    }

    /**
     * Record deposit transaction
     */
    public TransactionDto recordDeposit(Long userId, Long accountId, DepositDto depositDto) {
        log.info("Recording deposit to account: {}", accountId);

        if (depositDto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }

        // Verify user owns the account
        if (!accountService.isAccountOwner(userId, accountId)) {
            throw new InvalidOperationException("You do not have permission to access this account");
        }

        Account account = accountService.getAccountEntityById(accountId);

        // Update account balance
        accountService.depositMoney(accountId, depositDto.getAmount());

        // Create transaction record
        Transaction transaction = Transaction.builder()
                .transactionId(generateTransactionId())
                .fromAccount(account)
                .amount(depositDto.getAmount())
                .description(depositDto.getDescription())
                .transactionType("DEPOSIT")
                .transactionStatus("COMPLETED")
                .referenceNumber(generateReferenceNumber())
                .notes(depositDto.getNotes())
                .createdBy(String.valueOf(userId))
                .build();

        Transaction savedTransaction = transactionRepository.save(transaction);
        log.info("Deposit recorded successfully. Transaction ID: {}", savedTransaction.getTransactionId());

        return modelMapper.map(savedTransaction, TransactionDto.class);
    }

    /**
     * Record withdrawal transaction
     */
    public TransactionDto recordWithdrawal(Long userId, Long accountId, WithdrawalDto withdrawalDto) {
        log.info("Recording withdrawal from account: {}", accountId);

        if (withdrawalDto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }

        // Verify user owns the account
        if (!accountService.isAccountOwner(userId, accountId)) {
            throw new InvalidOperationException("You do not have permission to access this account");
        }

        Account account = accountService.getAccountEntityById(accountId);

        // Update account balance
        accountService.withdrawMoney(accountId, withdrawalDto.getAmount());

        // Create transaction record
        Transaction transaction = Transaction.builder()
                .transactionId(generateTransactionId())
                .fromAccount(account)
                .amount(withdrawalDto.getAmount())
                .description(withdrawalDto.getDescription())
                .transactionType("WITHDRAWAL")
                .transactionStatus("COMPLETED")
                .referenceNumber(generateReferenceNumber())
                .notes(withdrawalDto.getNotes())
                .createdBy(String.valueOf(userId))
                .build();

        Transaction savedTransaction = transactionRepository.save(transaction);
        log.info("Withdrawal recorded successfully. Transaction ID: {}", savedTransaction.getTransactionId());

        return modelMapper.map(savedTransaction, TransactionDto.class);
    }

    /**
     * Get transaction by ID
     */
    @Transactional(readOnly = true)
    public TransactionDto getTransactionById(Long transactionId) {
        log.debug("Fetching transaction with id: {}", transactionId);

        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + transactionId));

        return modelMapper.map(transaction, TransactionDto.class);
    }

    /**
     * Get transaction history for an account
     */
    @Transactional(readOnly = true)
    public Page<TransactionDto> getAccountTransactionHistory(Long userId, Long accountId, Pageable pageable) {
        log.debug("Fetching transaction history for account: {}", accountId);

        // Verify user owns the account
        if (!accountService.isAccountOwner(userId, accountId)) {
            throw new InvalidOperationException("You do not have permission to access this account");
        }

        Page<Transaction> transactions = transactionRepository.findByFromAccountIdOrToAccountId(
                accountId, accountId, pageable);

        return transactions.map(transaction -> modelMapper.map(transaction, TransactionDto.class));
    }

    /**
     * Get all transactions (admin only)
     */
    @Transactional(readOnly = true)
    public Page<Transaction> getAllTransactions(Pageable pageable) {
        return transactionRepository.findAll(pageable);
    }

    /**
     * Generate unique transaction ID
     */
    private String generateTransactionId() {
        return "TXN" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * Generate reference number
     */
    private String generateReferenceNumber() {
        return "REF" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
    }
}
