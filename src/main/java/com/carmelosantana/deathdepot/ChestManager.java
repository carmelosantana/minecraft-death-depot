package com.carmelosantana.deathdepot;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.Chest;
import org.bukkit.block.DoubleChest;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Levelled;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;

/**
 * Manages death chests - creation, access control, and expiration.
 *
 * <p>Item safety rule: a stack is only removed from the death drops after it has been verified to
 * be inside a placed, owner-locked chest. Anything that cannot be stored is returned to the caller
 * as a leftover so it stays on the ground.
 */
public class ChestManager implements Listener {

    private static final BlockFace[] HORIZONTAL = {BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST};
    private static final int SEARCH_RADIUS = 5;

    private final DeathDepotPlugin plugin;
    private final NamespacedKey ownerKey;
    private final NamespacedKey creationTimeKey;

    public ChestManager(DeathDepotPlugin plugin) {
        this.plugin = plugin;
        this.ownerKey = new NamespacedKey(plugin, "chest_owner");
        this.creationTimeKey = new NamespacedKey(plugin, "creation_time");
    }

    /**
     * Store items in one or more owner-locked death chests near {@code location}, synchronously.
     * Must be called on the main thread (the death event already is).
     *
     * @param player The owner of the chest(s)
     * @param location The location where the player died
     * @param items The items to store
     * @return the stacks that could NOT be stored; the caller must keep these as ground drops
     */
    public List<ItemStack> storeInDeathChests(Player player, Location location, List<ItemStack> items) {
        List<ItemStack> stacks = new ArrayList<>(items.size());
        for (ItemStack item : items) {
            if (item != null && !item.getType().isAir() && item.getAmount() > 0) {
                stacks.add(item);
            }
        }
        if (stacks.isEmpty()) {
            return new ArrayList<>();
        }

        List<List<ItemStack>> batches = DepotPlan.partition(stacks, DepotPlan.CHEST_SLOTS);
        List<Location> spots = findSafeChestLocations(location, batches.size());
        List<ItemStack> leftovers = new ArrayList<>();
        List<Location> placed = new ArrayList<>();

        for (int i = 0; i < batches.size(); i++) {
            List<ItemStack> batch = batches.get(i);
            if (i < spots.size() && placeDeathChest(spots.get(i), player.getUniqueId(), batch)) {
                placed.add(spots.get(i));
            } else {
                leftovers.addAll(batch);
            }
        }

        for (Location chestLocation : placed) {
            player.sendMessage(Component.text("Your items have been stored in a death chest at ", NamedTextColor.YELLOW)
                    .append(Component.text(String.format("(%d, %d, %d)",
                            chestLocation.getBlockX(), chestLocation.getBlockY(), chestLocation.getBlockZ()),
                            NamedTextColor.WHITE)));
        }
        if (!placed.isEmpty()) {
            player.sendMessage(Component.text("The chest will be locked to you for 24 hours.", NamedTextColor.GRAY));
        }
        if (!leftovers.isEmpty()) {
            plugin.getLogger().warning("Could not store " + leftovers.size() + " stack(s) for " + player.getName()
                    + " in a death chest; leaving them on the ground");
            player.sendMessage(Component.text(leftovers.size() + " item stack(s) could not be stored in a death chest"
                    + " and were dropped at your death location.", NamedTextColor.RED));
        }
        plugin.debugLog("Death chest(s) for " + player.getName() + ": " + placed.size() + " placed, "
                + (stacks.size() - leftovers.size()) + " stacks stored, " + leftovers.size() + " left on the ground");
        return leftovers;
    }

    /**
     * Place one single chest, fill it, write the lock metadata, persist with update(), and verify
     * against a freshly fetched state. On any failure the chest is emptied and the original block
     * restored, so the caller can keep the batch as ground drops.
     */
    private boolean placeDeathChest(Location chestLocation, UUID owner, List<ItemStack> batch) {
        Block block = chestLocation.getBlock();
        BlockData original = block.getBlockData();
        try {
            org.bukkit.block.data.type.Chest data = (org.bukkit.block.data.type.Chest) Material.CHEST.createBlockData();
            data.setType(org.bukkit.block.data.type.Chest.Type.SINGLE);
            data.setWaterlogged(original.getMaterial() == Material.WATER
                    && original instanceof Levelled levelled && levelled.getLevel() == 0);
            block.setBlockData(data, false);

            if (!(block.getState() instanceof Chest chest)) {
                plugin.getLogger().severe("Death chest placement failed at " + chestLocation + ": no chest state");
                restore(block, original);
                return false;
            }

            Inventory snapshot = chest.getSnapshotInventory();
            snapshot.clear();
            for (int slot = 0; slot < batch.size(); slot++) {
                snapshot.setItem(slot, batch.get(slot).clone());
            }
            PersistentDataContainer pdc = chest.getPersistentDataContainer();
            pdc.set(ownerKey, PersistentDataType.STRING, owner.toString());
            pdc.set(creationTimeKey, PersistentDataType.LONG, System.currentTimeMillis());

            if (!chest.update(true, false)) {
                plugin.getLogger().severe("Death chest update() failed at " + chestLocation);
                restore(block, original);
                return false;
            }

            if (!(block.getState() instanceof Chest fresh)
                    || !owner.toString().equals(fresh.getPersistentDataContainer().get(ownerKey, PersistentDataType.STRING))
                    || !fresh.getPersistentDataContainer().has(creationTimeKey, PersistentDataType.LONG)
                    || !contentsMatch(fresh.getBlockInventory(), batch)) {
                plugin.getLogger().severe("Death chest verification failed at " + chestLocation + "; keeping items as drops");
                restore(block, original);
                return false;
            }
            return true;
        } catch (RuntimeException e) {
            plugin.getLogger().log(Level.SEVERE, "Death chest placement threw at " + chestLocation + "; keeping items as drops", e);
            try {
                restore(block, original);
            } catch (RuntimeException restoreError) {
                plugin.getLogger().log(Level.SEVERE, "Could not restore block at " + chestLocation, restoreError);
            }
            return false;
        }
    }

    private static boolean contentsMatch(Inventory inventory, List<ItemStack> batch) {
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            ItemStack actual = inventory.getItem(slot);
            if (slot < batch.size()) {
                ItemStack expected = batch.get(slot);
                if (actual == null || actual.getType() != expected.getType() || actual.getAmount() != expected.getAmount()) {
                    return false;
                }
            } else if (actual != null && !actual.getType().isAir()) {
                return false;
            }
        }
        return true;
    }

    /** Empty any chest we placed (so nothing is duplicated) and put the original block back. */
    private static void restore(Block block, BlockData original) {
        if (block.getState() instanceof Chest chest) {
            chest.getBlockInventory().clear();
        }
        block.setBlockData(original, false);
    }

    /**
     * Find up to {@code count} distinct safe locations for chests near the death location, nearest first.
     */
    private List<Location> findSafeChestLocations(Location deathLocation, int count) {
        List<Location> spots = new ArrayList<>(count);
        World world = deathLocation.getWorld();
        if (world == null || count <= 0) {
            return spots;
        }
        int x = deathLocation.getBlockX();
        int y = deathLocation.getBlockY();
        int z = deathLocation.getBlockZ();

        if (isValidChestLocation(world, x, y, z)) {
            spots.add(new Location(world, x, y, z));
        }

        for (int radius = 1; radius <= SEARCH_RADIUS && spots.size() < count; radius++) {
            for (int dx = -radius; dx <= radius && spots.size() < count; dx++) {
                for (int dz = -radius; dz <= radius && spots.size() < count; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) {
                        continue; // inner rings were already checked
                    }
                    for (int dy = -2; dy <= 2 && spots.size() < count; dy++) {
                        if (isValidChestLocation(world, x + dx, y + dy, z + dz)) {
                            spots.add(new Location(world, x + dx, y + dy, z + dz));
                        }
                    }
                }
            }
        }
        // radius 0, other heights
        for (int dy = -2; dy <= 2 && spots.size() < count; dy++) {
            if (dy != 0 && isValidChestLocation(world, x, y + dy, z)) {
                spots.add(new Location(world, x, y + dy, z));
            }
        }
        return spots;
    }

    /**
     * Check if a location is valid for placing a chest
     */
    private boolean isValidChestLocation(World world, int x, int y, int z) {
        if (y <= world.getMinHeight() || y >= world.getMaxHeight()) {
            return false;
        }

        Block block = world.getBlockAt(x, y, z);
        Block below = world.getBlockAt(x, y - 1, z);

        return isReplaceable(block.getType()) && below.getType().isSolid() && !isReplaceable(below.getType());
    }

    /**
     * Check if a material can be replaced (like air, water, tall grass, etc.)
     */
    private boolean isReplaceable(Material material) {
        return material.isAir() ||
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

    // ---------------------------------------------------------------- lock lookups

    /** Lock data read from a death chest's PDC. */
    private record Lock(Chest chest, UUID owner, long createdAt) {
        boolean locked(long now) {
            return LockPolicy.isLocked(createdAt, now);
        }

        boolean denies(UUID actor, long now) {
            return LockPolicy.deniesAccess(owner, createdAt, actor, now);
        }
    }

    private Lock lockOf(Chest chest) {
        PersistentDataContainer pdc = chest.getPersistentDataContainer();
        String ownerStr = pdc.get(ownerKey, PersistentDataType.STRING);
        if (ownerStr == null) {
            return null;
        }
        Long created = pdc.get(creationTimeKey, PersistentDataType.LONG);
        if (created == null) {
            return null;
        }
        try {
            return new Lock(chest, UUID.fromString(ownerStr), created);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** Lock of a chest block, or null. Cheap material check first; no snapshot copy. */
    private Lock lockOf(Block block) {
        if (block.getType() != Material.CHEST) {
            return null;
        }
        BlockState state = block.getState(false);
        return state instanceof Chest chest ? lockOf(chest) : null;
    }

    /**
     * Lock of an inventory holder: a single chest, or either half of a double chest (a regular
     * chest merged with a death chest must not expose the death chest's half).
     */
    private Lock lockOf(InventoryHolder holder) {
        if (holder instanceof Chest chest) {
            return lockOf(chest);
        }
        if (holder instanceof DoubleChest doubleChest) {
            Lock lock = doubleChest.getLeftSide() instanceof Chest left ? lockOf(left) : null;
            if (lock == null && doubleChest.getRightSide() instanceof Chest right) {
                lock = lockOf(right);
            }
            return lock;
        }
        return null;
    }

    private Lock lockOf(Inventory inventory) {
        if (inventory == null || inventory.getType() != InventoryType.CHEST) {
            return null;
        }
        return lockOf(inventory.getHolder(false));
    }

    private void sendLocked(Player player, Lock lock, long now) {
        player.sendMessage(Component.text("This death chest is locked for ", NamedTextColor.RED)
                .append(Component.text(LockPolicy.formatRemaining(lock.createdAt(), now), NamedTextColor.WHITE))
                .append(Component.text(" more.", NamedTextColor.RED)));
    }

    // ---------------------------------------------------------------- access control

    @EventHandler(priority = EventPriority.HIGH)
    public void onChestOpen(InventoryOpenEvent event) {
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }
        Lock lock = lockOf(event.getInventory());
        if (lock == null) {
            return;
        }

        long now = System.currentTimeMillis();
        if (lock.denies(player.getUniqueId(), now)) {
            event.setCancelled(true);
            sendLocked(player, lock, now);
            return;
        }
        if (!lock.locked(now)) {
            player.sendMessage(Component.text("This death chest has expired and is now public.", NamedTextColor.YELLOW));
        }
        if (!event.isCancelled()) {
            scheduleChestConsumptionCheck(event.getInventory(), player);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onChestBreak(BlockBreakEvent event) {
        Lock lock = lockOf(event.getBlock());
        if (lock == null) {
            return;
        }

        Player player = event.getPlayer();
        long now = System.currentTimeMillis();
        if (lock.denies(player.getUniqueId(), now)) {
            event.setCancelled(true);
            sendLocked(player, lock, now);
            return;
        }

        // Drop this chest's own contents (not the chest block itself), then remove it.
        Block block = event.getBlock();
        Inventory inventory = lock.chest().getBlockInventory();
        Location dropLocation = block.getLocation().add(0.5, 0.5, 0.5);
        for (ItemStack item : inventory.getContents()) {
            if (item != null && !item.getType().isAir()) {
                block.getWorld().dropItemNaturally(dropLocation, item);
            }
        }
        inventory.clear();
        event.setDropItems(false);
        event.setCancelled(true);
        block.setType(Material.AIR);

        player.sendMessage(Component.text("The death chest has been consumed and cannot be recovered.", NamedTextColor.YELLOW));
        plugin.debugLog("Death chest at " + block.getLocation() + " was broken and consumed by " + player.getName());
    }

    /** Hoppers and hopper minecarts must not drain (or stuff) a locked death chest. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInventoryMove(InventoryMoveItemEvent event) {
        long now = System.currentTimeMillis();
        Lock source = lockOf(event.getSource());
        if (source != null && source.locked(now)) {
            event.setCancelled(true);
            return;
        }
        Lock destination = lockOf(event.getDestination());
        if (destination != null && destination.locked(now)) {
            event.setCancelled(true);
        }
    }

    /** A chest placed next to a death chest would merge into a double chest; refuse it. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onChestPlace(BlockPlaceEvent event) {
        Block placed = event.getBlockPlaced();
        if (placed.getType() != Material.CHEST) {
            return;
        }
        for (BlockFace face : HORIZONTAL) {
            if (lockOf(placed.getRelative(face)) != null) {
                event.setCancelled(true);
                event.getPlayer().sendMessage(Component.text("You can't place a chest next to a death chest.", NamedTextColor.RED));
                return;
            }
        }
    }

    /** Explosions would destroy the chest and drop a free chest item; keep death chests intact. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        event.blockList().removeIf(block -> lockOf(block) != null);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        event.blockList().removeIf(block -> lockOf(block) != null);
    }

    /** Withers (and any other mob that changes blocks) must not remove a death chest. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityChangeBlock(EntityChangeBlockEvent event) {
        if (lockOf(event.getBlock()) != null) {
            event.setCancelled(true);
        }
    }

    // ---------------------------------------------------------------- consumption

    private void scheduleChestConsumptionCheck(Inventory inventory, Player player) {
        org.bukkit.Bukkit.getScheduler().runTask(plugin, () -> checkAndConsumeEmptyChest(inventory, player));
    }

    /**
     * Remove a single death chest once it is empty. Double chests (legacy merges) are left alone.
     */
    private void checkAndConsumeEmptyChest(Inventory inventory, Player player) {
        if (!(inventory.getHolder(false) instanceof Chest chest)) {
            return;
        }
        Lock lock = lockOf(chest);
        if (lock == null || !inventory.isEmpty()) {
            return;
        }

        Location chestLocation = chest.getLocation();
        Block chestBlock = chestLocation.getBlock();
        if (chestBlock.getType() != Material.CHEST) {
            return;
        }
        chest.getPersistentDataContainer().remove(ownerKey);
        chest.getPersistentDataContainer().remove(creationTimeKey);
        chestBlock.setType(Material.AIR);

        player.sendMessage(Component.text("The death chest has been consumed after retrieving all items.", NamedTextColor.YELLOW));
        plugin.debugLog("Death chest at " + chestLocation + " was consumed after being emptied by " + player.getName());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        Inventory inventory = event.getInventory();
        if (lockOf(inventory) == null) {
            return;
        }
        scheduleChestConsumptionCheck(inventory, player);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }
        Inventory inventory = event.getInventory();
        if (lockOf(inventory) == null) {
            return;
        }
        scheduleChestConsumptionCheck(inventory, player);
    }
}
