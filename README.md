# CombatPlugin

CombatPlugin is a lightweight PvP combat-tag plugin for Minecraft **1.21.11**.
It can run as a standalone combat system and can optionally synchronize tags
with CombatLogX. It is intended for Paper, Purpur and compatible servers.

## How It Works

1. A player damages another player with a melee attack or player-shot
   projectile.
2. Both players receive a combat tag and the timer appears in the ActionBar.
3. Every valid hit resets the timer to the configured duration.
4. When the timer reaches zero, combat ends and the ActionBar is cleared.

If a tagged player disconnects, the plugin kills that player immediately. A
tagged player also cannot enter a WorldGuard safe zone while pushback is
enabled.

## Features

- **PvP-only combat tagging** — direct player attacks start combat; damage from
  mobs, lava, fire, fall damage and other environmental sources is ignored.
- **Projectile combat** — player-shot bows, crossbows, tridents, snowballs,
  eggs, ender pearls, wind charges and other Bukkit projectiles can tag a
  victim. Lingering potions are handled as well.
- **Resetting timer** — every valid hit resets both players to the configured
  combat duration (20 seconds by default).
- **ActionBar timer** — displays the remaining time continuously and clears it
  when combat ends. Opponent names are not shown.
- **Combat logging punishment** — a player who disconnects while tagged is
  killed immediately, causing normal death drops and XP handling.
- **Command blocking** — commands are blocked during combat by default, with a
  configurable whitelist and an administrator bypass permission.
- **Safe-zone pushback** — players in combat are pushed out of WorldGuard
  regions where the `pvp` flag is set to `deny`.
- **CombatLogX integration** — when CombatLogX is installed, tags and un-tags
  are forwarded through its API using a soft, reflection-based hook.
- **Configurable messages** using MiniMessage formatting.
- **Automatic localization** based on the player's client locale.
- Included translations for English, Russian, Ukrainian, Spanish, German,
  French, Portuguese, Chinese, Japanese and Korean.
- Debug logging for combat tags, blocked commands and safe-zone pushback.

## Requirements

- Paper, Purpur or another compatible server running Minecraft **1.21.11**.
- Java 21.
- CombatLogX is optional and is detected automatically.
- WorldGuard is optional and is required only for safe-zone region detection.

The optional plugins are soft dependencies and are not bundled into the JAR.

## Commands and Permissions

- `/combatplugin reload` — reloads the configuration.
- `/cp reload` — alias for the main command.

The command requires `combatplugin.admin`. The bypass permission
`combatplugin.bypass.commands` allows a player to use commands while tagged.

Operators receive the admin permission by default through the server's normal
permission handling.

## Configuration

The configuration is created automatically on the first startup:

```yaml
language: auto
debug: false

# Combat duration in seconds
combat-timer-seconds: 20

actionbar:
  enabled: true
  text: "<red><bold>Combat</bold> - <yellow>{time}s</yellow>"

commands:
  block-all: true
  whitelist: []
  blocked-message: "<red>You cannot use commands while in combat!</red>"

safezone:
  pushback-enabled: true
  pushback-force: 1.2
  pushback-upward: 0.3
  pushback-message: "<red>You cannot enter a safe zone while in combat!</red>"
```

`language: auto` selects a supported language from the player's Minecraft
client locale. It can also be set explicitly to `en`, `ru`, `uk`, `es`, `de`,
`fr`, `pt`, `zh`, `ja` or `ko`.

The `actionbar.text` and message values use MiniMessage syntax. Translated
messages and localized ActionBar text are stored in `messages.yml`. The
`{time}` placeholder contains the remaining combat seconds.

When `commands.block-all` is enabled, all player commands are denied during
combat unless they match an entry in `commands.whitelist` or the player has
`combatplugin.bypass.commands`.

When `safezone.pushback-enabled` is enabled and WorldGuard is present, entering
a region with `pvp: deny` pushes the tagged player back and sends the localized
safe-zone message. The horizontal and upward push strength are configurable.

## Building

To compile the plugin:

```bash
mvn clean package
```

The compiled artifact will be generated at:
`target/CombatPlugin-1.0.0.jar`

Copy the JAR into the server's `plugins/` directory and restart the server.
