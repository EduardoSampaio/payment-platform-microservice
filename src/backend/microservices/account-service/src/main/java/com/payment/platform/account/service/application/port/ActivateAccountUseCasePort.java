package com.payment.platform.account.service.application.port;

import com.payment.platform.account.service.application.dto.AccountChangeStatusDTO;

public interface ActivateAccountUseCasePort {
    void execute(AccountChangeStatusDTO accountActivateDTO);
}

