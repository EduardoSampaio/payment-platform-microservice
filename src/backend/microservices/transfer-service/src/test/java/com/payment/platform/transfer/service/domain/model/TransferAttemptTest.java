package com.payment.platform.transfer.service.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.lang.reflect.Field;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TransferAttemptTest {

    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-12-06T18:10:00Z"),
            ZoneOffset.UTC
    );

    @Test
    void createShouldStartAttempt() throws Exception {
        UUID transferId = UUID.randomUUID();

        TransferAttempt attempt = TransferAttempt.create(transferId, 1, CLOCK);

        assertNotNull(getField(attempt, "id"));
        assertEquals(transferId, getField(attempt, "transferId"));
        assertEquals(1, getField(attempt, "attemptNumber"));
        assertEquals(TransferAttemptStatus.STARTED, getField(attempt, "status"));
        assertEquals(
                Instant.parse("2026-12-06T18:10:00Z"),
                getField(attempt, "startedAt")
        );
    }

    private Object getField(Object target, String fieldName) throws ReflectiveOperationException {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
