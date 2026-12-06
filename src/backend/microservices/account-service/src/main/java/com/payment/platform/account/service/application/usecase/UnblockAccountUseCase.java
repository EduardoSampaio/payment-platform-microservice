package com.payment.platform.account.service.application.usecase;

import com.payment.platform.account.service.application.dto.AccountDTO;
import com.payment.platform.account.service.application.port.UnblockAccountUseCasePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UnblockAccountUseCase implements UnblockAccountUseCasePort {

    private final AccountUseCaseSupport support;

    @Override
    public AccountDTO execute(UUID accountId) {
        var account = support.findRequired(accountId);
        account.unblock();
        return support.update(account);
    }
}
