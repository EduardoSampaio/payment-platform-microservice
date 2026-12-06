package com.payment.platform.account.service.application.port;

import com.payment.platform.account.service.application.dto.AccountDTO;

public interface GetAccountByNumberAndBranchUseCasePort {
    AccountDTO execute(String accountNumber, String branchCode);
}
