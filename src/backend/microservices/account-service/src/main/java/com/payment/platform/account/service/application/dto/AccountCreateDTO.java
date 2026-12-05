package com.payment.platform.account.service.application.dto;

import com.payment.platform.account.service.domain.entity.AccountStatus;
import com.payment.platform.account.service.domain.entity.AccountType;

import java.util.UUID;

public record AccountCreateDTO(
    String accountNumber,
    String branchCode,
    UUID customerId,
    AccountType accountType
) {
}
