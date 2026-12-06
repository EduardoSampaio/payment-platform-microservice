package com.payment.platform.account.service.application.dto;

import com.payment.platform.account.service.domain.entity.AccountStatus;
import com.payment.platform.account.service.domain.entity.Account;
import com.payment.platform.account.service.domain.entity.AccountType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "Account details and current lifecycle state.")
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
) {
    public static AccountDTO from(Account account) {
        return new AccountDTO(
                account.getId(),
                account.getAccountNumber(),
                account.getBranchCode(),
                account.getCustomerId(),
                account.getAccountType(),
                account.getStatus(),
                account.getCurrency(),
                account.getOpenedAt(),
                account.getClosedAt(),
                account.getCreatedAt(),
                account.getUpdatedAt()
        );
    }
}
