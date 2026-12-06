package com.payment.platform.account.service.application.usecase;

import com.payment.platform.account.service.application.dto.AccountDTO;
import com.payment.platform.account.service.application.port.GetAccountByNumberAndBranchUseCasePort;
import com.payment.platform.account.service.domain.exceptions.AccountNotFoundException;
import com.payment.platform.account.service.domain.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class GetAccountByNumberAndBranchUseCase implements GetAccountByNumberAndBranchUseCasePort {

    private final AccountRepository accountRepository;

    @Override
    public AccountDTO execute(String accountNumber, String branchCode) {
        AccountDTO account = accountRepository.findByAccountNumberAndBranchCode(accountNumber, branchCode)
                .map(AccountDTO::from)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber, branchCode));
        log.debug("Account retrieved by number and branch");
        return account;
    }
}
