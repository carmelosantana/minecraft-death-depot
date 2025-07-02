package com.herobrinesystems.deathdepot;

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
    private final Map<String, Map<UUID, DeathMode>> playerModes;
    private int debugLevel;
    
    public ConfigManager(DeathDepotPlugin plugin) {
        this.plugin = plugin;
        this.worldModes = new HashMap<>();
        this.playerModes = new HashMap<>();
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
        ConfigurationSection playersSection = config.getConfigurationSection("players");
        if (playersSection != null) {
            for (String playerName : playersSection.getKeys(false)) {
                ConfigurationSection playerSection = playersSection.getConfigurationSection(playerName);
                if (playerSection != null) {
                    Map<UUID, DeathMode> playerWorldModes = new HashMap<>();
                    
                    for (String worldName : playerSection.getKeys(false)) {
                        String modeStr = playerSection.getString(worldName);
                        try {
                            DeathMode mode = DeathMode.fromString(modeStr);
                            // We store by world name for now, will convert to UUID when needed
                            playerWorldModes.put(getWorldUUID(worldName), mode);
                        } catch (IllegalArgumentException e) {
                            plugin.getLogger().warning("Invalid mode '" + modeStr + "' for player '" + playerName + "' in world '" + worldName + "', ignoring");
                        }
                    }
                    
                    if (!playerWorldModes.isEmpty()) {
                        playerModes.put(playerName.toLowerCase(), playerWorldModes);
                    }
                }
            }
        }
        
        plugin.getLogger().info("Configuration loaded: Global=" + globalMode.getDisplayName() + 
                               ", Worlds=" + worldModes.size() + 
                               ", Players=" + playerModes.size() +
                               ", Debug Level=" + debugLevel);
    }
    
    /**
     * Get the death mode for a specific player in a world
     * Follows precedence: Player > World > Global > DEFAULT
     * @param player The player
     * @param world The world
     * @return The death mode to use
     */
    public DeathMode getDeathMode(Player player, World world) {
        // Check player-specific mode for this world
        Map<UUID, DeathMode> playerWorldModes = playerModes.get(player.getName().toLowerCase());
        if (playerWorldModes != null) {
            DeathMode playerMode = playerWorldModes.get(world.getUID());
            if (playerMode != null) {
                return playerMode;
            }
        }
        
        // Check world-specific mode
        DeathMode worldMode = worldModes.get(world.getName());
        if (worldMode != null) {
            return worldMode;
        }
        
        // Return global mode (never null)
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
     * @param playerName The player name
     * @param worldName The world name
     * @param mode The death mode to set
     */
    public void setPlayerMode(String playerName, String worldName, DeathMode mode) {
        String playerKey = playerName.toLowerCase();
        Map<UUID, DeathMode> playerWorldModes = playerModes.computeIfAbsent(playerKey, k -> new HashMap<>());
        playerWorldModes.put(getWorldUUID(worldName), mode);
        
        plugin.getConfig().set("players." + playerName + "." + worldName, mode.getCommandName().toUpperCase());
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
     * Get all player configurations
     * @return Map of player names to their world-specific modes
     */
    public Map<String, Map<UUID, DeathMode>> getAllPlayerModes() {
        return new HashMap<>(playerModes);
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
}
