package com.herobrinesystems.deathdepot;

import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.World;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.logging.Logger;

/**
 * DeathDepot Plugin Main Class
 * Controls what happens to player inventory upon death
 */
public class DeathDepotPlugin extends JavaPlugin {
    
    private static DeathDepotPlugin instance;
    private ConfigManager configManager;
    private DeathHandler deathHandler;
    private ChestManager chestManager;
    private Logger logger;
    
    @Override
    public void onEnable() {
        instance = this;
        logger = getLogger();
        
        // Initialize managers
        configManager = new ConfigManager(this);
        chestManager = new ChestManager(this);
        deathHandler = new DeathHandler(this, configManager, chestManager);
        
        // Load configuration
        saveDefaultConfig();
        configManager.loadConfig();
        
        // Register event listeners
        getServer().getPluginManager().registerEvents(deathHandler, this);
        getServer().getPluginManager().registerEvents(chestManager, this);
        
        // Register commands
        getCommand("deathdepot").setExecutor(new DeathDepotCommand(this, configManager));
        
        logger.info("DeathDepot v" + getDescription().getVersion() + " enabled!");
    }
    
    @Override
    public void onDisable() {
        if (chestManager != null) {
            chestManager.saveAllChests();
        }
        logger.info("DeathDepot disabled!");
    }
    
    /**
     * Get the plugin instance
     * @return The plugin instance
     */
    public static DeathDepotPlugin getInstance() {
        return instance;
    }
    
    /**
     * Get the config manager
     * @return The config manager
     */
    public ConfigManager getConfigManager() {
        return configManager;
    }
    
    /**
     * Get the chest manager
     * @return The chest manager
     */
    public ChestManager getChestManager() {
        return chestManager;
    }
    
    /**
     * Get the death mode for a specific player in a world
     * @param player The player
     * @param world The world
     * @return The death mode to use
     */
    public DeathMode getDeathMode(Player player, World world) {
        return configManager.getDeathMode(player, world);
    }
    
    /**
     * Reload the plugin configuration
     */
    public void reloadPluginConfig() {
        reloadConfig();
        configManager.loadConfig();
        logger.info("Configuration reloaded!");
    }
    
    /**
     * Log a debug message if debug level is 1 or higher (basic logging)
     * @param message The message to log
     */
    public void debugLog(String message) {
        if (configManager != null && configManager.getDebugLevel() >= 1) {
            logger.info("[DEBUG] " + message);
        }
    }
    
    /**
     * Log a verbose debug message if debug level is 2 (verbose logging)
     * @param message The message to log
     */
    public void verboseLog(String message) {
        if (configManager != null && configManager.getDebugLevel() >= 2) {
            logger.info("[VERBOSE] " + message);
        }
    }
    
    /**
     * Get the current debug level
     * @return The debug level (0-2)
     */
    public int getDebugLevel() {
        return configManager != null ? configManager.getDebugLevel() : 1;
    }
}
