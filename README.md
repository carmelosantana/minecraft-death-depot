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
- [Contributing](#contributing)
  - [Developer Quick Start](#developer-quick-start)
- [Learn AI Powered Plugin Development](#learn-ai-powered-plugin-development)
  - [What You're Gonna Learn (If You Pay Attention)](#what-youre-gonna-learn-if-you-pay-attention)
  - [What We're Gonna Cover](#what-were-gonna-cover)
  - [How to Book a Session (Business Details)](#how-to-book-a-session-business-details)
    - [Private Consultation Available](#private-consultation-available)
    - [What You Get for Your Money](#what-you-get-for-your-money)
  - [Ready to Get Started?](#ready-to-get-started)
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
  - Items placed in a chest at the player's death location (a second chest nearby when
    more than 27 stacks drop, e.g. full inventory plus armour and offhand)
  - Chests are created and verified during the death event; anything that cannot be stored
    safely stays on the ground as normal drops, never deleted
  - Chest is locked to the player for 24 hours: other players can't open or break it, hoppers
    and hopper minecarts can't move items in or out, and a chest can't be placed next to it to
    merge it into a double chest
  - Death chests survive explosions and withers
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

## Contributing

Please review [Contributing Guidelines](./CONTRIBUTING.md) for developer documentation. Including;

- Development environment setup
- Code standards and testing procedures
- Pull request process
- Server management and Docker support
- Troubleshooting

### Developer Quick Start

```bash
# Set up development environment
make setup

# Quick development cycle
make dev

# Run tests
make test

# Test in Docker
make docker-test
```

## Learn AI Powered Plugin Development

**Listen here, you wannabe developers...** You want to build your own Minecraft plugins? Fuhgeddaboutit - I already did the heavy lifting with this whole AI thing, and now I'm gonna teach you mooks how to do it right!

### What You're Gonna Learn (If You Pay Attention)

- **AI Assisted Coding**: How to make these computer programs work for you instead of against you - GitHub Copilot, ChatGPT, Claude - they're like having your own crew of code writers
- **Plugin Architecture**: The proper way to structure these things so they don't fall apart like a house of cards, capisce?
- **Modern Development**: Paper API, Maven builds, Docker testing - all the technical stuff that separates the pros from the gavones
- **Problem Solving**: How to break down big problems into little problems, just like running a business - you handle one thing at a time
- **Code Quality**: Making sure your code doesn't embarrass the family - testing, debugging, the whole nine yards

### What We're Gonna Cover

- **Getting Started**: Setting up your operation so you don't look like some jamook who doesn't know what he's doing
- **Plugin Fundamentals**: Events, commands, configurations - the basics that every self-respecting developer needs to know
- **Advanced Features**: Custom items, recipes, data persistence - the high-end stuff that separates you from the competition
- **Testing & Deployment**: Docker containers, server management - making sure everything runs smooth as a good marinara sauce
- **Real Projects**: We're gonna build actual plugins from start to finish - none of this theoretical nonsense

### How to Book a Session (Business Details)

#### Private Consultation Available

- **Duration**: 1-2 hour sessions (depending on how quick you pick things up)
- **Format**: Screen sharing over video call - like a sit-down, but for coding
- **Family Operation**: Parents can join - this is family business, and kids should learn with their parents watching. That's how you build respect.

#### What You Get for Your Money

- ✅ Live demonstration - I show you exactly how it's done
- ✅ AI techniques that actually work - not some amateur hour stuff
- ✅ Complete setup from soup to nuts
- ✅ How to publish and distribute your work like a professional
- ✅ Follow-up support because I take care of my people

### Ready to Get Started?

You think you got what it takes to work with AI?

- **[Schedule your appointment](https://cal.com/carmelosantana/learn-minecraft-with-ai)** - Book it today, don't waste my time!
- **[Discord](https://discord.gg/udbJu8Sbyj)** - Ask your questions, see how the pros do it
- **Public SMP Server** - Come test our work at `play.xpfarm.org` - see what real quality looks like!

*Turn your plugin ideas into something that makes money - in hours, not weeks. Time is money, and I don't like wasting either.*

## License

This project is licensed under the [GNU Affero General Public License v3.0 or later](LICENSE).
