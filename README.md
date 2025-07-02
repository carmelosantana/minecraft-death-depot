# 💀 DeathDepot

**DeathDepot** gives server admins powerful control over what happens to a player's inventory upon death. Choose between **vanilla drops**, **inventory retention**, or a secure **death chest**. Configure rules globally, per world, or even per player per world to prevent griefing, exploitation, and accidental item loss.

## 🔧 Features

* ✨ Support for three death modes:
  * `DEFAULT`: Vanilla item drop behavior
  * `RETAIN_INVENTORY`: Player keeps all items on death
  * `DEATH_CHEST`: Items are placed in a secure chest at the death location

* 🌐 Configurable on three levels:
  * **Global** (entire server)
  * **Per World**
  * **Per Player per World**

* 🔒 Death Chest Details:
  * Items placed in a chest at the player's death location
  * Chest is locked to the player for 24 hours
  * Chest bypasses item despawn rules
  * After 24 hours, chest becomes public or breaks (configurable)

* 🧾 Lightweight YAML config file (no database required)
* ↻ Precedence hierarchy: `Player > World > Global > DEFAULT`

## 🚀 Quick Start

### Building the Plugin

```bash
# Clone and build
git clone <repository>
cd minecraft-death-depot

# Build the plugin
make build

# Set up development server
make setup

# Install and start server
make dev
```

### Basic Usage

```bash
# View current configuration
/deathdepot view

# Set global mode
/deathdepot set server death_chest

# Set world-specific mode
/deathdepot set world world_nether retain_inventory

# Set player-specific mode
/deathdepot set player aacarm world retain_inventory
```

## 🧰 Configuration

Configuration file: `plugins/DeathDepot/config.yml`

```yaml
# Global death mode for all players in all worlds
global:
  mode: DEFAULT

# World-specific overrides
worlds:
  world: DEATH_CHEST
  world_nether: DEFAULT
  world_the_end: RETAIN_INVENTORY

# Player-specific overrides per world
players:
  aacarm:
    world: RETAIN_INVENTORY
    world_nether: DEATH_CHEST
```

**Available Modes**:
* `DEFAULT` - Vanilla behavior (items drop on death)
* `RETAIN_INVENTORY` - Player keeps items in inventory
* `DEATH_CHEST` - Items stored in secure chest at death location

## 💬 Commands

### Admin Commands (Permission: `deathdepot.admin`)

```bash
/deathdepot view
# View the current configuration (global, world, player overrides)

/deathdepot set server <default|retain_inventory|death_chest>
# Set the global death mode

/deathdepot set world <world> <default|retain_inventory|death_chest>
# Set the death mode for a specific world

/deathdepot set player <player> <world> <default|retain_inventory|death_chest>
# Set the death mode for a specific player in a world

/deathdepot reload
# Reload the configuration from file
```

### Command Aliases
* `/dd` - Short alias for `/deathdepot`

## 🔑 Permissions

| Permission | Description | Default |
|------------|-------------|---------|
| `deathdepot.admin` | Access to all DeathDepot commands | op |

## 📆 Compatibility

* ✅ Minecraft Java 1.21+
* ✅ Paper 1.21.6+ (recommended)
* ✅ Spigot 1.21+
* ✅ Bukkit 1.21+
* ✅ Supports Geyser and Floodgate
* 🚫 No database required

## 🛠️ Development

### Prerequisites

* Java 21+
* Maven 3.6+
* Docker (for testing)

### Development Commands

```bash
# Show all available commands
make help

# Set up development environment
make setup

# Build plugin
make build

# Start development server
make start

# Install plugin and restart server
make dev

# Run tests
make test

# View server logs
make logs

# Debug plugin interactively
make debug

# Test in Docker container
make docker-test
```

### Project Structure

```
minecraft-death-depot/
├── src/main/java/com/herobrinesystems/deathdepot/
│   ├── DeathDepotPlugin.java      # Main plugin class
│   ├── DeathMode.java             # Death mode enum
│   ├── ConfigManager.java         # Configuration management
│   ├── DeathHandler.java          # Death event handler
│   ├── ChestManager.java          # Death chest management
│   └── DeathDepotCommand.java     # Command handler
├── src/main/resources/
│   ├── plugin.yml                 # Plugin metadata
│   └── config.yml                 # Default configuration
├── server/                        # Development server files
├── Makefile                       # Development commands
├── server-manager.sh              # Server management script
├── docker-compose.yml             # Docker configuration
└── README.md                      # This file
```

## 🧚 Testing

### Manual Testing Scenarios

| Mode | Expected Behavior |
|------|------------------|
| `DEFAULT` | Vanilla item drop behavior |
| `RETAIN_INVENTORY` | No item drops, player keeps inventory |
| `DEATH_CHEST` | Chest placed at death location, locked to player 24h |

### Automated Testing

```bash
# Run unit tests
make test

# Test in Docker environment
make docker-test

# Interactive testing with debug script
make debug
```

### Testing with Admin User

The development server includes a pre-configured admin user:
* **Username**: `aacarm`
* **UUID**: `d3913990-c626-43d2-ad0f-80b688e81322`
* **Permissions**: Full OP access

## 🐛 Troubleshooting

### Common Issues

**Plugin not loading**
```bash
# Check Java version (requires 21+)
java -version

# Check server logs
make logs

# Verify plugin file exists
ls -la server/plugins/
```

**Commands not working**
```bash
# Check permissions
/deathdepot view

# Reload configuration
/deathdepot reload

# Check for errors in logs
make logs
```

**Death chests not working**
```bash
# Verify mode is set correctly
/deathdepot view

# Check for placement conflicts
# Death chests need solid ground and air space
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Follow the coding guidelines in `CONTRIBUTE-plugin-dev.md`
4. Test your changes with `make test`
5. Submit a pull request

### Code Style

* Use `Component.text()` with `NamedTextColor` for console messages
* Follow the color scheme: Gold for titles, Yellow for commands, Gray for descriptions
* Include comprehensive error handling
* Write unit tests for new features

## 📜 License

Creative Commons Attribution-NonCommercial 4.0 International (CC BY-NC 4.0)

## 👤 Author

**Carmelo Santana**
* GitHub: [@carmelosantana](https://github.com/carmelosantana)
* Server: `play.hv2.world`
* Website: [hv2.world](https://hv2.world)

## 🙏 Acknowledgments

* Paper team for the excellent server software
* Bukkit/Spigot community for the plugin API
* Contributors and testers

---

*Built with ❤️ for the Minecraft community*
