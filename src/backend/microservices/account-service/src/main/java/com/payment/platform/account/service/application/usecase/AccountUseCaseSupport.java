package com.payment.platform.account.service.application.usecase;

import com.payment.platform.account.service.application.dto.AccountDTO;
import com.payment.platform.account.service.domain.entity.Account;
import com.payment.platform.account.service.domain.exceptions.AccountNotFoundException;
import com.payment.platform.account.service.domain.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class AccountUseCaseSupport {

    private final AccountRepository accountRepository;

    Account findRequired(UUID accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }

    AccountDTO update(Account account) {
        accountRepository.update(account);
        log.info("Account status changed, accountId={}, status={}",
                account.getId(), account.getStatus());
        return AccountDTO.from(account);
    }
}
