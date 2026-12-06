package com.payment.platform.account.service.application.usecase;

import com.payment.platform.account.service.application.dto.AccountDTO;
import com.payment.platform.account.service.application.port.CloseAccountUseCasePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CloseAccountUseCase implements CloseAccountUseCasePort {

    private final AccountUseCaseSupport support;

    @Override
    public AccountDTO execute(UUID accountId) {
        var account = support.findRequired(accountId);
        account.close();
        return support.update(account);
    }
}
