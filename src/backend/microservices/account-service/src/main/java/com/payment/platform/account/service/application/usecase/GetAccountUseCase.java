package com.payment.platform.account.service.application.usecase;

import com.payment.platform.account.service.application.dto.AccountDTO;
import com.payment.platform.account.service.application.port.GetAccountUseCasePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class GetAccountUseCase implements GetAccountUseCasePort {

    private final AccountUseCaseSupport support;

    @Override
    public AccountDTO execute(UUID accountId) {
        AccountDTO account = AccountDTO.from(support.findRequired(accountId));
        log.debug("Account retrieved, accountId={}", accountId);
        return account;
    }
}
