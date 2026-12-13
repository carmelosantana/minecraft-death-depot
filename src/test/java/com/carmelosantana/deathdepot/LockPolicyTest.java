package com.carmelosantana.deathdepot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;

final class LockPolicyTest {

    private static final UUID OWNER = UUID.randomUUID();
    private static final UUID OTHER = UUID.randomUUID();
    private static final long CREATED = 1_000_000L;

    @Test
    void nonOwnerIsDeniedWhileLocked() {
        assertTrue(LockPolicy.deniesAccess(OWNER, CREATED, OTHER, CREATED + 1));
        assertFalse(LockPolicy.deniesAccess(OWNER, CREATED, OWNER, CREATED + 1));
    }

    @Test
    void lockExpiresAfterTwentyFourHours() {
        long expiry = CREATED + LockPolicy.LOCK_DURATION_MILLIS;
        assertTrue(LockPolicy.isLocked(CREATED, expiry - 1));
        assertFalse(LockPolicy.isLocked(CREATED, expiry));
        assertFalse(LockPolicy.deniesAccess(OWNER, CREATED, OTHER, expiry));
    }

    @Test
    void remainingTimeIsFormatted() {
        long now = CREATED + LockPolicy.LOCK_DURATION_MILLIS - (2 * 60 + 5) * 60_000L;
        assertEquals("2h 5m", LockPolicy.formatRemaining(CREATED, now));
        assertEquals("0h 0m", LockPolicy.formatRemaining(CREATED, CREATED + 2 * LockPolicy.LOCK_DURATION_MILLIS));
    }
}
