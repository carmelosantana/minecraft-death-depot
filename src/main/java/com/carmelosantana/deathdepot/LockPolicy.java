package com.carmelosantana.deathdepot;

import java.util.UUID;

/**
 * Server-free lock rules for a death chest: who may take items out, and for how long.
 */
final class LockPolicy {

    /** How long a death chest stays locked to its owner, in milliseconds (24 hours). */
    static final long LOCK_DURATION_MILLIS = 24L * 60 * 60 * 1000;

    private LockPolicy() {
    }

    static boolean isLocked(long creationMillis, long nowMillis) {
        return nowMillis - creationMillis < LOCK_DURATION_MILLIS;
    }

    /** True when {@code actor} may not access a chest owned by {@code owner} created at {@code creationMillis}. */
    static boolean deniesAccess(UUID owner, long creationMillis, UUID actor, long nowMillis) {
        return isLocked(creationMillis, nowMillis) && !owner.equals(actor);
    }

    static long remainingMillis(long creationMillis, long nowMillis) {
        return Math.max(0L, LOCK_DURATION_MILLIS - (nowMillis - creationMillis));
    }

    /** Remaining lock time as {@code "<h>h <m>m"}. */
    static String formatRemaining(long creationMillis, long nowMillis) {
        long left = remainingMillis(creationMillis, nowMillis);
        long hours = left / (60 * 60 * 1000);
        long minutes = (left % (60 * 60 * 1000)) / (60 * 1000);
        return hours + "h " + minutes + "m";
    }
}
