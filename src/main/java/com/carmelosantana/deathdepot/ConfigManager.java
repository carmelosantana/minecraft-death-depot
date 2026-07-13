package com.carmelosantana.deathdepot;

import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.ConfigurationSection;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Manages configuration loading and death mode resolution
 */
public class ConfigManager {

    private final DeathDepotPlugin plugin;
    private DeathMode globalMode;
    private final Map<String, DeathMode> worldModes;
    private final Map<String, Map<UUID, DeathMode>> playerModes; // By player name/identifier
    private final Map<UUID, Map<UUID, DeathMode>> playerUuidModes; // By player UUID
    private int debugLevel;

    public ConfigManager(DeathDepotPlugin plugin) {
        this.plugin = plugin;
        this.worldModes = new HashMap<>();
        this.playerModes = new HashMap<>();
        this.playerUuidModes = new HashMap<>();
    }

    /**
     * Load configuration from config.yml
     */
    public void loadConfig() {
        FileConfiguration config = plugin.getConfig();

        // Load global mode
        String globalModeStr = config.getString("global.mode", "DEFAULT");
        try {
            globalMode = DeathMode.fromString(globalModeStr);
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Invalid global mode '" + globalModeStr + "', using DEFAULT");
            globalMode = DeathMode.DEFAULT;
        }

        // Load debug level
        debugLevel = config.getInt("debug.level", 1);
        if (debugLevel < 0 || debugLevel > 2) {
            plugin.getLogger().warning("Invalid debug level '" + debugLevel + "', using 1");
            debugLevel = 1;
        }

        // Load world modes
        worldModes.clear();
        ConfigurationSection worldsSection = config.getConfigurationSection("worlds");
        if (worldsSection != null) {
            for (String worldName : worldsSection.getKeys(false)) {
                String modeStr = worldsSection.getString(worldName);
                try {
                    DeathMode mode = DeathMode.fromString(modeStr);
                    worldModes.put(worldName, mode);
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("Invalid mode '" + modeStr + "' for world '" + worldName + "', ignoring");
                }
            }
        }

        // Load player modes
        playerModes.clear();
        playerUuidModes.clear();
        ConfigurationSection playersSection = config.getConfigurationSection("players");
        if (playersSection != null) {
            for (String playerIdentifier : playersSection.getKeys(false)) {
                ConfigurationSection playerSection = playersSection.getConfigurationSection(playerIdentifier);
                if (playerSection != null) {
                    Map<UUID, DeathMode> playerWorldModes = new HashMap<>();

                    for (String worldName : playerSection.getKeys(false)) {
                        String modeStr = playerSection.getString(worldName);
                        try {
                            DeathMode mode = DeathMode.fromString(modeStr);
                            playerWorldModes.put(getWorldUUID(worldName), mode);
                        } catch (IllegalArgumentException e) {
                            plugin.getLogger().warning("Invalid mode '" + modeStr + "' for player '" + playerIdentifier + "' in world '" + worldName + "', ignoring");
                        }
                    }

                    if (!playerWorldModes.isEmpty()) {
                        // Check if playerIdentifier is a UUID or a player name
                        if (isValidUUID(playerIdentifier)) {
                            // Store by UUID
                            UUID playerUuid = UUID.fromString(playerIdentifier);
                            playerUuidModes.put(playerUuid, playerWorldModes);
                        } else {
                            // Store by player name (normalized to lowercase)
                            playerModes.put(playerIdentifier.toLowerCase(), playerWorldModes);
                        }
                    }
                }
            }
        }

        plugin.getLogger().info("Configuration loaded: Global=" + globalMode.getDisplayName() +
                               ", Worlds=" + worldModes.size() +
                               ", Players (by name)=" + playerModes.size() +
                               ", Players (by UUID)=" + playerUuidModes.size() +
                               ", Debug Level=" + debugLevel);
    }

    /**
     * Get the death mode for a specific player in a world
     * Follows precedence: Player UUID > Player Name (with Bedrock compatibility) > World > Global > DEFAULT
     * @param player The player
     * @param world The world
     * @return The death mode to use
     */
    public DeathMode getDeathMode(Player player, World world) {
        UUID playerUuid = player.getUniqueId();
        String playerName = player.getName();
        UUID worldUuid = world.getUID();

        // 1. Check UUID-based configuration first (highest priority)
        Map<UUID, DeathMode> uuidWorldModes = playerUuidModes.get(playerUuid);
        if (uuidWorldModes != null) {
            DeathMode uuidMode = uuidWorldModes.get(worldUuid);
            if (uuidMode != null) {
                return uuidMode;
            }
        }

        // 2. Check player name-based configuration (with Bedrock compatibility)
        String normalizedName = normalizePlayerName(playerName);
        Map<UUID, DeathMode> nameWorldModes = playerModes.get(normalizedName);
        if (nameWorldModes != null) {
            DeathMode nameMode = nameWorldModes.get(worldUuid);
            if (nameMode != null) {
                return nameMode;
            }
        }

        // 3. Check world-specific mode
        DeathMode worldMode = worldModes.get(world.getName());
        if (worldMode != null) {
            return worldMode;
        }

        // 4. Return global mode (never null)
        return globalMode;
    }

    /**
     * Set the global death mode
     * @param mode The death mode to set
     */
    public void setGlobalMode(DeathMode mode) {
        this.globalMode = mode;
        plugin.getConfig().set("global.mode", mode.getCommandName().toUpperCase());
        plugin.saveConfig();
    }

    /**
     * Set the death mode for a specific world
     * @param worldName The world name
     * @param mode The death mode to set
     */
    public void setWorldMode(String worldName, DeathMode mode) {
        worldModes.put(worldName, mode);
        plugin.getConfig().set("worlds." + worldName, mode.getCommandName().toUpperCase());
        plugin.saveConfig();
    }

    /**
     * Set the death mode for a specific player in a world
     * @param playerIdentifier The player name or UUID
     * @param worldName The world name
     * @param mode The death mode to set
     */
    public void setPlayerMode(String playerIdentifier, String worldName, DeathMode mode) {
        UUID worldUuid = getWorldUUID(worldName);

        if (isValidUUID(playerIdentifier)) {
            // Handle UUID-based configuration
            UUID playerUuid = UUID.fromString(playerIdentifier);
            Map<UUID, DeathMode> playerWorldModes = playerUuidModes.computeIfAbsent(playerUuid, k -> new HashMap<>());
            playerWorldModes.put(worldUuid, mode);
        } else {
            // Handle name-based configuration
            String normalizedName = normalizePlayerName(playerIdentifier);
            Map<UUID, DeathMode> playerWorldModes = playerModes.computeIfAbsent(normalizedName, k -> new HashMap<>());
            playerWorldModes.put(worldUuid, mode);
        }

        plugin.getConfig().set("players." + playerIdentifier + "." + worldName, mode.getCommandName().toUpperCase());
        plugin.saveConfig();
    }

    /**
     * Get the current debug level
     * @return The debug level (0-2)
     */
    public int getDebugLevel() {
        return debugLevel;
    }

    /**
     * Set the debug level
     * @param level The debug level (0-2)
     */
    public void setDebugLevel(int level) {
        if (level < 0 || level > 2) {
            throw new IllegalArgumentException("Debug level must be 0, 1, or 2");
        }
        this.debugLevel = level;
        plugin.getConfig().set("debug.level", level);
        plugin.saveConfig();
    }

    /**
     * Get all player configurations (name-based)
     * @return Map of player names to their world-specific modes
     */
    public Map<String, Map<UUID, DeathMode>> getAllPlayerModes() {
        return new HashMap<>(playerModes);
    }

    /**
     * Get all UUID-based player configurations
     * @return Map of player UUIDs to their world-specific modes
     */
    public Map<UUID, Map<UUID, DeathMode>> getAllPlayerUuidModes() {
        return new HashMap<>(playerUuidModes);
    }

    /**
     * Get all world configurations
     * @return Map of world names to their modes
     */
    public Map<String, DeathMode> getAllWorldModes() {
        return new HashMap<>(worldModes);
    }

    /**
     * Get the global mode
     * @return The global death mode
     */
    public DeathMode getGlobalMode() {
        return globalMode;
    }

    /**
     * Helper method to get world UUID from name
     * @param worldName The world name
     * @return The world UUID, or a generated UUID if world not found
     */
    private UUID getWorldUUID(String worldName) {
        World world = plugin.getServer().getWorld(worldName);
        return world != null ? world.getUID() : UUID.nameUUIDFromBytes(worldName.getBytes());
    }

    /**
     * Check if a string is a valid UUID
     * @param uuidString The string to check
     * @return true if valid UUID, false otherwise
     */
    private boolean isValidUUID(String uuidString) {
        try {
            UUID.fromString(uuidString);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Normalize player name for Bedrock compatibility
     * Removes the '.' prefix that Geyser adds to Bedrock player names
     * @param playerName The original player name
     * @return The normalized player name (lowercase)
     */
    private String normalizePlayerName(String playerName) {
        String normalized = playerName;

        // Handle Bedrock players - Geyser adds a '.' prefix
        if (normalized.startsWith(".") && normalized.length() > 1) {
            normalized = normalized.substring(1);
        }

        return normalized.toLowerCase();
    }

    /**
     * Public method to test player name normalization (for debugging/testing)
     * @param playerName The original player name
     * @return The normalized player name
     */
    public String debugNormalizePlayerName(String playerName) {
        return normalizePlayerName(playerName);
    }
}
