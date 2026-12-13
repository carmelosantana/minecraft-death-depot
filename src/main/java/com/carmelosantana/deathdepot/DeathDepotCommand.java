package com.carmelosantana.deathdepot;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.World;
import org.bukkit.inventory.ItemStack;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Handles all DeathDepot commands
 */
public class DeathDepotCommand implements CommandExecutor, TabCompleter {

    private final DeathDepotPlugin plugin;
    private final ConfigManager configManager;

    public DeathDepotCommand(DeathDepotPlugin plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("deathdepot.admin")) {
            sender.sendMessage(Component.text("You do not have permission to use this command.", NamedTextColor.RED));
            return true;
        }

        if (args.length == 0) {
            showHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "view" -> handleView(sender);
            case "set" -> handleSet(sender, args);
            case "reload" -> handleReload(sender);
            case "debug" -> handleDebug(sender, args);
            case "help" -> showHelp(sender);
            default -> {
                sender.sendMessage(Component.text("Unknown command. Use /deathdepot help for usage.", NamedTextColor.RED));
                return true;
            }
        }

        return true;
    }

    /**
     * Handle the view command
     */
    private void handleView(CommandSender sender) {
        sender.sendMessage(Component.text("=== DeathDepot Configuration ===", NamedTextColor.GOLD));

        // Show global setting
        sender.sendMessage(Component.text("Global Mode: ", NamedTextColor.AQUA)
                         .append(Component.text(configManager.getGlobalMode().getDisplayName(), NamedTextColor.WHITE)));

        // Show world settings
        Map<String, DeathMode> worldModes = configManager.getAllWorldModes();
        if (!worldModes.isEmpty()) {
            sender.sendMessage(Component.text("World Overrides:", NamedTextColor.AQUA));
            for (Map.Entry<String, DeathMode> entry : worldModes.entrySet()) {
                sender.sendMessage(Component.text("  " + entry.getKey() + ": ", NamedTextColor.GRAY)
                                 .append(Component.text(entry.getValue().getDisplayName(), NamedTextColor.WHITE)));
            }
        }

        // Show player settings (name-based)
        Map<String, Map<UUID, DeathMode>> playerModes = configManager.getAllPlayerModes();
        if (!playerModes.isEmpty()) {
            sender.sendMessage(Component.text("Player Overrides (by name):", NamedTextColor.AQUA));
            for (Map.Entry<String, Map<UUID, DeathMode>> playerEntry : playerModes.entrySet()) {
                sender.sendMessage(Component.text("  " + playerEntry.getKey() + ":", NamedTextColor.GRAY));
                for (Map.Entry<UUID, DeathMode> worldEntry : playerEntry.getValue().entrySet()) {
                    // Try to get world name from UUID
                    String worldName = getWorldNameFromUUID(worldEntry.getKey());
                    sender.sendMessage(Component.text("    " + worldName + ": ", NamedTextColor.DARK_GRAY)
                                     .append(Component.text(worldEntry.getValue().getDisplayName(), NamedTextColor.WHITE)));
                }
            }
        }

        // Show UUID-based player settings
        Map<UUID, Map<UUID, DeathMode>> playerUuidModes = configManager.getAllPlayerUuidModes();
        if (!playerUuidModes.isEmpty()) {
            sender.sendMessage(Component.text("Player Overrides (by UUID):", NamedTextColor.AQUA));
            for (Map.Entry<UUID, Map<UUID, DeathMode>> playerEntry : playerUuidModes.entrySet()) {
                sender.sendMessage(Component.text("  " + playerEntry.getKey().toString() + ":", NamedTextColor.GRAY));
                for (Map.Entry<UUID, DeathMode> worldEntry : playerEntry.getValue().entrySet()) {
                    // Try to get world name from UUID
                    String worldName = getWorldNameFromUUID(worldEntry.getKey());
                    sender.sendMessage(Component.text("    " + worldName + ": ", NamedTextColor.DARK_GRAY)
                                     .append(Component.text(worldEntry.getValue().getDisplayName(), NamedTextColor.WHITE)));
                }
            }
        }
    }

    /**
     * Handle the set command
     */
    private void handleSet(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage(Component.text("Usage: /deathdepot set <server|world|player> <args...>", NamedTextColor.RED));
            return;
        }

        String target = args[1].toLowerCase();

        switch (target) {
            case "server" -> handleSetServer(sender, args);
            case "world" -> handleSetWorld(sender, args);
            case "player" -> handleSetPlayer(sender, args);
            default -> sender.sendMessage(Component.text("Invalid target. Use: server, world, or player", NamedTextColor.RED));
        }
    }

    /**
     * Handle setting server-wide mode
     */
    private void handleSetServer(CommandSender sender, String[] args) {
        if (args.length != 3) {
            sender.sendMessage(Component.text("Usage: /deathdepot set server <default|retain_inventory|death_chest>", NamedTextColor.RED));
            return;
        }

        try {
            DeathMode mode = DeathMode.fromString(args[2]);
            configManager.setGlobalMode(mode);
            sender.sendMessage(Component.text("Server death mode set to: ", NamedTextColor.GREEN)
                             .append(Component.text(mode.getDisplayName(), NamedTextColor.WHITE)));
        } catch (IllegalArgumentException e) {
            sender.sendMessage(Component.text("Invalid mode: " + args[2], NamedTextColor.RED));
            sender.sendMessage(Component.text("Valid modes: default, retain_inventory, death_chest", NamedTextColor.GRAY));
        }
    }

    /**
     * Handle setting world-specific mode
     */
    private void handleSetWorld(CommandSender sender, String[] args) {
        if (args.length != 4) {
            sender.sendMessage(Component.text("Usage: /deathdepot set world <world> <default|retain_inventory|death_chest>", NamedTextColor.RED));
            return;
        }

        String worldName = args[2];
        World world = plugin.getServer().getWorld(worldName);
        if (world == null) {
            sender.sendMessage(Component.text("World '" + worldName + "' not found.", NamedTextColor.RED));
            return;
        }

        try {
            DeathMode mode = DeathMode.fromString(args[3]);
            configManager.setWorldMode(worldName, mode);
            sender.sendMessage(Component.text("World '" + worldName + "' death mode set to: ", NamedTextColor.GREEN)
                             .append(Component.text(mode.getDisplayName(), NamedTextColor.WHITE)));
        } catch (IllegalArgumentException e) {
            sender.sendMessage(Component.text("Invalid mode: " + args[3], NamedTextColor.RED));
            sender.sendMessage(Component.text("Valid modes: default, retain_inventory, death_chest", NamedTextColor.GRAY));
        }
    }

    /**
     * Handle setting player-specific mode
     */
    private void handleSetPlayer(CommandSender sender, String[] args) {
        if (args.length != 5) {
            sender.sendMessage(Component.text("Usage: /deathdepot set player <player|uuid> <world> <default|retain_inventory|death_chest>", NamedTextColor.RED));
            sender.sendMessage(Component.text("Note: For Bedrock players, use their name WITHOUT the '.' prefix", NamedTextColor.GRAY));
            return;
        }

        String playerIdentifier = args[2];
        String worldName = args[3];

        World world = plugin.getServer().getWorld(worldName);
        if (world == null) {
            sender.sendMessage(Component.text("World '" + worldName + "' not found.", NamedTextColor.RED));
            return;
        }

        try {
            DeathMode mode = DeathMode.fromString(args[4]);
            configManager.setPlayerMode(playerIdentifier, worldName, mode);
            sender.sendMessage(Component.text("Player '" + playerIdentifier + "' death mode in '" + worldName + "' set to: ", NamedTextColor.GREEN)
                             .append(Component.text(mode.getDisplayName(), NamedTextColor.WHITE)));
        } catch (IllegalArgumentException e) {
            sender.sendMessage(Component.text("Invalid mode: " + args[4], NamedTextColor.RED));
            sender.sendMessage(Component.text("Valid modes: default, retain_inventory, death_chest", NamedTextColor.GRAY));
        }
    }

    /**
     * Handle the reload command
     */
    private void handleReload(CommandSender sender) {
        plugin.reloadPluginConfig();
        sender.sendMessage(Component.text("DeathDepot configuration reloaded!", NamedTextColor.GREEN));
    }

    /**
     * Handle the debug command
     */
    private void handleDebug(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(Component.text("Usage:", NamedTextColor.YELLOW));
            sender.sendMessage(Component.text("  /deathdepot debug level [0-2]", NamedTextColor.GRAY)
                             .append(Component.text(" - View or set debug logging level", NamedTextColor.WHITE)));
            sender.sendMessage(Component.text("  /deathdepot debug test-chest", NamedTextColor.GRAY)
                             .append(Component.text(" - Create test death chest (players only)", NamedTextColor.WHITE)));
            return;
        }

        switch (args[1].toLowerCase()) {
            case "level" -> handleDebugLevel(sender, args);
            case "test-chest" -> handleTestChest(sender, args);
            default -> {
                sender.sendMessage(Component.text("Unknown debug command: " + args[1], NamedTextColor.RED));
                sender.sendMessage(Component.text("Use /deathdepot debug for help", NamedTextColor.GRAY));
            }
        }
    }

    /**
     * Handle debug level command
     */
    private void handleDebugLevel(CommandSender sender, String[] args) {
        if (args.length == 2) {
            // Show current debug level
            int currentLevel = configManager.getDebugLevel();
            String levelDesc = switch (currentLevel) {
                case 0 -> "No debug logging";
                case 1 -> "Basic logging (success/failure)";
                case 2 -> "Verbose logging (detailed steps)";
                default -> "Unknown";
            };

            sender.sendMessage(Component.text("Current debug level: ", NamedTextColor.YELLOW)
                             .append(Component.text(currentLevel + " - " + levelDesc, NamedTextColor.WHITE)));
        } else if (args.length == 3) {
            // Set debug level
            try {
                int newLevel = Integer.parseInt(args[2]);
                configManager.setDebugLevel(newLevel);

                String levelDesc = switch (newLevel) {
                    case 0 -> "No debug logging";
                    case 1 -> "Basic logging (success/failure)";
                    case 2 -> "Verbose logging (detailed steps)";
                    default -> "Unknown";
                };

                sender.sendMessage(Component.text("Debug level set to: ", NamedTextColor.GREEN)
                                 .append(Component.text(newLevel + " - " + levelDesc, NamedTextColor.WHITE)));
            } catch (NumberFormatException e) {
                sender.sendMessage(Component.text("Invalid debug level. Use 0, 1, or 2", NamedTextColor.RED));
            } catch (IllegalArgumentException e) {
                sender.sendMessage(Component.text(e.getMessage(), NamedTextColor.RED));
            }
        } else {
            sender.sendMessage(Component.text("Usage: /deathdepot debug level [0-2]", NamedTextColor.YELLOW));
        }
    }

    /**
     * Handle test chest command
     */
    private void handleTestChest(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(Component.text("This command can only be used by players", NamedTextColor.RED));
            return;
        }

        Player player = (Player) sender;

        // Create a test death chest with player's current inventory
        List<ItemStack> items = new ArrayList<>();
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() != org.bukkit.Material.AIR) {
                items.add(item.clone());
            }
        }

        if (items.isEmpty()) {
            sender.sendMessage(Component.text("You have no items to test with!", NamedTextColor.RED));
            return;
        }

        sender.sendMessage(Component.text("Creating test death chest with " + items.size() + " items...", NamedTextColor.YELLOW));
        List<ItemStack> leftovers = plugin.getChestManager().storeInDeathChests(player, player.getLocation(), items);
        if (leftovers.size() < items.size()) {
            sender.sendMessage(Component.text("Test death chest created successfully!", NamedTextColor.GREEN));
        } else {
            sender.sendMessage(Component.text("Failed to create test death chest", NamedTextColor.RED));
        }
    }

    /**
     * Show help information
     */
    private void showHelp(CommandSender sender) {
        sender.sendMessage(Component.text("=== DeathDepot Commands ===", NamedTextColor.GOLD));
        sender.sendMessage(Component.text("/deathdepot view", NamedTextColor.YELLOW)
                         .append(Component.text(" - View current configuration", NamedTextColor.GRAY)));
        sender.sendMessage(Component.text("/deathdepot set server <mode>", NamedTextColor.YELLOW)
                         .append(Component.text(" - Set global death mode", NamedTextColor.GRAY)));
        sender.sendMessage(Component.text("/deathdepot set world <world> <mode>", NamedTextColor.YELLOW)
                         .append(Component.text(" - Set death mode for a world", NamedTextColor.GRAY)));
        sender.sendMessage(Component.text("/deathdepot set player <player|uuid> <world> <mode>", NamedTextColor.YELLOW)
                         .append(Component.text(" - Set player-specific mode", NamedTextColor.GRAY)));
        sender.sendMessage(Component.text("  Note: For Bedrock players, use name without '.' prefix", NamedTextColor.GRAY));
        sender.sendMessage(Component.text("/deathdepot debug level [0-2]", NamedTextColor.YELLOW)
                         .append(Component.text(" - View/set debug logging level", NamedTextColor.GRAY)));
        sender.sendMessage(Component.text("/deathdepot debug test-chest", NamedTextColor.YELLOW)
                         .append(Component.text(" - Create test death chest with your inventory", NamedTextColor.GRAY)));
        sender.sendMessage(Component.text("/deathdepot reload", NamedTextColor.YELLOW)
                         .append(Component.text(" - Reload configuration", NamedTextColor.GRAY)));
        sender.sendMessage(Component.text("Available modes: ", NamedTextColor.AQUA)
                         .append(Component.text("default, retain_inventory, death_chest", NamedTextColor.WHITE)));
        sender.sendMessage(Component.text("Debug levels: ", NamedTextColor.AQUA)
                         .append(Component.text("0=None, 1=Basic (default), 2=Verbose", NamedTextColor.WHITE)));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("deathdepot.admin")) {
            return new ArrayList<>();
        }

        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.addAll(Arrays.asList("view", "set", "reload", "debug", "help"));
        } else if (args.length == 2 && "debug".equals(args[0].toLowerCase())) {
            completions.addAll(Arrays.asList("level", "test-chest"));
        } else if (args.length == 3 && "debug".equals(args[0].toLowerCase()) && "level".equals(args[1].toLowerCase())) {
            completions.addAll(Arrays.asList("0", "1", "2"));
        } else if (args.length == 2 && "set".equals(args[0].toLowerCase())) {
            completions.addAll(Arrays.asList("server", "world", "player"));
        } else if (args.length == 3 && "set".equals(args[0].toLowerCase())) {
            if ("world".equals(args[1].toLowerCase()) || "player".equals(args[1].toLowerCase())) {
                // Add world names
                for (World world : plugin.getServer().getWorlds()) {
                    completions.add(world.getName());
                }
            } else if ("server".equals(args[1].toLowerCase())) {
                // Add mode names
                completions.addAll(Arrays.asList("default", "retain_inventory", "death_chest"));
            }
        } else if (args.length == 4 && "set".equals(args[0].toLowerCase()) && "player".equals(args[1].toLowerCase())) {
            // Add world names for player command
            for (World world : plugin.getServer().getWorlds()) {
                completions.add(world.getName());
            }
        } else if (args.length >= 4 && "set".equals(args[0].toLowerCase())) {
            // Add mode names
            completions.addAll(Arrays.asList("default", "retain_inventory", "death_chest"));
        }

        // Filter completions based on what the user has typed
        String input = args.length > 0 ? args[args.length - 1].toLowerCase() : "";
        return completions.stream()
                .filter(completion -> completion.toLowerCase().startsWith(input))
                .toList();
    }

    /**
     * Helper method to get world name from UUID
     */
    private String getWorldNameFromUUID(UUID worldUuid) {
        for (World world : plugin.getServer().getWorlds()) {
            if (world.getUID().equals(worldUuid)) {
                return world.getName();
            }
        }
        return worldUuid.toString();
    }
}
