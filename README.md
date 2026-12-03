# Essentials 1.0

Paper / Folia plugin by Gurbaksh. Main class: `exe.gurbaksh.Essentials`.

## Build (IntelliJ)

1. **File > Open** and select the `pom.xml` in this folder (open as project).
2. Use a Java 21 or newer JDK (Project Structure > SDK).
3. Maven tool window > **Lifecycle > package**.
4. The plugin is `target/Essentials-1.0.jar`. Put it in the server's `plugins` folder.

Command line: `mvn clean package`

Dependencies are downloaded by Maven: paper-api 1.21.1 (compile target, newer versions run it),
VaultAPI 1.7.1 and PlaceholderAPI 2.11.6 (both optional at runtime).

## Layout

| Package | Content |
|---|---|
| `config` | `Settings`, `Messages`, `Message` and the typed sections of config.yml |
| `manager` | state and logic: cooldowns, vanish, spawn, warps, teleport countdown, ender chest ... |
| `economy` | accounts, payments, pay menu, Vault and PlaceholderAPI hooks |
| `listener` | event handlers |
| `command` | commands grouped by topic (`player`, `movement`, `teleport`, `economy`, `item`, `menu`, `admin`) |
| `util` | small helpers |

Files in the plugin folder: `config.yml`, `messages.yml`. All data lives in one SQLite file, `Data/data.db` (created on first start): balances, pay switches, warps and the spawn.
Data from older versions (`players.yml`, `pay-options.yml`, `warps.yml`, `spawn.yml`) is imported into it automatically the first time. `/essentials reload` re-reads config.yml and messages.yml and applies the changes (it is the only reload command; `/eco reload` was removed).

## Welcome message

`welcome` in config.yml replaces the vanilla join message with the text from `welcome.message` (and
`welcome.first-join` for a first join) in messages.yml. `display` is `CHAT`, `ACTION_BAR`, `TITLE` or
`SUBTITLE`, `audience` is `EVERYONE` or `PLAYER`, `replace-vanilla-join-message` removes the vanilla line.

## Economy permission nodes

`essentials.balance`, `essentials.pay`, `essentials.payments`, `essentials.payalerts`, `essentials.payconfirm`
are given to everybody by default; `essentials.balance.others` and `essentials.eco` are operator only.

## Commands and permissions added in this version

| Command | Permission | Notes |
|---|---|---|
| `/day`, `/night` | `essentials.day`, `essentials.night` | `time set day` / `time set night` in your world |
| `/sun`, `/rain` | `essentials.sun`, `essentials.rain` | `weather clear` / `weather rain` in your world |
| `/gamemode <creative\|survival\|adventure\|spectator> [player]` (`/gm`) | the mode's node (`essentials.gmc`, `gms`, `gma`, `gmsp`), `essentials.gamemode.others` for another player | uses the `gamemode:` texts of messages.yml |
| `/repair all [player]` | `essentials.repair.all`, `essentials.repair.all.others` for another player | the player name is only suggested to operators and holders of `essentials.repair.all.others` |
| `/announcement` (`/announce`) | `essentials.announcement` | plays `announcement.sound` from config.yml |

`first-join-spawn: true` in config.yml teleports a player who joins for the first time to the `/setspawn` location.
Ender chest blocks use the same rows and title as `/enderchest` (config.yml `enderchest.rows`, messages.yml `enderchest.title`).

## Compatibility

Compiled against Paper 1.21.1 (Java 21 bytecode) and written to run unchanged on Paper and Folia from 1.21.1 up to the
newest versions. Version-dependent features (menus, sounds, Paper-only events) are looked up at runtime, and each listener
is registered on its own, so a feature a server version lacks is skipped with a console warning instead of breaking the plugin.

## Fixes and optimizations (still version 1.0)

- Economy saves only the accounts that changed (SQLite upsert) instead of deleting and rewriting every account each interval.
- Account name lookups no longer scan all accounts when a name is unknown (Vault `hasAccount(name)` calls are now O(1)).
- SQLite driver is loaded explicitly and a busy timeout is set.
- `/heal`, `/feed`, `/fly`, `/ping`, `/clear` with your own name as the argument now only need the self permission.


## Chat, private messages, disposal

| Feature | Details |
|---|---|
| `chat-format` (config.yml) | default `%prefix%%player% &7▶ %chat%`; `%prefix%`/`%suffix%` via Vault, any PlaceholderAPI placeholder (e.g. `%eternal_tags%`) works; empty = vanilla chat |
| `/message`, `/msg <player> <message>` | `essentials.msg` (default: everyone); operators see all private messages |
| `/messagetoggle`, `/msgtoggle` | `essentials.msgtoggle` (default: everyone); blocks incoming /msg |
| `/disposal`, `/trash` | `essentials.disposal` (default: op); `disposal.rows` (default 3 = 27 slots) and `disposal.title` (default `&8Disposal`) in config.yml |
