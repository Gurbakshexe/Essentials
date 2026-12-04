package exe.gurbaksh.command.player;

import exe.gurbaksh.command.base.BaseCommand;
import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.util.CommandUtil;
import exe.gurbaksh.util.Permissions;
import exe.gurbaksh.util.Tasks;
import org.bukkit.GameMode;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * /gamemode (/gm) &lt;creative|survival|adventure|spectator&gt; [player].
 *
 * <p>Uses the same permissions and cooldowns as /gmc, /gms, /gma and /gmsp for the mode itself, and
 * essentials.gamemode.others to change another player. The texts are the gamemode section of messages.yml.</p>
 */
public final class GameModeSwitchCommand extends BaseCommand {

    /** One game mode with its names, permission, cooldown key and messages. */
    private enum Mode {
        CREATIVE(GameMode.CREATIVE, "Creative", "gmc", Permissions.GAMEMODE_CREATIVE,
                Message.GAMEMODE_CREATIVE, Message.GAMEMODE_ALREADY_CREATIVE, "creative", "c", "1"),
        SURVIVAL(GameMode.SURVIVAL, "Survival", "gms", Permissions.GAMEMODE_SURVIVAL,
                Message.GAMEMODE_SURVIVAL, Message.GAMEMODE_ALREADY_SURVIVAL, "survival", "s", "0"),
        ADVENTURE(GameMode.ADVENTURE, "Adventure", "gma", Permissions.GAMEMODE_ADVENTURE,
                Message.GAMEMODE_ADVENTURE, Message.GAMEMODE_ALREADY_ADVENTURE, "adventure", "a", "2"),
        SPECTATOR(GameMode.SPECTATOR, "Spectator", "gmsp", Permissions.GAMEMODE_SPECTATOR,
                Message.GAMEMODE_SPECTATOR, Message.GAMEMODE_ALREADY_SPECTATOR, "spectator", "sp", "3");

        private final GameMode gameMode;
        private final String displayName;
        private final String cooldownKey;
        private final String permission;
        private final Message changed;
        private final Message already;
        private final List<String> names;

        Mode(GameMode gameMode, String displayName, String cooldownKey, String permission,
             Message changed, Message already, String... names) {
            this.gameMode = gameMode;
            this.displayName = displayName;
            this.cooldownKey = cooldownKey;
            this.permission = permission;
            this.changed = changed;
            this.already = already;
            this.names = List.of(names);
        }

        /** The full name used in tab completion (the first entry of the names). */
        private String fullName() {
            return names.get(0);
        }

        static Mode parse(String text) {
            String lowered = text.toLowerCase(Locale.ROOT);
            for (Mode mode : values()) {
                if (mode.names.contains(lowered)) {
                    return mode;
                }
            }
            return null;
        }
    }

    public GameModeSwitchCommand(CommandContext context) {
        super(context);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args.length > 2) {
            sendUsage(sender, "/" + label + " <creative|survival|adventure|spectator>"
                    + (CommandUtil.has(sender, Permissions.GAMEMODE_OTHERS) ? " [player]" : ""));
            return true;
        }
        Mode mode = Mode.parse(args[0]);
        if (mode == null) {
            messages().send(sender, Message.GAMEMODE_INVALID);
            return true;
        }
        if (!checkPermission(sender, mode.permission)) {
            return true;
        }

        // naming yourself (also as a Bedrock player without the prefix) does not need essentials.gamemode.others
        boolean namesSelf = args.length == 2 && sender instanceof Player self
                && self.equals(CommandUtil.findVisiblePlayer(sender, args[1]));
        if (args.length == 1 || namesSelf) {
            Player player = requirePlayer(sender);
            if (player == null || context.cooldowns().isBlocked(player, mode.cooldownKey)) {
                return true;
            }
            if (change(player, mode)) {
                context.cooldowns().start(player, mode.cooldownKey);
            }
            return true;
        }

        if (!checkPermission(sender, Permissions.GAMEMODE_OTHERS)) {
            return true;
        }
        Player target = CommandUtil.findVisiblePlayer(sender, args[1]);
        if (target == null) {
            messages().send(sender, Message.PLAYER_NOT_FOUND);
            return true;
        }
        Player senderPlayer = sender instanceof Player player ? player : null;
        if (senderPlayer != null && context.cooldowns().isBlocked(senderPlayer, mode.cooldownKey)) {
            return true;
        }
        // the target may live on another region thread (Folia)
        Tasks.runOnEntity(context.plugin(), target, () -> {
            boolean self = senderPlayer != null && senderPlayer.getUniqueId().equals(target.getUniqueId());
            if (target.getGameMode() == mode.gameMode) {
                if (self) {
                    messages().send(target, mode.already);
                } else {
                    messages().send(sender, Message.GAMEMODE_ALREADY_OTHER,
                            "%player%", target.getName(), "%mode%", mode.displayName);
                }
                return;
            }
            target.setGameMode(mode.gameMode);
            if (!self) {
                messages().send(sender, Message.GAMEMODE_CHANGED_OTHER,
                        "%player%", target.getName(), "%mode%", mode.displayName);
            }
            messages().send(target, mode.changed);
            if (senderPlayer != null) {
                context.cooldowns().start(senderPlayer, mode.cooldownKey);
            }
        });
        return true;
    }

    /** Changes your own game mode. Returns false (no cooldown) when you were already in it. */
    private boolean change(Player player, Mode mode) {
        if (player.getGameMode() == mode.gameMode) {
            messages().send(player, mode.already);
            return false;
        }
        player.setGameMode(mode.gameMode);
        messages().send(player, mode.changed);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            String partial = args[0].toLowerCase(Locale.ROOT);
            List<String> suggestions = new ArrayList<>();
            for (Mode mode : Mode.values()) {
                if (CommandUtil.has(sender, mode.permission) && mode.fullName().startsWith(partial)) {
                    suggestions.add(mode.fullName());
                }
            }
            return suggestions;
        }
        if (args.length == 2
                && Mode.parse(args[0]) != null
                && CommandUtil.has(sender, Mode.parse(args[0]).permission)
                && CommandUtil.has(sender, Permissions.GAMEMODE_OTHERS)) {
            return CommandUtil.onlinePlayerNames(sender, args[1]);
        }
        return List.of();
    }
}
