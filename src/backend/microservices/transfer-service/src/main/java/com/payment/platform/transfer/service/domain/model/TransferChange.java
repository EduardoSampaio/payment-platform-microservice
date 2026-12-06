package com.payment.platform.transfer.service.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "transfer_changes")
public class TransferChange {

    @Id
    private UUID id;

    @Column(name = "transfer_id", nullable = false)
    private UUID transferId;

    @Column(name = "attempt_id", nullable = false)
    private UUID attemptId;

    @Column(name = "field_name", nullable = false)
    private String fieldName;

    @Column(columnDefinition = "TEXT")
    private String oldValue;

    @Column(columnDefinition = "TEXT")
    private String newValue;

    @Column(name = "changed_at", nullable = false)
    private Instant changedAt;

    public static TransferChange create(UUID transferId,
                                        UUID attemptId,
                                        String fieldName,
                                        String oldValue,
                                        String newValue,
                                        Clock clock) {
        Instant now = Instant.now(clock);
        TransferChange change = new TransferChange();
        change.id = UUID.randomUUID();
        change.transferId = transferId;
        change.attemptId = attemptId;
        change.fieldName = fieldName;
        change.oldValue = oldValue;
        change.newValue = newValue;
        change.changedAt = now;
        return change;
    }
}