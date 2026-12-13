package com.carmelosantana.deathdepot;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.ArrayList;
import java.util.logging.Level;

/**
 * Handles player death events and applies the appropriate death mode
 */
public class DeathHandler implements Listener {

    private final DeathDepotPlugin plugin;
    private final ConfigManager configManager;
    private final ChestManager chestManager;

    public DeathHandler(DeathDepotPlugin plugin, ConfigManager configManager, ChestManager chestManager) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.chestManager = chestManager;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        DeathMode mode = configManager.getDeathMode(player, player.getWorld());

        plugin.getLogger().info("Player " + player.getName() + " died in " + player.getWorld().getName() +
                               " with mode: " + mode.getDisplayName());

        switch (mode) {
            case RETAIN_INVENTORY -> handleRetainInventory(event);
            case DEATH_CHEST -> handleDeathChest(event);
            case DEFAULT -> {
                // Let vanilla behavior handle it
                plugin.getLogger().fine("Using default death behavior for " + player.getName());
            }
        }
    }

    /**
     * Handle retain inventory mode - player keeps all items
     */
    private void handleRetainInventory(PlayerDeathEvent event) {
        Player player = event.getEntity();

        // Clear all drops to prevent duplication
        event.getDrops().clear();

        // Set keep inventory and experience
        event.setKeepInventory(true);
        event.setKeepLevel(false); // Keep inventory but lose experience levels
        event.setShouldDropExperience(true);

        plugin.getLogger().fine("Retained inventory for " + player.getName());
    }

    /**
     * Handle death chest mode - store the drops in owner-locked chest(s).
     *
     * <p>Chests are created and verified synchronously inside this event. Only stacks that were
     * verified to be inside a chest are removed from the drops; everything else stays on the ground.
     */
    private void handleDeathChest(PlayerDeathEvent event) {
        Player player = event.getEntity();
        if (event.getKeepInventory()) {
            plugin.getLogger().fine("Keep-inventory already set for " + player.getName() + "; no death chest needed");
            return;
        }
        List<ItemStack> drops = new ArrayList<>(event.getDrops());
        if (drops.isEmpty()) {
            plugin.getLogger().fine("No items to store in death chest for " + player.getName());
            return;
        }
        plugin.verboseLog("Death event drops size: " + drops.size());

        List<ItemStack> leftovers;
        try {
            leftovers = chestManager.storeInDeathChests(player, player.getLocation(), drops);
        } catch (RuntimeException e) {
            // Never lose items: leave the vanilla drops untouched.
            plugin.getLogger().log(Level.SEVERE, "Death chest creation failed for " + player.getName()
                    + "; leaving items on the ground", e);
            return;
        }

        event.getDrops().clear();
        event.getDrops().addAll(leftovers);
        event.setKeepInventory(false);
        event.setKeepLevel(false);

        plugin.getLogger().fine("Death chest for " + player.getName() + ": stored "
                + (drops.size() - leftovers.size()) + " of " + drops.size() + " stacks");
    }
}
