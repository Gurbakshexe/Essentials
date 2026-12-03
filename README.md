# Essentials

An all-in-one essentials plugin for **Paper** and **Folia** Minecraft servers (1.21.1 – 26.x).
It covers the everyday commands a server needs: utility menus, teleports, warps, moderation tools and a built-in economy, all stored in a single SQLite database.

- **Author:** Gurbaksh
- **Version:** 1.0
- **Server:** Paper / Folia 1.21.1 up to 26.x (checked on every push by compiling against both)
- **Java:** 21+
- **Optional:** [Vault](https://github.com/MilkBowl/VaultAPI), [PlaceholderAPI](https://github.com/PlaceholderAPI/PlaceholderAPI)

## Features

- **Portable workstations:** open an anvil, crafting table, grindstone, loom, stonecutter, smithing or cartography table anywhere.
- **Teleportation:** spawn, warps and `/back`, with a teleport countdown and cooldowns.
- **Economy:** balances, payments, a pay menu, payment alerts and confirmations, plus Vault support so other plugins can use it.
- **Staff tools:** vanish, invsee, fly, gamemode, heal, feed, time and weather control, announcements.
- **Private messaging** with a per-player toggle.
- **Fully configurable** messages and settings, reloaded live with `/essentials reload`.

## Commands

| Category | Commands |
|---|---|
| Workstations | `/anvil` `/craft` `/grindstone` `/loom` `/stonecutter` `/smithingtable` `/cartographytable` `/enderchest` (`/ec`) |
| Items | `/repair [all] [player]` `/itemrename <name>` (`/ie`) `/hat` `/disposal` (`/trash`) `/clear [player]` |
| Player | `/heal` `/feed` `/fly` `/flyspeed <level>` `/walkspeed <level>` `/nightvision` (`/nv`) `/ping` |
| Gamemode | `/gamemode <mode> [player]` (`/gm`) `/gmc` `/gms` `/gma` `/gmsp` |
| World | `/day` `/night` `/sun` `/rain` |
| Teleport | `/spawn` `/setspawn` `/delspawn` `/warp [name]` `/setwarp <name>` `/delwarp <name>` `/back` |
| Messaging | `/message <player> <text>` (`/msg`) `/messagetoggle` (`/msgtoggle`) `/announcement <text>` (`/announce`) |
| Economy | `/balance [player]` (`/bal`, `/money`) `/pay <player> <amount>` `/payments` `/payalerts` `/payconfirm` `/eco <give\|take\|set> <player> <amount>` |
| Admin | `/vanish` (`/v`) `/invsee <player>` `/essentials reload` |

## Permissions

Every command uses `essentials.<command>` (for example `essentials.heal`). Actions on other players add `.others` (for example `essentials.heal.others`).

- `essentials.*` gives everything (default: op).
- Available to all players by default: `msg`, `msgtoggle`, `balance`, `pay`, `payments`, `payalerts`, `payconfirm`.
- `essentials.cooldown.bypass` skips command cooldowns.

## Installation

1. Download or build `Essentials-1.0.jar`.
2. Put it in your server's `plugins` folder.
3. Start the server. `config.yml`, `messages.yml` and `Data/data.db` are created automatically.

Data from older versions (`players.yml`, `pay-options.yml`, `warps.yml`, `spawn.yml`) is imported into the database on first start.

## Building from source

```bash
git clone https://github.com/Gurbakshexe/essentials.git
cd essentials
mvn clean package
```

The jar is written to `target/Essentials-1.0.jar`. In IntelliJ, open `pom.xml` as a project, set a Java 21 SDK, and run **Maven → Lifecycle → package**.

## Project layout

| Package | Contents |
|---|---|
| `config` | Settings, messages and typed config sections |
| `manager` | Cooldowns, vanish, spawn, warps, teleport countdown, ender chest |
| `economy` | Accounts, payments, pay menu, Vault and PlaceholderAPI hooks |
| `listener` | Event handlers |
| `command` | Commands grouped by topic |
| `util` | Small helpers |
