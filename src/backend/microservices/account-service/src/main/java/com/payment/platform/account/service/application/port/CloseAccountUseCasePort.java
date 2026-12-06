package com.payment.platform.account.service.application.port;

import com.payment.platform.account.service.application.dto.AccountDTO;

import java.util.UUID;

public interface CloseAccountUseCasePort {
    AccountDTO execute(UUID accountId);
}
