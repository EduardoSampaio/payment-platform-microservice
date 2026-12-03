package com.payment.platform.account.service.application.port;

import com.payment.platform.account.service.application.dto.AccountChangeStatusDTO;

public interface BlockAccountUseCasePort {
    void execute(AccountChangeStatusDTO accountDeactivateDTO);
}
