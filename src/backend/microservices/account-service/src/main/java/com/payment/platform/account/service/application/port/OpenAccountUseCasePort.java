package com.payment.platform.account.service.application.port;

import com.payment.platform.account.service.application.dto.AccountCreateDTO;

public interface OpenAccountUseCasePort {
    void execute(AccountCreateDTO accountCreateDTO);
}

