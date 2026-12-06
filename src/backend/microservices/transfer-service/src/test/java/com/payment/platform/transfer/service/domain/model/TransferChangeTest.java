package com.payment.platform.transfer.service.domain.model;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TransferChangeTest {

    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-12-06T18:30:00Z"),
            ZoneOffset.UTC
    );

    @Test
    void createShouldRecordChange() throws Exception {
        UUID transferId = UUID.randomUUID();
        UUID attemptId = UUID.randomUUID();

        TransferChange change = TransferChange.create(
                transferId,
                attemptId,
                "status",
                "PENDING",
                "PROCESSING",
                CLOCK
        );

        assertNotNull(getField(change, "id"));
        assertEquals(transferId, getField(change, "transferId"));
        assertEquals(attemptId, getField(change, "attemptId"));
        assertEquals("status", getField(change, "fieldName"));
        assertEquals("PENDING", getField(change, "oldValue"));
        assertEquals("PROCESSING", getField(change, "newValue"));
        assertEquals(
                Instant.parse("2026-12-06T18:30:00Z"),
                getField(change, "changedAt")
        );
    }

    private Object getField(Object target, String fieldName) throws ReflectiveOperationException {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
