package com.payment.platform.transfer.service.domain.model;

import com.payment.platform.transfer.service.domain.exception.DomainException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransferTest {

    private static final UUID SOURCE_ACCOUNT_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID DESTINATION_ACCOUNT_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-12-06T18:00:00Z"),
            ZoneOffset.UTC
    );

    @Test
    void createShouldInitializePendingTransfer() {
        Transfer transfer = Transfer.create(
                SOURCE_ACCOUNT_ID,
                DESTINATION_ACCOUNT_ID,
                new BigDecimal("125.50"),
                "  transfer-key  ",
                CLOCK
        );

        assertNotNull(transfer.getId());
        assertEquals(SOURCE_ACCOUNT_ID, transfer.getSourceAccountId());
        assertEquals(DESTINATION_ACCOUNT_ID, transfer.getDestinationAccountId());
        assertEquals(new BigDecimal("125.50"), transfer.getAmount());
        assertEquals(TransferStatus.PENDING, transfer.getStatus());
        assertEquals("transfer-key", transfer.getIdempotencyKey());
        assertEquals(Instant.parse("2026-12-06T18:00:00Z"), transfer.getCreatedAt());
        assertEquals(Instant.parse("2026-12-06T18:00:00Z"), transfer.getUpdatedAt());
    }

    @Test
    void createShouldRejectNullAccounts() {
        assertThrows(NullPointerException.class, () -> Transfer.create(
                null,
                DESTINATION_ACCOUNT_ID,
                BigDecimal.TEN,
                "key",
                CLOCK
        ));
        assertThrows(NullPointerException.class, () -> Transfer.create(
                SOURCE_ACCOUNT_ID,
                null,
                BigDecimal.TEN,
                "key",
                CLOCK
        ));
    }

    @Test
    void createShouldRejectNullOrNonPositiveAmount() {
        assertThrows(DomainException.class, () -> Transfer.create(
                SOURCE_ACCOUNT_ID,
                DESTINATION_ACCOUNT_ID,
                null,
                "key",
                CLOCK
        ));
        assertThrows(DomainException.class, () -> Transfer.create(
                SOURCE_ACCOUNT_ID,
                DESTINATION_ACCOUNT_ID,
                BigDecimal.ZERO,
                "key",
                CLOCK
        ));
        assertThrows(DomainException.class, () -> Transfer.create(
                SOURCE_ACCOUNT_ID,
                DESTINATION_ACCOUNT_ID,
                new BigDecimal("-1"),
                "key",
                CLOCK
        ));
    }

    @Test
    void createShouldRejectInvalidIdempotencyKey() {
        assertThrows(DomainException.class, () -> Transfer.create(
                SOURCE_ACCOUNT_ID,
                DESTINATION_ACCOUNT_ID,
                BigDecimal.ONE,
                null,
                CLOCK
        ));
        assertThrows(DomainException.class, () -> Transfer.create(
                SOURCE_ACCOUNT_ID,
                DESTINATION_ACCOUNT_ID,
                BigDecimal.ONE,
                " ",
                CLOCK
        ));
        assertThrows(DomainException.class, () -> Transfer.create(
                SOURCE_ACCOUNT_ID,
                DESTINATION_ACCOUNT_ID,
                BigDecimal.ONE,
                "x".repeat(256),
                CLOCK
        ));
    }

    @Test
    void changeStatusShouldFollowValidTransition() {
        Transfer transfer = createTransfer("valid-transition");

        transfer.changeStatus(TransferStatus.PROCESSING);
        transfer.changeStatus(TransferStatus.COMPLETED);

        assertEquals(TransferStatus.COMPLETED, transfer.getStatus());
    }

    @Test
    void changeStatusShouldAllowReconciliationFlow() {
        Transfer transfer = createTransfer("reconciliation");

        transfer.changeStatus(TransferStatus.PROCESSING);
        transfer.changeStatus(TransferStatus.REQUIRES_RECONCILIATION);
        transfer.changeStatus(TransferStatus.PROCESSING);
        transfer.changeStatus(TransferStatus.COMPLETED);

        assertEquals(TransferStatus.COMPLETED, transfer.getStatus());
    }

    @Test
    void changeStatusShouldRejectInvalidTransition() {
        Transfer transfer = createTransfer("invalid-transition");

        assertThrows(DomainException.class,
                () -> transfer.changeStatus(TransferStatus.COMPLETED));
    }

    @Test
    void changeStatusShouldRejectNullStatus() {
        Transfer transfer = createTransfer("null-status");

        assertThrows(DomainException.class, () -> transfer.changeStatus(null));
    }

    @Test
    void changeStatusShouldRejectRepeatedStatus() {
        Transfer transfer = createTransfer("repeated-status");

        assertThrows(DomainException.class,
                () -> transfer.changeStatus(TransferStatus.PENDING));
    }

    @Test
    void changeStatusShouldRejectTransitionFromTerminalStatus() {
        Transfer transfer = createTransfer("terminal-status");

        transfer.changeStatus(TransferStatus.PROCESSING);
        transfer.changeStatus(TransferStatus.COMPLETED);

        assertThrows(DomainException.class,
                () -> transfer.changeStatus(TransferStatus.FAILED));
    }

    private Transfer createTransfer(String idempotencyKey) {
        return Transfer.create(
                SOURCE_ACCOUNT_ID,
                DESTINATION_ACCOUNT_ID,
                BigDecimal.TEN,
                idempotencyKey,
                CLOCK
        );
    }
}
