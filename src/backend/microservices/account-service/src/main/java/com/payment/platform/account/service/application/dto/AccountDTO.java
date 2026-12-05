package com.payment.platform.account.service.application.dto;

import com.payment.platform.account.service.domain.entity.AccountStatus;
import com.payment.platform.account.service.domain.entity.AccountType;

import java.time.Instant;
import java.util.UUID;

public record AccountDTO (
    UUID accountId,
    String accountNumber,
    String branchCode,
    UUID customerId,
    AccountType accountType,
    AccountStatus status,
    String currency,
    Instant openedAt,
    Instant closedAt,
    Instant createdAt,
    Instant updatedAt
){}
