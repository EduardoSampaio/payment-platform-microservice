package com.payment.platform.account.service.application.port;

import com.payment.platform.account.service.application.dto.AccountDTO;

import java.util.UUID;

public interface GetAccountUseCasePort {
    AccountDTO execute(UUID accountId);
}
