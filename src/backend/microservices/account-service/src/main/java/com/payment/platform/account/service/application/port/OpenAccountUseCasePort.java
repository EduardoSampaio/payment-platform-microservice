package com.payment.platform.account.service.application.port;

import com.payment.platform.account.service.application.dto.AccountCreateDTO;
import com.payment.platform.account.service.application.dto.AccountDTO;

public interface OpenAccountUseCasePort {
    AccountDTO execute(AccountCreateDTO accountCreateDTO);
}
