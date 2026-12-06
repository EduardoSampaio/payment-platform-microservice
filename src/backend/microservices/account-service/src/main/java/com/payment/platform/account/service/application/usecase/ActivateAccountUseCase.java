package com.payment.platform.account.service.application.usecase;

import com.payment.platform.account.service.application.dto.AccountDTO;
import com.payment.platform.account.service.application.port.ActivateAccountUseCasePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ActivateAccountUseCase implements ActivateAccountUseCasePort {

    private final AccountUseCaseSupport support;

    @Override
    public AccountDTO execute(UUID accountId) {
        var account = support.findRequired(accountId);
        account.activate();
        return support.update(account);
    }
}
