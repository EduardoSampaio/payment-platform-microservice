package com.payment.platform.account.service.application.port;

import com.payment.platform.account.service.application.dto.AccountChangeStatusDTO;

public interface CloseAccountUseCasePort {
    void execute(AccountChangeStatusDTO accountCloseDTO);
}
