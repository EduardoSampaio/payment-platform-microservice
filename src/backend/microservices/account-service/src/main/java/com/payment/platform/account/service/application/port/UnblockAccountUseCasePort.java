package com.payment.platform.account.service.application.port;

import com.payment.platform.account.service.application.dto.AccountChangeStatusDTO;

public interface UnblockAccountUseCasePort {
    void execute(AccountChangeStatusDTO accountUnblockDTO);
}
