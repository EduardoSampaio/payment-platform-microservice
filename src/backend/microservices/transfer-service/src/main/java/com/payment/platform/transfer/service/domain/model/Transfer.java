package com.payment.platform.transfer.service.domain.model;

import com.payment.platform.transfer.service.domain.exception.DomainException;
import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Getter
@Entity
@Table(name = "transfers")
public class Transfer {

    @Id
    private UUID id;

    private UUID sourceAccountId;

    private UUID destinationAccountId;

    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private TransferStatus status;

    @Getter
    @Column(name = "idempotency_key", nullable = false, unique = true, length = 255)
    private String idempotencyKey;

    private Instant createdAt;

    private Instant updatedAt;

    @Version
    private Long version;

    private Transfer create(UUID sourceAccountId, UUID destinationAccountId, BigDecimal amount, Clock clock) {
        return create(sourceAccountId, destinationAccountId, amount, UUID.randomUUID().toString(), clock);
    }

    public static Transfer create(UUID sourceAccountId,
                                  UUID destinationAccountId,
                                  BigDecimal amount,
                                  String idempotencyKey,
                                  Clock clock) {
        Objects.requireNonNull(sourceAccountId);
        Objects.requireNonNull(destinationAccountId);
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DomainException("Amount must be greater than zero");
        }
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new DomainException("Idempotency key must not be blank");
        }
        if (idempotencyKey.length() > 255) {
            throw new DomainException("Idempotency key must have at most 255 characters");
        }

        Instant now = Instant.now(clock);

        Transfer transfer = new Transfer();
        transfer.id = UUID.randomUUID();
        transfer.sourceAccountId = sourceAccountId;
        transfer.destinationAccountId = destinationAccountId;
        transfer.amount = amount;
        transfer.status = TransferStatus.PENDING;
        transfer.idempotencyKey = idempotencyKey.trim();
        transfer.createdAt = now;
        transfer.updatedAt = now;
        return transfer;
    }

    public void changeStatus(TransferStatus newStatus) {
        if (newStatus == null) {
            throw new DomainException("New status must not be null");
        }
        if (this.status == newStatus) {
            throw new DomainException("Transfer is already in status " + newStatus);
        }
        if (!canChangeTo(newStatus)) {
            throw new DomainException(
                    "Cannot change transfer status from " + this.status + " to " + newStatus
            );
        }

        this.status = newStatus;
        this.updatedAt = Instant.now();
    }

    private boolean canChangeTo(TransferStatus newStatus) {
        return switch (this.status) {
            case PENDING -> newStatus == TransferStatus.PROCESSING
                    || newStatus == TransferStatus.CANCELLED
                    || newStatus == TransferStatus.FAILED;
            case PROCESSING -> newStatus == TransferStatus.COMPLETED
                    || newStatus == TransferStatus.FAILED
                    || newStatus == TransferStatus.CANCELLED
                    || newStatus == TransferStatus.REQUIRES_RECONCILIATION;
            case REQUIRES_RECONCILIATION -> newStatus == TransferStatus.PROCESSING
                    || newStatus == TransferStatus.COMPLETED
                    || newStatus == TransferStatus.FAILED
                    || newStatus == TransferStatus.CANCELLED;
            case COMPLETED, FAILED, CANCELLED -> false;
        };
    }
}
