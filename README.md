# 💀 Death Depot

**Death Depot** gives server admins powerful control over what happens to a player's inventory upon death. Choose between **vanilla drops**, **inventory retention**, or a secure **death chest**. Configure rules globally, per world, or even per player per world to prevent griefing, exploitation, and accidental item loss.

- [Features](#features)
- [Quick Start](#quick-start)
  - [Building the Plugin](#building-the-plugin)
  - [Basic Usage](#basic-usage)
- [Configuration](#configuration)
- [Commands](#commands)
  - [Admin Commands (Permission: `deathdepot.admin`)](#admin-commands-permission-deathdepotadmin)
  - [Command Aliases](#command-aliases)
- [Permissions](#permissions)
- [Development](#development)
  - [Prerequisites](#prerequisites)
  - [Development Commands](#development-commands)
- [Testing](#testing)
  - [Manual Testing Scenarios](#manual-testing-scenarios)
  - [Automated Testing](#automated-testing)
- [Troubleshooting](#troubleshooting)
  - [Common Issues](#common-issues)
- [Contributing](#contributing)
  - [Guidelines](#guidelines)
  - [Prerequisites](#prerequisites-1)
- [Learn AI Powered Plugin Development](#learn-ai-powered-plugin-development)
  - [What You'll Learn](#what-youll-learn)
  - [Course Topics](#course-topics)
  - [Booking Information](#booking-information)
    - [1-on-1 Coaching Sessions Available](#1-on-1-coaching-sessions-available)
    - [What's Included](#whats-included)
  - [Get Started](#get-started)
- [License](#license)

## Features

- ✨ Support for three death modes:
  - `DEFAULT`: Vanilla item drop behavior
  - `RETAIN_INVENTORY`: Player keeps all items on death
  - `DEATH_CHEST`: Items are placed in a secure chest at the death location
- 🌐 Configurable on three levels:
  - **Global** (entire server)
  - **Per World**
  - **Per Player per World**
- 🔒 Death Chest Details:
  - Items placed in a chest at the player's death location
  - Chest is locked to the player for 24 hours
  - Chest bypasses item despawn rules
  - After 24 hours, chest becomes public or breaks (configurable)

- 🧾 Lightweight YAML config file (no database required)
- ↻ Precedence hierarchy: `Player > World > Global > DEFAULT`

## Quick Start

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

## Configuration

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

- `DEFAULT` - Vanilla behavior (items drop on death)
- `RETAIN_INVENTORY` - Player keeps items in inventory
- `DEATH_CHEST` - Items stored in secure chest at death location

## Commands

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

- `/dd` - Short alias for `/deathdepot`

## Permissions

| Permission | Description | Default |
|------------|-------------|---------|
| `deathdepot.admin` | Access to all DeathDepot commands | op |

## Development

### Prerequisites

- Java 21+
- Maven 3.6+
- Docker (for testing)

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

## Testing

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

## Troubleshooting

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

## Contributing

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/new-feature`
3. Make your changes and test thoroughly
4. Run tests: `make test`
5. Test in Docker: `make docker-test`
6. Submit a pull request

### Guidelines

- Follow existing code style
- Add tests for new features
- Update documentation as needed
- Test on both local server and Docker
- Ensure compatibility with Paper 1.21.6+

### Prerequisites

- **Server**: Paper 1.21.6+
- **Java**: 21 or higher

## Learn AI Powered Plugin Development

**Want to build your own Minecraft plugins?** I built our plugin collection using generative AI, and I can teach you how to do the same!

### What You'll Learn

- **AI Assisted Coding**: How to effectively use AI tools like GitHub Copilot, ChatGPT, and Claude for plugin development
- **Plugin Architecture**: Best practices for structuring robust, maintainable Minecraft plugins
- **Modern Development**: Paper API, Maven build systems, Docker testing, and CI/CD workflows
- **Problem Solving**: How to break down complex features into manageable tasks
- **Code Quality**: Testing, debugging, and optimizing AI generated code

### Course Topics

- **Getting Started**: Setting up your AI development environment
- **Plugin Fundamentals**: Events, commands, configuration, and permissions
- **Advanced Features**: Custom items, recipes, data persistence, and performance optimization
- **Testing & Deployment**: Docker containers, server management, and release workflows
- **Real Projects**: Build actual plugins from concept to completion

### Booking Information

#### 1-on-1 Coaching Sessions Available

- **Duration**: 1-2 hour sessions
- **Format**: Screen share coding sessions via video call
- **Family Friendly**: Parents are welcome and encouraged to join sessions, especially for younger students and curious parents wanting to learn alongside their children.

#### What's Included

- ✅ Live coding demonstration
- ✅ AI prompt engineering techniques
- ✅ Complete project setup and tooling
- ✅ Plugin publishing and distribution
- ✅ Follow up support and code review

### Get Started

Ready to accelerate your development with AI?

- **[Schedule your call](https://cal.com/carmelosantana/learn-minecraft-with-ai)** - Book a session today!
- **[Discord](https://discord.gg/udbJu8Sbyj)** - Ask questions, see examples.
- **Public SMP Server** - Join us at `play.xp.farm` and test our plugins live!

*Turn your plugin ideas into reality in hours, not weeks!*

## License

This project is licensed under the [Creative Commons Attribution-NonCommercial 4.0 International License](https://creativecommons.org/licenses/by-nc/4.0/).
