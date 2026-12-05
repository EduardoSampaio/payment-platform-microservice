package com.payment.platform.account.service.domain.repository;

import com.payment.platform.account.service.domain.entity.Account;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccountRepository {
    Optional<Account> findById(UUID accountId);
    Optional<Account> findByAccountNumberAndBranchCode(String accountNumber, String branchCode);
    List<Account> findByCustomerId(UUID customerId);
    void openAccount(Account account);
    void closeAccount(UUID accountId);
    void activateAccount(UUID accountId);
    void deactivateAccount(UUID accountId);
    void blockAccount(UUID accountId);
    void unblockAccount(UUID accountId);
}
