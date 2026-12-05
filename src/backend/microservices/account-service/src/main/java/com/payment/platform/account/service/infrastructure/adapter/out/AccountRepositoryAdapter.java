package com.payment.platform.account.service.infrastructure.adapter.out;

import com.payment.platform.account.service.domain.entity.Account;
import com.payment.platform.account.service.domain.repository.AccountRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class AccountRepositoryAdapter implements AccountRepository {

    private SpringDataAccountRepository accountRepository;

    @Override
    public Optional<Account> findById(UUID accountId) {
        return Optional.empty();
    }

    @Override
    public Optional<Account> findByAccountNumberAndBranchCode(String accountNumber, String branchCode) {
        return Optional.empty();
    }

    @Override
    public List<Account> findByCustomerId(UUID customerId) {
        return List.of();
    }

    @Override
    public void openAccount(Account account) {

    }

    @Override
    public void closeAccount(UUID accountId) {

    }

    @Override
    public void activateAccount(UUID accountId) {

    }

    @Override
    public void deactivateAccount(UUID accountId) {

    }

    @Override
    public void blockAccount(UUID accountId) {

    }

    @Override
    public void unblockAccount(UUID accountId) {

    }
}
