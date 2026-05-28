package com.novapay.repository;

import com.novapay.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Account Repository - Data access for Account entity
 */
@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByAccountNumber(String accountNumber);

    List<Account> findByUserId(Long userId);

    List<Account> findByUserIdAndIsActiveTrue(Long userId);

    Optional<Account> findByUserIdAndIsPrimaryTrue(Long userId);

    boolean existsByAccountNumber(String accountNumber);
}
