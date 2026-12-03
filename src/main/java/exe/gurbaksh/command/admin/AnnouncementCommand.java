package exe.gurbaksh.command.admin;

import exe.gurbaksh.command.base.BaseCommand;
import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.config.Settings;
import exe.gurbaksh.config.SoundSpec;
import exe.gurbaksh.manager.CooldownManager;
import exe.gurbaksh.util.Permissions;
import exe.gurbaksh.util.TextUtil;
import exe.gurbaksh.util.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.time.Duration;

/**
 * /announcement (/announce) &lt;text&gt; - shows a title on every player's screen and plays the sound from
 * config.yml (announcement.sound). The title text comes from messages.yml, the text after the
 * command is the subtitle (legacy and hex colours work).
 */
public final class AnnouncementCommand extends BaseCommand {

    private static final String COOLDOWN_KEY = "announcement";
    private static final long MILLIS_PER_TICK = 50L;

    public AnnouncementCommand(CommandContext context) {
        super(context);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!checkPermission(sender, Permissions.ANNOUNCEMENT)) {
            return true;
        }
        if (args.length == 0) {
            sendUsage(sender, "/" + label + " <text>");
            return true;
        }
        CooldownManager cooldowns = context.cooldowns();
        Player senderPlayer = sender instanceof Player player ? player : null;
        if (senderPlayer != null && cooldowns.isBlocked(senderPlayer, COOLDOWN_KEY)) {
            return true;
        }

        Settings settings = context.settings();
        Title.Times times = Title.Times.times(
                Duration.ofMillis(settings.announcementFadeInTicks() * MILLIS_PER_TICK),
                Duration.ofMillis(settings.announcementStayTicks() * MILLIS_PER_TICK),
                Duration.ofMillis(settings.announcementFadeOutTicks() * MILLIS_PER_TICK));
        Component subtitle = TextUtil.colorize(String.join(" ", args));
        Title title = Title.title(messages().component(Message.ANNOUNCEMENT_TITLE), subtitle, times);

        SoundSpec sound = settings.announcementSound();
        for (Player online : Bukkit.getOnlinePlayers()) {
            // each player is served on their own thread (Folia)
            Tasks.runOnEntity(context.plugin(), online, () -> {
                online.showTitle(title);
                if (sound != null) {
                    sound.play(online);
                }
            });
        }
        if (senderPlayer != null) {
            cooldowns.start(senderPlayer, COOLDOWN_KEY);
        }
        return true;
    }
}
