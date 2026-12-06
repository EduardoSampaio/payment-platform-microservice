package com.payment.platform.account.service.application.port;

import com.payment.platform.account.service.application.dto.AccountDTO;

import java.util.UUID;

public interface ActivateAccountUseCasePort {
    AccountDTO execute(UUID accountId);
}
