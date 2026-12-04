<div align="center">

# Essentials

**An all-in-one essentials plugin for Paper and Folia servers.**

Portable workstations · Teleports & warps · Vanish · Staff tools · Private messaging · Built-in economy

![Version](https://img.shields.io/badge/version-1.0-blue)
![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1%20–%2026.x-brightgreen)
![Platforms](https://img.shields.io/badge/platform-Paper%20%7C%20Folia-orange)
![Java](https://img.shields.io/badge/Java-21%2B-red)
![Bedrock](https://img.shields.io/badge/Geyser-Bedrock%20ready-lightgrey)

[Download](https://github.com/Gurbakshexe/Essentials/releases/latest) · [Commands](#commands) · [Permissions](#permissions) · [Configuration](#configuration) · [Building](#building-from-source)

</div>

---

## Table of contents

- [Overview](#overview)
- [Requirements](#requirements)
- [Installation](#installation)
- [Features](#features)
- [Commands](#commands)
- [Permissions](#permissions)
- [Configuration](#configuration)
- [PlaceholderAPI placeholders](#placeholderapi-placeholders)
- [Data storage](#data-storage)
- [Building from source](#building-from-source)
- [Project structure](#project-structure)
- [Support](#support)

---

## Overview

Essentials gives a server the everyday commands it needs in one lightweight plugin: crafting stations you can open anywhere, spawn and warps with a teleport countdown, a complete vanish system, staff utilities, private messages and a fast economy with Vault support.

It is built for performance. Hot paths such as movement and game events do a single counter check, saving happens off the main thread, and everything is stored in one SQLite database. The plugin runs natively on **Folia** as well as **Paper**, and works for **Java and Bedrock (Geyser) players** alike, including Bedrock usernames such as `.Steve`.

Every message is editable in `messages.yml`, every option is documented in `config.yml`, and both reload live with `/essentials reload`.

## Requirements

| | |
|---|---|
| **Server software** | Paper or Folia |
| **Minecraft version** | 1.21.1 up to 26.x |
| **Java** | 21 or newer (whatever your server version requires) |
| **Optional** | [Vault](https://github.com/MilkBowl/VaultAPI) for economy integration and `%prefix%`/`%suffix%` in chat · [PlaceholderAPI](https://github.com/PlaceholderAPI/PlaceholderAPI) for placeholders |
| **Bedrock players** | Works with Geyser and Floodgate out of the box; no extra setup |

## Installation

1. Download `Essentials-1.0.jar` from the [latest release](https://github.com/Gurbakshexe/Essentials/releases/latest).
2. Place it in your server's `plugins` folder.
3. Start or restart the server.
4. Edit `plugins/Essentials/config.yml` and `messages.yml` to your liking, then run `/essentials reload`.

Files created on first start:

```
plugins/Essentials/
├── config.yml      # all settings
├── messages.yml    # all texts
└── Data/
    └── data.db     # balances, pay settings, warps and spawn
```

> **Upgrading from an older build?** Old `players.yml`, `pay-options.yml`, `warps.yml` and `spawn.yml` files are imported into the database automatically, once, on first start.

---

## Features

### Portable workstations
Open an anvil, crafting table, grindstone, loom, stonecutter, smithing table or cartography table anywhere, without placing the block.

### Custom ender chest
`/enderchest` opens your ender chest from anywhere. The size is configurable from **1 to 6 rows**, and the same menu opens when you right-click a placed ender chest, complete with the lid animation and sounds.
- Rows 1–3 are the vanilla ender chest, so blocks and the command always show the same items.
- Rows 4–6 are extra storage.
- Lowering the row count never deletes items; they return when the rows are raised again.

### Spawn, warps and `/back`
- Set a server spawn and any number of named warps.
- Optional teleport countdown with chat, action bar or title display, and configurable sounds for the countdown, arrival and cancellation.
- The countdown is cancelled if the player moves or takes damage (both configurable).
- New players can be sent to spawn on their first join.
- `/back` returns a player to where they last died.

### Vanish
A complete vanish system. Vanished players are invisible to everyone without `essentials.vanish`:
- hidden in the world, tab list, tab completion, `/list` and the server list player count
- no join, quit, death or advancement messages
- commands such as `/msg` and `/tp` answer "player not found" for vanished targets
- mobs don't target them, and they don't pick up items, arrows or experience (orbs don't fly to them)
- no pressure plates, tripwires or farmland trampling
- sculk sensors, shriekers and wardens don't notice them
- vanish can persist across relogs and restarts

Every one of these can be switched on or off in `config.yml`.

### Staff and player utilities
Heal, feed, fly with adjustable fly and walk speed, game mode switching, night vision, ping, clearing inventories, viewing and editing another player's inventory live (`/invsee`), and server-wide announcements shown as a title with a sound.

### Items
Repair the held item or a whole inventory, rename items with colour codes, wear any item as a hat, and throw items away in a disposal menu.

### Private messaging
Send private messages to online players and turn incoming messages off with `/msgtoggle`. You can't message yourself, and offline or vanished players can't be messaged.

### Economy
- Whole-number balances with amount shortcuts: `5k`, `2.5m`, `1b`, `3t`.
- `/pay` with a minimum amount, an optional confirmation screen, and per-player toggles to block incoming payments or payment alerts.
- Admin control with `/eco give | take | set`; `take` refuses amounts larger than the balance.
- Registers with **Vault**, so shops, jobs and other plugins use it automatically.
- **PlaceholderAPI** placeholders for any player's balance.
- Saves are batched and written off the main thread.

### Chat format
A configurable public chat format supporting `%player%`, `%chat%`, Vault `%prefix%`/`%suffix%`, any PlaceholderAPI placeholder, `&` colour codes and hex colours (`&#fcba03`). Colour codes and placeholders typed by players in chat are not parsed.

### Welcome messages
A welcome message on join, with a separate first-join message. It can replace the vanilla join message, be shown to everyone or only the joining player, and appear in chat, the action bar or as a title.

### Cooldowns
Every command has its own cooldown in seconds (decimals allowed). A command that fails doesn't start its cooldown, and `essentials.cooldown.bypass` ignores all cooldowns.

---

## Commands

`<required>` · `[optional]` · Aliases are shown in brackets after the command.

### Workstations

| Command | Aliases | Description | Permission |
|---|---|---|---|
| `/anvil` | | Opens an anvil. | `essentials.anvil` |
| `/craft` | | Opens a crafting table. | `essentials.craft` |
| `/grindstone` | | Opens a grindstone. | `essentials.grindstone` |
| `/loom` | | Opens a loom. | `essentials.loom` |
| `/stonecutter` | | Opens a stonecutter. | `essentials.stonecutter` |
| `/smithingtable` | | Opens a smithing table. | `essentials.smithingtable` |
| `/cartographytable` | | Opens a cartography table. | `essentials.cartographytable` |
| `/enderchest` | `/ec` | Opens your ender chest with the configured number of rows. | `essentials.enderchest` |

### Items

| Command | Aliases | Description | Permission |
|---|---|---|---|
| `/repair` | | Repairs the item in your main hand. | `essentials.repair` |
| `/repair all` | | Repairs every item in your inventory and armour. | `essentials.repair.all` |
| `/repair all <player>` | | Repairs every item of another player. | `essentials.repair.all.others` |
| `/itemrename <name>` | `/ie` | Renames the held item. Supports `&` and hex colours; the length limit is configurable. | `essentials.itemrename` |
| `/hat` | | Wears the held item on your head. Helmets with Curse of Binding can't be swapped outside creative. | `essentials.hat` |
| `/disposal` | `/trash` | Opens a menu that destroys everything left in it when closed. | `essentials.disposal` |

### Player

| Command | Aliases | Description | Permission |
|---|---|---|---|
| `/heal [player]` | | Restores health (and puts out fire, configurable). | `essentials.heal` · others: `essentials.heal.others` |
| `/feed [player]` | | Fills hunger and saturation to the configured levels. | `essentials.feed` · others: `essentials.feed.others` |
| `/fly [player]` | | Toggles flight. | `essentials.fly` · others: `essentials.fly.others` |
| `/flyspeed <level>` | | Sets flying speed. Level 1 is normal speed, up to `speed.max-level`. | `essentials.flyspeed` |
| `/walkspeed <level>` | | Sets walking speed. Level 1 is normal speed, up to `speed.max-level`. | `essentials.walkspeed` |
| `/clear [player]` | | Empties the inventory, armour and off-hand. | `essentials.clear` · others: `essentials.clear.others` |
| `/nightvision` | `/nv` | Toggles permanent night vision. It is removed if the permission is lost. | `essentials.nightvision` |
| `/ping [player]` | | Shows connection latency. | `essentials.ping` · others: `essentials.ping.others` |

### Game mode

| Command | Aliases | Description | Permission |
|---|---|---|---|
| `/gmc` | | Switches you to creative. | `essentials.gmc` |
| `/gms` | | Switches you to survival. | `essentials.gms` |
| `/gma` | | Switches you to adventure. | `essentials.gma` |
| `/gmsp` | | Switches you to spectator. | `essentials.gmsp` |
| `/gamemode <mode> [player]` | `/gm` | Sets any game mode. Accepts `creative`, `survival`, `adventure`, `spectator` and their short forms. | The mode's permission above |

To change another player's game mode, use `/gamemode <mode> <player>`, which also needs `essentials.gamemode.others`.

### World

| Command | Description | Permission |
|---|---|---|
| `/day` | Sets the time to day in your world (main world from console). | `essentials.day` |
| `/night` | Sets the time to night. | `essentials.night` |
| `/sun` | Clears the weather. | `essentials.sun` |
| `/rain` | Starts rain. | `essentials.rain` |

### Teleport

| Command | Description | Permission |
|---|---|---|
| `/spawn` | Teleports to spawn after the countdown. | `essentials.spawn` |
| `/setspawn` | Sets spawn at your location. | `essentials.setspawn` |
| `/delspawn` | Removes the spawn point. | `essentials.delspawn` |
| `/warp` | Lists all warps. | `essentials.warp` |
| `/warp <name>` | Teleports to a warp after the countdown. | `essentials.warp` |
| `/setwarp <name>` | Creates or moves a warp (letters, numbers, `_` and `-`, up to 32 characters). | `essentials.setwarp` |
| `/delwarp <name>` | Deletes a warp. | `essentials.delwarp` |
| `/back` | Returns to your last death location. | `essentials.back` |

### Messaging

| Command | Aliases | Description | Permission |
|---|---|---|---|
| `/message <player> <message>` | `/msg` | Sends a private message to an online player. | `essentials.msg` *(everyone)* |
| `/messagetoggle` | `/msgtoggle` | Turns incoming private messages on or off. | `essentials.msgtoggle` *(everyone)* |
| `/announcement <text>` | `/announce` | Shows a title with a sound to every online player. | `essentials.announcement` |

### Economy

| Command | Aliases | Description | Permission |
|---|---|---|---|
| `/balance` | `/bal`, `/money` | Shows your balance. | `essentials.balance` *(everyone)* |
| `/balance <player>` | | Shows another player's balance. | `essentials.balance.others` |
| `/pay <player> <amount>` | | Sends money. Accepts `5k`, `2.5m`, `1b`, `3t`. | `essentials.pay` *(everyone)* |
| `/payments` | | Turns receiving payments on or off. | `essentials.payments` *(everyone)* |
| `/payalerts` | | Turns notifications for received payments on or off. | `essentials.payalerts` *(everyone)* |
| `/payconfirm` | | Turns the confirmation screen before each payment on or off. | `essentials.payconfirm` *(everyone)* |
| `/eco give <player> <amount>` | | Adds money to a player. | `essentials.eco` |
| `/eco take <player> <amount>` | | Removes money; refused if the player has less. | `essentials.eco` |
| `/eco set <player> <amount>` | | Sets a player's balance. | `essentials.eco` |

### Admin

| Command | Aliases | Description | Permission |
|---|---|---|---|
| `/vanish` | `/v` | Toggles vanish. Holders of this permission can also see vanished players. | `essentials.vanish` |
| `/invsee <player>` | | Opens a live, editable view of a player's inventory, armour and off-hand. Only one viewer per player at a time. | `essentials.invsee` |
| `/essentials reload` | | Reloads `config.yml` and `messages.yml`. | `essentials.reload` |

> **Player names:** commands accept any online player's exact name, case-insensitive, including Bedrock names such as `.Steve`. Tab completion never suggests players you can't see.

---

## Permissions

All permissions default to **operators only** unless marked *everyone*. Grant them with a permissions plugin such as [LuckPerms](https://luckperms.net).

### Wildcards and special permissions

| Permission | Description | Default |
|---|---|---|
| `essentials.*` | Every permission in the plugin. | op |
| `essentials.cooldown.bypass` | Ignores all command cooldowns. With `teleport.bypass-delay: true`, also skips the teleport countdown. | op |

### Full list

| Permission | Grants | Default |
|---|---|---|
| `essentials.anvil` | `/anvil` | op |
| `essentials.craft` | `/craft` | op |
| `essentials.grindstone` | `/grindstone` | op |
| `essentials.loom` | `/loom` | op |
| `essentials.stonecutter` | `/stonecutter` | op |
| `essentials.smithingtable` | `/smithingtable` | op |
| `essentials.cartographytable` | `/cartographytable` | op |
| `essentials.enderchest` | `/enderchest` | op |
| `essentials.repair` | `/repair` (held item) | op |
| `essentials.repair.all` | `/repair all` | op |
| `essentials.repair.all.others` | `/repair all <player>` | op |
| `essentials.itemrename` | `/itemrename` | op |
| `essentials.hat` | `/hat` | op |
| `essentials.disposal` | `/disposal` | op |
| `essentials.heal` | `/heal` | op |
| `essentials.heal.others` | `/heal <player>` | op |
| `essentials.feed` | `/feed` | op |
| `essentials.feed.others` | `/feed <player>` | op |
| `essentials.fly` | `/fly` | op |
| `essentials.fly.others` | `/fly <player>` | op |
| `essentials.flyspeed` | `/flyspeed` | op |
| `essentials.walkspeed` | `/walkspeed` | op |
| `essentials.clear` | `/clear` | op |
| `essentials.clear.others` | `/clear <player>` | op |
| `essentials.nightvision` | `/nightvision` | op |
| `essentials.ping` | `/ping` | op |
| `essentials.ping.others` | `/ping <player>` | op |
| `essentials.gmc` | Creative mode (`/gmc`, `/gamemode creative`) | op |
| `essentials.gms` | Survival mode (`/gms`, `/gamemode survival`) | op |
| `essentials.gma` | Adventure mode (`/gma`, `/gamemode adventure`) | op |
| `essentials.gmsp` | Spectator mode (`/gmsp`, `/gamemode spectator`) | op |
| `essentials.gamemode.others` | Changing another player's game mode | op |
| `essentials.day` | `/day` | op |
| `essentials.night` | `/night` | op |
| `essentials.sun` | `/sun` | op |
| `essentials.rain` | `/rain` | op |
| `essentials.spawn` | `/spawn` | op |
| `essentials.setspawn` | `/setspawn` | op |
| `essentials.delspawn` | `/delspawn` | op |
| `essentials.warp` | `/warp` | op |
| `essentials.setwarp` | `/setwarp` | op |
| `essentials.delwarp` | `/delwarp` | op |
| `essentials.back` | `/back` | op |
| `essentials.msg` | `/message` | **everyone** |
| `essentials.msgtoggle` | `/messagetoggle` | **everyone** |
| `essentials.announcement` | `/announcement` | op |
| `essentials.balance` | `/balance` | **everyone** |
| `essentials.balance.others` | `/balance <player>` | op |
| `essentials.pay` | `/pay` | **everyone** |
| `essentials.payments` | `/payments` | **everyone** |
| `essentials.payalerts` | `/payalerts` | **everyone** |
| `essentials.payconfirm` | `/payconfirm` | **everyone** |
| `essentials.eco` | `/eco` | op |
| `essentials.vanish` | `/vanish`, and seeing vanished players | op |
| `essentials.invsee` | `/invsee` | op |
| `essentials.reload` | `/essentials reload` | op |

> Naming yourself as the target (for example `/heal YourName`) only needs the normal permission, not `.others`.

---

## Configuration

Every option in `config.yml` is commented in the file itself. The sections are:

| Section | What it controls |
|---|---|
| `cooldowns` | Per-command cooldown in seconds. `0` disables it. |
| `welcome` | Welcome and first-join message: on/off, replacing the vanilla join message, audience (`EVERYONE` / `PLAYER`), display (`Chat`, `ActionBar`, `Title`, `Subtitle`), delay and title timings. |
| `spawn` | Countdown seconds, first-join teleport, countdown display, and countdown / teleport / cancel sounds. |
| `warp` | Countdown seconds, display and sounds for warps. |
| `teleport` | Cancel the countdown on movement or damage, and whether bypass players skip it. |
| `enderchest` | Number of rows (1–6). |
| `invsee` | Filler item for unused menu slots. |
| `speed` | Highest level for `/flyspeed` and `/walkspeed` (2–100). |
| `announcement` | Title timings and sound. |
| `vanish` | Persistence and every individual vanish protection listed under [Vanish](#vanish), including which commands are blocked from targeting vanished players. |
| `night-vision` | Effect amplifier, particles and icon. |
| `heal` / `feed` | Extinguishing fire, and the food and saturation levels. |
| `itemrename` | Maximum name length and removal of default italics. |
| `economy` | Starting balance, autosave interval, `/pay` on/off, minimum payment, and the confirmation screen's rows, slots, items and click guard. |
| `chat-format` | The public chat format. Set it to `''` to keep the server's own format. |
| `disposal` | Rows and title of the disposal menu. |

**Sounds** accept Minecraft sound names (`block.note_block.pling`) or the enum style (`BLOCK_NOTE_BLOCK_PLING`), with volume `0`–`10` and pitch `0.5`–`2`.

**Messages:** every text the plugin sends is in `messages.yml`, supporting `&` colour codes and hex colours (`&#RRGGBB`). Keys missing from an older `messages.yml` fall back to the built-in defaults, so updates never break your file.

---

## PlaceholderAPI placeholders

Available when PlaceholderAPI is installed (identifier `economy`):

| Placeholder | Returns | Example |
|---|---|---|
| `%economy_raw%` | The viewer's balance as a plain number. | `2500000` |
| `%economy_formatted%` | The viewer's balance, formatted. | `2.5M` |
| `%economy_raw_<player>%` | A player's balance as a plain number. | `%economy_raw_Steve%` |
| `%economy_formatted_<player>%` | A player's balance, formatted. | `%economy_formatted_.Steve%` |

`%economy_format%` and `%economy_format_<player>%` work as shorter forms of the formatted placeholders.

---

## Data storage

Balances, pay settings, warps and spawn are kept in a single SQLite database at `plugins/Essentials/Data/data.db`. Vanish state is stored on the player's own data, so it follows them across restarts. Balance changes are batched and written in the background at the interval set by `economy.save-interval-seconds`, and everything is saved on shutdown. Back up this one file to back up the plugin's data.

---

## Building from source

Requires **JDK 21** and **Maven**.

```bash
git clone https://github.com/Gurbakshexe/Essentials.git
cd Essentials
mvn clean package
```

The jar is written to `target/Essentials-1.0.jar`.

**IntelliJ IDEA:** open `pom.xml` as a project, set the project SDK to Java 21, then run **Maven → Lifecycle → package**.

### Continuous integration

- **Compatibility check:** every push compiles the plugin against Paper 1.21.1, the newest 1.21.x and the newest 26.x.
- **Build and release:** every push to `main` builds the jar and publishes it as a GitHub release, named after the `<version>` in `pom.xml`.

---

## Project structure

```
src/main/java/exe/gurbaksh/
├── Essentials.java     Plugin entry point: startup, shutdown and reload
├── command/            Commands, grouped by topic
│   ├── admin/          /announcement, /essentials, /invsee
│   ├── base/           Shared command base classes
│   ├── economy/        /balance, /pay, /eco and the pay toggles
│   ├── item/           /hat, /itemrename, /repair
│   ├── menu/           Workstation commands
│   ├── movement/       /back, /fly, /flyspeed, /walkspeed
│   ├── player/         /heal, /feed, /msg, /vanish, /gamemode and more
│   ├── teleport/       Spawn and warp commands
│   └── world/          /day, /night, /sun, /rain
├── config/             Typed settings and messages
├── economy/            Accounts, payments, pay menu, Vault and PlaceholderAPI hooks
├── listener/           Event listeners
├── manager/            Vanish, teleports, warps, spawn, ender chest, invsee, cooldowns
├── storage/            SQLite database
└── util/               Scheduling (Paper and Folia), menus, command helpers
```

---

## Support

Found a bug or have a feature request? [Open an issue](https://github.com/Gurbakshexe/Essentials/issues) with your server version, plugin version and steps to reproduce.

<div align="center">

Made by **Gurbaksh**

</div>
