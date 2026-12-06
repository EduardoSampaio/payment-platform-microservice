
package com.payment.platform.transfer.service.domain.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "transfer_steps",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_transfer_attempt_step",
                        columnNames = {"transfer_attempt_id", "step_name"}
                )
        }
)
public class TransferStep {

    @Id
    private UUID id;

    @Column(name = "transfer_attempt_id", nullable = false)
    private UUID transferAttemptId;

    @Enumerated(EnumType.STRING)
    @Column(name = "step_name", nullable = false)
    private TransferStepName stepName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private TransferStepStatus status;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "finished_at")
    private Instant finishedAt;

    @Column(name = "error_code")
    private String errorCode;

    @Column(name = "error_message")
    private String errorMessage;

    protected TransferStep() {
    }

    private TransferStep(
            UUID transferAttemptId,
            TransferStepName stepName
    ) {
        this.id = UUID.randomUUID();
        this.transferAttemptId = transferAttemptId;
        this.stepName = stepName;
        this.status = TransferStepStatus.PENDING;
    }

    public static TransferStep create(
            UUID transferAttemptId,
            TransferStepName stepName
    ) {
        if (transferAttemptId == null || stepName == null) {
            throw new IllegalArgumentException(
                    "Transfer attempt and step name are required"
            );
        }

        return new TransferStep(transferAttemptId, stepName);
    }

    public void start(Instant now) {
        requireStatus(TransferStepStatus.PENDING);

        this.status = TransferStepStatus.PROCESSING;
        this.startedAt = now;
    }

    public void complete(Instant now) {
        requireStatus(TransferStepStatus.PROCESSING);

        this.status = TransferStepStatus.SUCCESS;
        this.finishedAt = now;
        clearErrors();
    }

    public void fail(
            String errorCode,
            String errorMessage,
            Instant now
    ) {
        requireStatus(TransferStepStatus.PROCESSING);

        this.status = TransferStepStatus.FAILED;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.finishedAt = now;
    }

    public void skip(Instant now) {
        requireStatus(TransferStepStatus.PENDING);

        this.status = TransferStepStatus.SKIPPED;
        this.finishedAt = now;
    }

    public void startCompensation(Instant now) {
        requireStatus(TransferStepStatus.SUCCESS);

        this.status = TransferStepStatus.COMPENSATING;
        this.finishedAt = null;
    }

    public void completeCompensation(Instant now) {
        requireStatus(TransferStepStatus.COMPENSATING);

        this.status = TransferStepStatus.COMPENSATED;
        this.finishedAt = now;
    }

    private void requireStatus(TransferStepStatus expected) {
        if (this.status != expected) {
            throw new IllegalStateException(
                    "Invalid step status. Expected: " + expected
                            + ", current: " + this.status
            );
        }
    }

    private void clearErrors() {
        this.errorCode = null;
        this.errorMessage = null;
    }
}
