package com.payment.platform.account.service.application.usecase;

import com.payment.platform.account.service.application.dto.AccountCreateDTO;
import com.payment.platform.account.service.application.dto.AccountDTO;
import com.payment.platform.account.service.application.port.OpenAccountUseCasePort;
import com.payment.platform.account.service.domain.entity.Account;
import com.payment.platform.account.service.domain.exceptions.DomainException;
import com.payment.platform.account.service.domain.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class OpenAccountUseCase implements OpenAccountUseCasePort {

    private final AccountRepository accountRepository;

    @Override
    public AccountDTO execute(AccountCreateDTO input) {
        if (accountRepository.findByAccountNumberAndBranchCode(input.accountNumber(), input.branchCode()).isPresent()) {
            throw new DomainException("An account with this number and branch already exists");
        }

        Account account = Account.open(
                input.accountNumber(),
                input.branchCode(),
                input.customerId(),
                input.accountType()
        );
        try {
            accountRepository.openAccount(account);
        } catch (DataIntegrityViolationException exception) {
            throw new DomainException("An account with this number and branch already exists", exception);
        }
        log.info("Account opened, accountId={}, accountType={}, status={}",
                account.getId(), account.getAccountType(), account.getStatus());
        return AccountDTO.from(account);
    }
}
