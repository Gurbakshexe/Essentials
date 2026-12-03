package exe.gurbaksh.command.player;

import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.command.base.TargetCommand;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.config.Settings;
import exe.gurbaksh.util.Permissions;
import exe.gurbaksh.util.PlayerUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** /feed [player] - sets hunger and saturation (20 and 20 by default). */
public final class FeedCommand extends TargetCommand {

    public FeedCommand(CommandContext context) {
        super(context, "feed", Permissions.FEED, Permissions.FEED_OTHERS);
    }

    @Override
    protected void run(CommandSender sender, Player target, boolean self) {
        Settings settings = context.settings();
        PlayerUtil.feed(target, settings.feedFoodLevel(), settings.feedSaturation());
        reply(sender, target, self, Message.FED, Message.FED_OTHER);
    }
}
