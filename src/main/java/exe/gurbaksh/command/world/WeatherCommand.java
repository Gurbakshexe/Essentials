package exe.gurbaksh.command.world;

import exe.gurbaksh.command.base.BaseCommand;
import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.util.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.concurrent.ThreadLocalRandom;

/**
 * /sun and /rain - the same as {@code /weather clear} and {@code /weather rain} in the world you are in
 * (the main world when run from the console).
 */
public final class WeatherCommand extends BaseCommand {

    private final String cooldownKey;
    private final String permission;
    private final boolean rain;
    private final Message message;

    public WeatherCommand(CommandContext context, String cooldownKey, String permission, boolean rain, Message message) {
        super(context);
        this.cooldownKey = cooldownKey;
        this.permission = permission;
        this.rain = rain;
        this.message = message;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!checkPermission(sender, permission)) {
            return true;
        }
        Player player = sender instanceof Player p ? p : null;
        if (player != null && context.cooldowns().isBlocked(player, cooldownKey)) {
            return true;
        }
        World world = player != null ? player.getWorld() : Bukkit.getWorlds().get(0);
        // weather belongs to the global region on Folia
        Tasks.runGlobal(context.plugin(), () -> apply(world));
        messages().send(sender, message);
        if (player != null) {
            context.cooldowns().start(player, cooldownKey);
        }
        return true;
    }

    /** Same durations as the vanilla /weather command: clear 5 to 15 minutes, rain 10 to 20 minutes. */
    private void apply(World world) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        if (rain) {
            world.setClearWeatherDuration(0);
            world.setStorm(true);
            world.setThundering(false);
            world.setWeatherDuration(random.nextInt(12_000, 24_001));
        } else {
            world.setStorm(false);
            world.setThundering(false);
            world.setClearWeatherDuration(random.nextInt(12_000, 180_001));
        }
    }
}
