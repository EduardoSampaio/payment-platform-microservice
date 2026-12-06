package com.payment.platform.transfer.service.domain.model;

import jakarta.persistence.*;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

/**
 * Represents an attempt to process a transfer.
 *
 */
@Entity
@Table(
        name = "transfer_attempts",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"transfer_id", "attempt_number"}
                )
        }
)
public class TransferAttempt {

    @Id
    private UUID id;

    private UUID transferId;

    private Integer attemptNumber;

    @Enumerated(EnumType.STRING)
    private TransferAttemptStatus status;

    private Instant startedAt;

    private Instant finishedAt;

    private String errorCode;

    private String errorMessage;

    public static TransferAttempt create(UUID transferId, Integer attemptNumber, Clock clock) {
        Instant now = clock.instant();
        TransferAttempt attempt = new TransferAttempt();
        attempt.id = UUID.randomUUID();
        attempt.transferId = transferId;
        attempt.attemptNumber = attemptNumber;
        attempt.status = TransferAttemptStatus.STARTED;
        attempt.startedAt = now;
        return attempt;
    }
}
