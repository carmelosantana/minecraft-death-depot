package com.herobrinesystems.deathdepot;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.ArrayList;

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
    
    @EventHandler(priority = EventPriority.LOWEST)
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
     * Handle death chest mode - create chest with player's items
     */
    private void handleDeathChest(PlayerDeathEvent event) {
        Player player = event.getEntity();
        List<ItemStack> drops = new ArrayList<>(event.getDrops());
        
        // Debug logging
        plugin.getLogger().info("Death event drops size: " + event.getDrops().size());
        plugin.getLogger().info("Copied drops size: " + drops.size());
        for (int i = 0; i < drops.size(); i++) {
            ItemStack item = drops.get(i);
            if (item != null) {
                plugin.getLogger().info("Item " + i + ": " + item.getType() + " x" + item.getAmount());
            }
        }
        
        // Only create chest if there are items to store
        if (!drops.isEmpty()) {
            boolean chestCreated = chestManager.createDeathChest(player, player.getLocation(), drops);
            
            if (chestCreated) {
                // Clear drops since they're now in the chest
                event.getDrops().clear();
                
                // Player loses inventory but items are safe in chest
                event.setKeepInventory(false);
                event.setKeepLevel(false);
                
                plugin.getLogger().fine("Created death chest for " + player.getName() + 
                                       " with " + drops.size() + " item stacks");
            } else {
                // Fallback to default behavior if chest creation failed
                plugin.getLogger().warning("Failed to create death chest for " + player.getName() + 
                                          ", using default death behavior");
            }
        } else {
            plugin.getLogger().fine("No items to store in death chest for " + player.getName());
        }
    }
}
