package com.carmelosantana.deathdepot;

import java.util.ArrayList;
import java.util.List;

/**
 * Server-free planning for death chests: how many chests a death needs, how the drop stacks are
 * split across them, and what is left over when not enough chests can be placed.
 *
 * <p>Nothing in here ever drops an element: every input stack ends up in exactly one batch or in
 * the leftovers, so the caller can always put the leftovers back on the ground.
 */
final class DepotPlan {

    /** Slots in one single (non-double) chest. */
    static final int CHEST_SLOTS = 27;

    private DepotPlan() {
    }

    /**
     * @param stacks number of non-empty stacks to store
     * @param slotsPerChest slots in one chest
     * @return chests needed to hold every stack
     */
    static int chestsNeeded(int stacks, int slotsPerChest) {
        if (slotsPerChest <= 0) {
            throw new IllegalArgumentException("slotsPerChest must be positive");
        }
        if (stacks <= 0) {
            return 0;
        }
        return (stacks + slotsPerChest - 1) / slotsPerChest;
    }

    /**
     * Split {@code items} into consecutive batches of at most {@code size} elements, preserving order.
     */
    static <T> List<List<T>> partition(List<T> items, int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("size must be positive");
        }
        List<List<T>> batches = new ArrayList<>();
        for (int i = 0; i < items.size(); i += size) {
            batches.add(new ArrayList<>(items.subList(i, Math.min(items.size(), i + size))));
        }
        return batches;
    }

    /**
     * Everything in the batches from index {@code fromBatch} on, flattened: the stacks that have no
     * chest to go into and must stay on the ground.
     */
    static <T> List<T> leftoversFrom(List<List<T>> batches, int fromBatch) {
        List<T> leftovers = new ArrayList<>();
        for (int i = Math.max(0, fromBatch); i < batches.size(); i++) {
            leftovers.addAll(batches.get(i));
        }
        return leftovers;
    }
}
