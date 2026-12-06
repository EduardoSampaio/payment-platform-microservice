package com.payment.platform.account.service.application.port;

import com.payment.platform.account.service.application.dto.AccountDTO;

import java.util.List;
import java.util.UUID;

public interface GetCustomerAccountsUseCasePort {
    List<AccountDTO> execute(UUID customerId);
}
