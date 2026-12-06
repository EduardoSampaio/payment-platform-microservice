package com.payment.platform.transfer.service.domain.model;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransferStepTest {

    private static final Instant STARTED_AT = Instant.parse("2026-12-06T18:20:00Z");
    private static final Instant FINISHED_AT = Instant.parse("2026-12-06T18:21:00Z");

    @Test
    void createShouldInitializePendingStep() throws Exception {
        UUID attemptId = UUID.randomUUID();

        TransferStep step = TransferStep.create(attemptId, TransferStepName.DEBIT_SOURCE_ACCOUNT);

        assertNotNull(getField(step, "id"));
        assertEquals(attemptId, getField(step, "transferAttemptId"));
        assertEquals(TransferStepName.DEBIT_SOURCE_ACCOUNT, getField(step, "stepName"));
        assertEquals(TransferStepStatus.PENDING, getField(step, "status"));
    }

    @Test
    void createShouldRejectMissingAttemptOrStepName() {
        assertThrows(IllegalArgumentException.class,
                () -> TransferStep.create(null, TransferStepName.FINALIZE_TRANSFER));
        assertThrows(IllegalArgumentException.class,
                () -> TransferStep.create(UUID.randomUUID(), null));
    }

    @Test
    void completeShouldMoveFromProcessingToSuccess() throws Exception {
        TransferStep step = createPendingStep();

        step.start(STARTED_AT);
        step.complete(FINISHED_AT);

        assertEquals(TransferStepStatus.SUCCESS, getField(step, "status"));
        assertEquals(STARTED_AT, getField(step, "startedAt"));
        assertEquals(FINISHED_AT, getField(step, "finishedAt"));
        assertNull(getField(step, "errorCode"));
        assertNull(getField(step, "errorMessage"));
    }

    @Test
    void failShouldStoreErrorAndFinishedTimestamp() throws Exception {
        TransferStep step = createPendingStep();

        step.start(STARTED_AT);
        step.fail("INSUFFICIENT_FUNDS", "Source account has insufficient funds", FINISHED_AT);

        assertEquals(TransferStepStatus.FAILED, getField(step, "status"));
        assertEquals("INSUFFICIENT_FUNDS", getField(step, "errorCode"));
        assertEquals("Source account has insufficient funds", getField(step, "errorMessage"));
        assertEquals(FINISHED_AT, getField(step, "finishedAt"));
    }

    @Test
    void skipShouldMoveFromPendingToSkipped() throws Exception {
        TransferStep step = createPendingStep();

        step.skip(FINISHED_AT);

        assertEquals(TransferStepStatus.SKIPPED, getField(step, "status"));
        assertEquals(FINISHED_AT, getField(step, "finishedAt"));
    }

    @Test
    void compensationShouldMoveFromSuccessToCompensated() throws Exception {
        TransferStep step = createPendingStep();
        step.start(STARTED_AT);
        step.complete(FINISHED_AT);

        step.startCompensation(Instant.parse("2026-12-06T18:22:00Z"));
        assertEquals(TransferStepStatus.COMPENSATING, getField(step, "status"));
        assertNull(getField(step, "finishedAt"));

        step.completeCompensation(Instant.parse("2026-12-06T18:23:00Z"));
        assertEquals(TransferStepStatus.COMPENSATED, getField(step, "status"));
        assertEquals(
                Instant.parse("2026-12-06T18:23:00Z"),
                getField(step, "finishedAt")
        );
    }

    @Test
    void operationsShouldRejectInvalidCurrentStatus() {
        TransferStep step = createPendingStep();

        assertThrows(IllegalStateException.class, () -> step.complete(FINISHED_AT));
        assertThrows(IllegalStateException.class,
                () -> step.fail("ERROR", "Error", FINISHED_AT));
        assertThrows(IllegalStateException.class,
                () -> step.startCompensation(FINISHED_AT));
        assertThrows(IllegalStateException.class,
                () -> step.completeCompensation(FINISHED_AT));
    }

    private TransferStep createPendingStep() {
        return TransferStep.create(
                UUID.randomUUID(),
                TransferStepName.DEBIT_SOURCE_ACCOUNT
        );
    }

    private Object getField(Object target, String fieldName) throws ReflectiveOperationException {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(target);
    }
}
