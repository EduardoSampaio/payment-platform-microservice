package com.payment.platform.account.service.infrastructure.adapter.out;

import com.payment.platform.account.service.domain.entity.Account;
import com.payment.platform.account.service.domain.repository.AccountRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Repository
public class AccountRepositoryAdapter implements AccountRepository {

    private final SpringDataAccountRepository accountRepository;

    @Override
    public Optional<Account> findById(UUID accountId) {
        return accountRepository.findById(accountId);
    }

    @Override
    public Optional<Account> findByAccountNumberAndBranchCode(String accountNumber, String branchCode) {
        return accountRepository.findByAccountNumberAndBranchCode(accountNumber, branchCode);
    }

    @Override
    public List<Account> findByCustomerId(UUID customerId) {
        return accountRepository.findByCustomerId(customerId);
    }

    @Transactional
    @Override
    public void openAccount(Account account) {
        accountRepository.save(account);
    }

    @Transactional
    @Override
    public void update(Account account) {
        accountRepository.save(account);
    }

}
