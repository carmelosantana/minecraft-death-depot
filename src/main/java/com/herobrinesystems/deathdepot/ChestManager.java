package com.herobrinesystems.deathdepot;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.List;
import java.util.UUID;
import java.util.HashMap;
import java.util.Map;

/**
 * Manages death chests - creation, access control, and expiration
 */
public class ChestManager implements Listener {
    
    private final DeathDepotPlugin plugin;
    private final NamespacedKey ownerKey;
    private final NamespacedKey creationTimeKey;
    private final Map<Location, UUID> deathChests;
    
    // 24 hours in milliseconds
    private static final long CHEST_LOCK_DURATION = 24 * 60 * 60 * 1000L;
    
    public ChestManager(DeathDepotPlugin plugin) {
        this.plugin = plugin;
        this.ownerKey = new NamespacedKey(plugin, "chest_owner");
        this.creationTimeKey = new NamespacedKey(plugin, "creation_time");
        this.deathChests = new HashMap<>();
    }
    
    /**
     * Create a death chest at the specified location with the given items
     * @param player The player who died
     * @param location The location where the player died
     * @param items The items to store in the chest
     * @return true if chest was created successfully
     */
    public boolean createDeathChest(Player player, Location location, List<ItemStack> items) {
        if (items.isEmpty()) {
            plugin.verboseLog("No items to store in death chest");
            return false;
        }
        
        plugin.verboseLog("Creating death chest with " + items.size() + " items");
        
        // Find a safe location for the chest
        Location chestLocation = findSafeChestLocation(location);
        if (chestLocation == null) {
            plugin.getLogger().warning("Could not find safe location for death chest!");
            player.sendMessage(Component.text("Could not find a safe location for death chest near death location", NamedTextColor.RED));
            return false;
        }
        
        plugin.verboseLog("Placing chest at: " + chestLocation.toString());
        
        // NEW APPROACH: Use Bukkit scheduler to place and populate chest
        // This ensures everything happens in the correct server tick context
        org.bukkit.Bukkit.getScheduler().runTask(plugin, () -> {
            Block block = chestLocation.getBlock();
            block.setType(Material.CHEST);
            
            plugin.verboseLog("Chest placed, waiting for state to stabilize...");
            
            // Wait one more tick for the chest to fully initialize
            org.bukkit.Bukkit.getScheduler().runTaskLater(plugin, () -> {
                Block chestBlock = chestLocation.getBlock();
                
                if (chestBlock.getType() != Material.CHEST) {
                    plugin.getLogger().severe("FAILED: Block is not a chest after placement!");
                    return;
                }
                
                // Get the chest state using a more reliable method
                org.bukkit.block.data.BlockData blockData = chestBlock.getBlockData();
                plugin.verboseLog("Block data type: " + blockData.getClass().getSimpleName());
                
                if (!(chestBlock.getState() instanceof Chest chest)) {
                    plugin.getLogger().severe("FAILED: Cannot get chest state!");
                    return;
                }
                
                Inventory inventory = chest.getInventory();
                plugin.verboseLog("Got chest inventory, size: " + inventory.getSize());
                
                // NEW METHOD: Use inventory holders directly
                int itemsStored = 0;
                for (int i = 0; i < items.size() && i < inventory.getSize(); i++) {
                    ItemStack item = items.get(i);
                    if (item != null && item.getType() != Material.AIR) {
                        inventory.setItem(i, item.clone());
                        itemsStored++;
                        plugin.verboseLog("Stored item in slot " + i + ": " + item.getType() + " x" + item.getAmount());
                    }
                }
                
                // CRITICAL: Don't call update() at all, let Bukkit handle it naturally
                plugin.verboseLog("Items stored: " + itemsStored + ". NOT calling update(), letting Bukkit persist naturally.");
                
                // Set metadata using the chest's persistent data container
                chest.getPersistentDataContainer().set(ownerKey, PersistentDataType.STRING, player.getUniqueId().toString());
                chest.getPersistentDataContainer().set(creationTimeKey, PersistentDataType.LONG, System.currentTimeMillis());
                
                // Track the chest
                deathChests.put(chestLocation, player.getUniqueId());
                
                // Notify player
                player.sendMessage(Component.text("Your items have been stored in a death chest at ", NamedTextColor.YELLOW)
                                 .append(Component.text(String.format("(%d, %d, %d)", 
                                       chestLocation.getBlockX(), 
                                       chestLocation.getBlockY(), 
                                       chestLocation.getBlockZ()), NamedTextColor.WHITE)));
                player.sendMessage(Component.text("The chest will be locked to you for 24 hours.", NamedTextColor.GRAY));
                
                // Verify after a few more ticks
                org.bukkit.Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    plugin.verboseLog("=== NATURAL PERSISTENCE CHECK (5 ticks later) ===");
                    Block verifyBlock = chestLocation.getBlock();
                    if (verifyBlock.getState() instanceof Chest verifyChest) {
                        Inventory verifyInv = verifyChest.getInventory();
                        int verifyCount = 0;
                        for (ItemStack content : verifyInv.getContents()) {
                            if (content != null && content.getType() != Material.AIR) {
                                verifyCount++;
                                plugin.verboseLog("Natural check - Found: " + content.getType() + " x" + content.getAmount());
                            }
                        }
                        plugin.verboseLog("Natural persistence check: " + verifyCount + " items found");
                        
                        if (verifyCount == 0) {
                            plugin.getLogger().severe("STILL FAILING: Natural persistence approach failed too!");
                            plugin.getLogger().severe("This might be a Paper/Minecraft version compatibility issue");
                            
                            // FINAL ATTEMPT: Try the absolute most basic approach
                            plugin.verboseLog("FINAL ATTEMPT: Using InventoryHolder interface...");
                            org.bukkit.inventory.InventoryHolder holder = verifyChest;
                            Inventory finalInv = holder.getInventory();
                            
                            for (int i = 0; i < items.size() && i < finalInv.getSize(); i++) {
                                ItemStack item = items.get(i);
                                if (item != null && item.getType() != Material.AIR) {
                                    finalInv.setItem(i, item.clone());
                                }
                            }
                            plugin.verboseLog("Final attempt completed - no update() calls made");
                        } else {
                            plugin.debugLog("SUCCESS! Death chest created with " + verifyCount + " items");
                        }
                    }
                }, 5L);
                
            }, 2L); // Wait 2 ticks for chest to initialize
        });
        
        return true; // Return true optimistically since we're using async approach
    }
    
    /**
     * Find a safe location to place a chest near the death location
     * @param deathLocation The location where the player died
     * @return A safe location for the chest, or null if none found
     */
    private Location findSafeChestLocation(Location deathLocation) {
        World world = deathLocation.getWorld();
        int x = deathLocation.getBlockX();
        int y = deathLocation.getBlockY();
        int z = deathLocation.getBlockZ();
        
        // Try the exact death location first
        if (isValidChestLocation(world, x, y, z)) {
            return new Location(world, x, y, z);
        }
        
        // Search in expanding radius
        for (int radius = 1; radius <= 5; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    for (int dy = -2; dy <= 2; dy++) {
                        if (isValidChestLocation(world, x + dx, y + dy, z + dz)) {
                            return new Location(world, x + dx, y + dy, z + dz);
                        }
                    }
                }
            }
        }
        
        return null;
    }
    
    /**
     * Check if a location is valid for placing a chest
     * @param world The world
     * @param x X coordinate
     * @param y Y coordinate
     * @param z Z coordinate
     * @return true if location is valid
     */
    private boolean isValidChestLocation(World world, int x, int y, int z) {
        if (y < world.getMinHeight() || y >= world.getMaxHeight()) {
            return false;
        }
        
        Block block = world.getBlockAt(x, y, z);
        Block below = world.getBlockAt(x, y - 1, z);
        
        // Check if block can be replaced and there's solid ground below
        return (block.getType() == Material.AIR || isReplaceable(block.getType())) &&
               below.getType().isSolid() && !isReplaceable(below.getType());
    }
    
    /**
     * Check if a material can be replaced (like air, water, tall grass, etc.)
     * @param material The material to check
     * @return true if the material can be replaced
     */
    private boolean isReplaceable(Material material) {
        return material == Material.AIR ||
               material == Material.WATER ||
               material == Material.LAVA ||
               material == Material.SHORT_GRASS ||
               material == Material.TALL_GRASS ||
               material == Material.FERN ||
               material == Material.LARGE_FERN ||
               material == Material.DEAD_BUSH ||
               material == Material.SEAGRASS ||
               material == Material.TALL_SEAGRASS ||
               material == Material.KELP ||
               material == Material.KELP_PLANT ||
               material == Material.SNOW ||
               material == Material.VINE ||
               material == Material.CAVE_VINES ||
               material == Material.CAVE_VINES_PLANT;
    }
    
    @EventHandler(priority = EventPriority.HIGH)
    public void onChestOpen(InventoryOpenEvent event) {
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }
        
        if (!(event.getInventory().getHolder() instanceof Chest chest)) {
            return;
        }
        
        // Check if this is a death chest
        String ownerUuidStr = chest.getPersistentDataContainer().get(ownerKey, PersistentDataType.STRING);
        if (ownerUuidStr == null) {
            return; // Not a death chest
        }
        
        UUID ownerUuid = UUID.fromString(ownerUuidStr);
        Long creationTime = chest.getPersistentDataContainer().get(creationTimeKey, PersistentDataType.LONG);
        
        if (creationTime == null) {
            return; // Invalid death chest
        }
        
        // Check if chest is still locked
        long currentTime = System.currentTimeMillis();
        boolean isLocked = (currentTime - creationTime) < CHEST_LOCK_DURATION;
        
        if (isLocked && !player.getUniqueId().equals(ownerUuid)) {
            // Chest is locked and player is not the owner
            event.setCancelled(true);
            
            long timeLeft = CHEST_LOCK_DURATION - (currentTime - creationTime);
            long hoursLeft = timeLeft / (60 * 60 * 1000);
            long minutesLeft = (timeLeft % (60 * 60 * 1000)) / (60 * 1000);
            
            player.sendMessage(Component.text("This death chest is locked for ", NamedTextColor.RED)
                             .append(Component.text(hoursLeft + "h " + minutesLeft + "m", NamedTextColor.WHITE))
                             .append(Component.text(" more.", NamedTextColor.RED)));
        } else if (!isLocked) {
            // Chest has expired, it's now public
            player.sendMessage(Component.text("This death chest has expired and is now public.", NamedTextColor.YELLOW));
        }
        
        // Check if chest becomes empty after this access and schedule consumption check
        if (!event.isCancelled()) {
            scheduleChestConsumptionCheck(chest, player);
        }
    }
    
    @EventHandler(priority = EventPriority.HIGH)
    public void onChestBreak(BlockBreakEvent event) {
        if (event.getBlock().getType() != Material.CHEST) {
            return;
        }
        
        if (!(event.getBlock().getState() instanceof Chest chest)) {
            return;
        }
        
        // Check if this is a death chest
        String ownerUuidStr = chest.getPersistentDataContainer().get(ownerKey, PersistentDataType.STRING);
        if (ownerUuidStr == null) {
            return; // Not a death chest
        }
        
        Player player = event.getPlayer();
        UUID ownerUuid = UUID.fromString(ownerUuidStr);
        Long creationTime = chest.getPersistentDataContainer().get(creationTimeKey, PersistentDataType.LONG);
        
        if (creationTime == null) {
            return; // Invalid death chest
        }
        
        // Check if chest is still locked
        long currentTime = System.currentTimeMillis();
        boolean isLocked = (currentTime - creationTime) < CHEST_LOCK_DURATION;
        
        if (isLocked && !player.getUniqueId().equals(ownerUuid)) {
            // Chest is locked and player is not the owner
            event.setCancelled(true);
            
            long timeLeft = CHEST_LOCK_DURATION - (currentTime - creationTime);
            long hoursLeft = timeLeft / (60 * 60 * 1000);
            long minutesLeft = (timeLeft % (60 * 60 * 1000)) / (60 * 1000);
            
            player.sendMessage(Component.text("This death chest is locked for ", NamedTextColor.RED)
                             .append(Component.text(hoursLeft + "h " + minutesLeft + "m", NamedTextColor.WHITE))
                             .append(Component.text(" more.", NamedTextColor.RED)));
        } else {
            // Remove from tracking and prevent chest item drop
            deathChests.remove(event.getBlock().getLocation());
            
            // Drop the chest contents but not the chest block itself
            Inventory inventory = chest.getInventory();
            Location dropLocation = event.getBlock().getLocation().add(0.5, 0.5, 0.5);
            
            for (ItemStack item : inventory.getContents()) {
                if (item != null && item.getType() != Material.AIR) {
                    event.getBlock().getWorld().dropItemNaturally(dropLocation, item);
                }
            }
            
            // Clear inventory and prevent ANY drops from this event
            inventory.clear();
            event.setDropItems(false);
            event.setCancelled(true); // Cancel the event entirely to prevent any drops
            
            // Manually destroy the block without any drops
            event.getBlock().setType(Material.AIR);
            
            // Notify the player that the death chest has been consumed
            player.sendMessage(Component.text("The death chest has been consumed and cannot be recovered.", NamedTextColor.YELLOW));
            
            plugin.debugLog("Death chest at " + event.getBlock().getLocation() + " was broken and consumed by " + player.getName());
        }
    }
    
    /**
     * Save all chest data (for plugin disable)
     */
    public void saveAllChests() {
        // Death chests are persistent via PersistentDataContainer
        // No additional saving needed
        plugin.getLogger().info("Saved " + deathChests.size() + " death chest records");
    }
    
    /**
     * Schedule a check to see if the chest should be consumed (destroyed after being emptied)
     * @param chest The chest to check
     * @param player The player who accessed the chest
     */
    private void scheduleChestConsumptionCheck(Chest chest, Player player) {
        // Schedule check for next tick to allow inventory changes to process
        org.bukkit.Bukkit.getScheduler().runTask(plugin, () -> {
            checkAndConsumeEmptyChest(chest, player);
        });
    }
    
    /**
     * Check if a death chest is empty and consume it if so
     * @param chest The chest to check
     * @param player The player who accessed the chest (for notification)
     */
    private void checkAndConsumeEmptyChest(Chest chest, Player player) {
        if (!isDeathChest(chest)) {
            return;
        }
        
        Inventory inventory = chest.getInventory();
        boolean isEmpty = true;
        
        // Check if chest is truly empty
        for (ItemStack item : inventory.getContents()) {
            if (item != null && item.getType() != Material.AIR) {
                isEmpty = false;
                break;
            }
        }
        
        if (isEmpty) {
            // Chest is empty, consume it
            Location chestLocation = chest.getLocation();
            Block chestBlock = chestLocation.getBlock();
            
            // Remove from tracking first
            deathChests.remove(chestLocation);
            
            // Clear the chest's persistent data to mark it as no longer a death chest
            chest.getPersistentDataContainer().remove(ownerKey);
            chest.getPersistentDataContainer().remove(creationTimeKey);
            
            // Destroy the chest block without dropping it
            chestBlock.setType(Material.AIR);
            
            // Notify the player
            player.sendMessage(Component.text("The death chest has been consumed after retrieving all items.", NamedTextColor.YELLOW));
            
            plugin.debugLog("Death chest at " + chestLocation + " was consumed after being emptied by " + player.getName());
        }
    }
    
    /**
     * Handle inventory interactions to check for chest consumption
     */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onInventoryClick(org.bukkit.event.inventory.InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        
        if (!(event.getInventory().getHolder() instanceof Chest chest)) {
            return;
        }
        
        if (!isDeathChest(chest)) {
            return;
        }
        
        // Schedule consumption check after the click is processed
        org.bukkit.Bukkit.getScheduler().runTask(plugin, () -> {
            checkAndConsumeEmptyChest(chest, player);
        });
    }
    
    /**
     * Handle inventory close to check for chest consumption
     */
    @EventHandler(priority = EventPriority.MONITOR) 
    public void onInventoryClose(org.bukkit.event.inventory.InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }
        
        if (!(event.getInventory().getHolder() instanceof Chest chest)) {
            return;
        }
        
        if (!isDeathChest(chest)) {
            return;
        }
        
        // Schedule consumption check after inventory is closed
        org.bukkit.Bukkit.getScheduler().runTask(plugin, () -> {
            checkAndConsumeEmptyChest(chest, player);
        });
    }
    
    /**
     * Check if a chest is a death chest
     * @param chest The chest to check
     * @return true if it's a death chest
     */
    private boolean isDeathChest(Chest chest) {
        return chest.getPersistentDataContainer().has(ownerKey, PersistentDataType.STRING);
    }
    
    /**
     * Prevent any chest items from dropping from death chests
     * This is a safety net to catch any drops we might have missed
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onItemDrop(org.bukkit.event.entity.ItemSpawnEvent event) {
        ItemStack item = event.getEntity().getItemStack();
        
        // Check if this is a chest item being dropped
        if (item.getType() != Material.CHEST) {
            return;
        }
        
        Location dropLocation = event.getLocation();
        
        // Check if there was a death chest at this location recently
        // We'll check a small radius around the drop location
        for (Location chestLoc : deathChests.keySet()) {
            if (chestLoc.getWorld().equals(dropLocation.getWorld()) &&
                chestLoc.distance(dropLocation) < 2.0) {
                
                // This chest item is likely from a death chest, prevent it from spawning
                event.setCancelled(true);
                plugin.debugLog("Prevented chest item drop near death chest location at " + dropLocation);
                return;
            }
        }
    }
    
    /**
     * Additional safety: Prevent death chest blocks from being picked up
     */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onEntityPickupItem(org.bukkit.event.entity.EntityPickupItemEvent event) {
        // Only handle player pickups
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        
        ItemStack item = event.getItem().getItemStack();
        
        // Check if this is a chest item
        if (item.getType() != Material.CHEST) {
            return;
        }
        
        Location itemLocation = event.getItem().getLocation();
        
        // Check if this chest item might be from a death chest
        for (Location chestLoc : deathChests.keySet()) {
            if (chestLoc.getWorld().equals(itemLocation.getWorld()) &&
                chestLoc.distance(itemLocation) < 3.0) {
                
                // Remove the item entity to prevent pickup
                event.getItem().remove();
                event.setCancelled(true);
                
                player.sendMessage(Component.text("Death chest blocks cannot be recovered.", NamedTextColor.RED));
                plugin.debugLog("Prevented player " + player.getName() + " from picking up death chest item");
                return;
            }
        }
    }
}
