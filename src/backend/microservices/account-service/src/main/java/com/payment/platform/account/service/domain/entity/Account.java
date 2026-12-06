package com.payment.platform.account.service.domain.entity;

import com.payment.platform.account.service.domain.exceptions.DomainException;
import com.payment.platform.account.service.domain.validators.AccountValidator;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;


@Entity
@Table(
        name = "accounts",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_account_number_branch",
                        columnNames = {"account_number", "branch_code"}
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Account {

    @Id
    private UUID id;

    @Column(name = "account_number", nullable = false, length = 7)
    private String accountNumber;

    @Column(name = "branch_code", nullable = false, length = 10)
    private String branchCode;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false)
    private AccountType accountType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus status;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = true)
    private Instant openedAt;

    @Column(nullable = true)
    private Instant closedAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    @Version
    private Long version;

    public static Account open(
            String accountNumber,
            String branchCode,
            UUID customerId,
            AccountType accountType
    ) {
        AccountValidator.validateAccountNumber(accountNumber);
        AccountValidator.validateBranchCode(branchCode);
        AccountValidator.validateCustomerId(customerId);
        AccountValidator.validateAccountType(accountType);

        Account account = new Account();

        account.id = UUID.randomUUID();
        account.accountNumber = accountNumber;
        account.branchCode = branchCode;
        account.customerId = customerId;
        account.accountType = accountType;
        account.status = AccountStatus.PENDING_ACTIVATION;
        account.currency = "BRL";
        account.createdAt = Instant.now();
        account.updatedAt = account.createdAt;

        return account;
    }

    public void activate() {
        if (this.status != AccountStatus.PENDING_ACTIVATION) {
            throw new DomainException(
                    "Account cannot be activated"
            );
        }

        this.status = AccountStatus.ACTIVE;
        this.openedAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public void block() {
        if (this.status != AccountStatus.ACTIVE) {
            throw new DomainException(
                    "Only active accounts can be blocked"
            );
        }

        this.status = AccountStatus.BLOCKED;
        this.updatedAt = Instant.now();
    }

    public void unblock() {
        if (this.status != AccountStatus.BLOCKED) {
            throw new DomainException(
                    "Only blocked accounts can be unblocked"
            );
        }

        this.status = AccountStatus.ACTIVE;
        this.updatedAt = Instant.now();
    }


    public void close() {
        if (this.status != AccountStatus.BLOCKED) {
            throw new DomainException(
                    "Account must be blocked before closing"
            );
        }

        this.status = AccountStatus.CLOSED;
        this.closedAt = Instant.now();
        this.updatedAt = Instant.now();
    }
}
