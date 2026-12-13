package com.carmelosantana.deathdepot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

final class DepotPlanTest {

    private static List<Integer> stacks(int n) {
        return new ArrayList<>(IntStream.range(0, n).boxed().toList());
    }

    @Test
    void fullPlayerDeathNeedsTwoChests() {
        // 36 inventory + 4 armour + 1 offhand
        assertEquals(2, DepotPlan.chestsNeeded(41, DepotPlan.CHEST_SLOTS));
        assertEquals(1, DepotPlan.chestsNeeded(27, DepotPlan.CHEST_SLOTS));
        assertEquals(2, DepotPlan.chestsNeeded(28, DepotPlan.CHEST_SLOTS));
        assertEquals(0, DepotPlan.chestsNeeded(0, DepotPlan.CHEST_SLOTS));
    }

    @Test
    void partitionKeepsEveryStackBeyondTwentySeven() {
        List<Integer> drops = stacks(41);
        List<List<Integer>> batches = DepotPlan.partition(drops, DepotPlan.CHEST_SLOTS);

        assertEquals(2, batches.size());
        assertEquals(27, batches.get(0).size());
        assertEquals(14, batches.get(1).size());
        List<Integer> flattened = DepotPlan.leftoversFrom(batches, 0);
        assertEquals(drops, flattened, "no stack may be lost or reordered");
    }

    @Test
    void stacksWithoutAChestBecomeLeftovers() {
        List<List<Integer>> batches = DepotPlan.partition(stacks(41), DepotPlan.CHEST_SLOTS);
        // Only one chest location could be found: the second batch stays on the ground.
        List<Integer> leftovers = DepotPlan.leftoversFrom(batches, 1);
        assertEquals(14, leftovers.size());
        assertEquals(27, leftovers.get(0));
        assertEquals(40, leftovers.get(13));
    }

    @Test
    void noChestMeansEverythingIsLeftover() {
        List<List<Integer>> batches = DepotPlan.partition(stacks(5), DepotPlan.CHEST_SLOTS);
        assertEquals(stacks(5), DepotPlan.leftoversFrom(batches, 0));
        assertTrue(DepotPlan.leftoversFrom(batches, 1).isEmpty());
    }
}
