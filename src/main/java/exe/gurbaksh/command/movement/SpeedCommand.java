package exe.gurbaksh.command.movement;

import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.command.base.PlayerCommand;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.util.CommandUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Base for /flyspeed and /walkspeed. The player enters a level from 1 to the maximum set in
 * config.yml (10 by default), where 1 is the vanilla default speed and the maximum is the
 * fastest speed the game allows.
 */
abstract class SpeedCommand extends PlayerCommand {

    private static final Pattern PLAIN_NUMBER = Pattern.compile("[0-9]{1,3}(\\.[0-9]{1,3})?");
    private static final int MAX_SUGGESTIONS = 10;

    static final double MIN_LEVEL = 1.0D;

    private final String permission;
    private final double defaultSpeed;
    private final Message message;

    protected SpeedCommand(CommandContext context, String cooldownKey, String permission,
                           double defaultSpeed, Message message) {
        super(context, cooldownKey, permission);
        this.permission = permission;
        this.defaultSpeed = defaultSpeed;
        this.message = message;
    }

    protected abstract void applySpeed(Player player, float speed);

    @Override
    protected boolean execute(Player player, String label, String[] args) {
        int maxLevel = context.settings().maxSpeedLevel();
        Double level = parseLevel(args, maxLevel);
        if (level == null) {
            sendUsage(player, "/" + label + " <1-" + maxLevel + ">");
            return false;
        }
        applySpeed(player, toSpeed(level, defaultSpeed, maxLevel));
        messages().send(player, message, "%speed%", formatLevel(level));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1 || !CommandUtil.has(sender, permission)) {
            return List.of();
        }
        List<String> suggestions = new ArrayList<>();
        int last = Math.min(context.settings().maxSpeedLevel(), MAX_SUGGESTIONS);
        for (int level = 1; level <= last; level++) {
            String text = String.valueOf(level);
            if (text.startsWith(args[0])) {
                suggestions.add(text);
            }
        }
        return suggestions;
    }

    /** Returns the level, or null if the arguments are not exactly one plain number from 1 to the maximum. */
    static Double parseLevel(String[] args, int maxLevel) {
        if (args.length != 1 || !PLAIN_NUMBER.matcher(args[0]).matches()) {
            return null;
        }
        try {
            double level = Double.parseDouble(args[0]);
            if (level < MIN_LEVEL || level > maxLevel) {
                return null;
            }
            return level;
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    /** Maps level 1 to the default speed and the maximum level to 1.0. */
    static float toSpeed(double level, double defaultSpeed, int maxLevel) {
        double speed = defaultSpeed + ((level - MIN_LEVEL) / (maxLevel - MIN_LEVEL)) * (1.0D - defaultSpeed);
        return (float) Math.max(0.0D, Math.min(1.0D, speed));
    }

    static String formatLevel(double level) {
        return BigDecimal.valueOf(level).stripTrailingZeros().toPlainString();
    }
}
