package com.herobrinesystems.deathdepot;

/**
 * Represents the different modes for handling player death
 */
public enum DeathMode {
    /**
     * Default vanilla behavior - items drop on death
     */
    DEFAULT,
    
    /**
     * Player retains all items in inventory upon death
     */
    RETAIN_INVENTORY,
    
    /**
     * Items are placed in a secure chest at death location
     */
    DEATH_CHEST;
    
    /**
     * Parse a string to a DeathMode, case-insensitive
     * @param mode The string to parse
     * @return The corresponding DeathMode
     * @throws IllegalArgumentException if mode is invalid
     */
    public static DeathMode fromString(String mode) {
        if (mode == null) {
            throw new IllegalArgumentException("Mode cannot be null");
        }
        
        return switch (mode.toUpperCase()) {
            case "DEFAULT" -> DEFAULT;
            case "RETAIN_INVENTORY", "RETAIN" -> RETAIN_INVENTORY;
            case "DEATH_CHEST", "CHEST" -> DEATH_CHEST;
            default -> throw new IllegalArgumentException("Invalid death mode: " + mode);
        };
    }
    
    /**
     * Get the display name for this mode
     * @return User-friendly display name
     */
    public String getDisplayName() {
        return switch (this) {
            case DEFAULT -> "Default";
            case RETAIN_INVENTORY -> "Retain Inventory";
            case DEATH_CHEST -> "Death Chest";
        };
    }
    
    /**
     * Get the command-friendly name for this mode
     * @return Command-friendly name (lowercase with underscores)
     */
    public String getCommandName() {
        return this.name().toLowerCase();
    }
}
