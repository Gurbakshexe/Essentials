package exe.gurbaksh.command.player;

import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.command.base.TargetCommand;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.util.Permissions;
import exe.gurbaksh.util.PlayerUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** /heal [player] - restores health. */
public final class HealCommand extends TargetCommand {

    public HealCommand(CommandContext context) {
        super(context, "heal", Permissions.HEAL, Permissions.HEAL_OTHERS);
    }

    @Override
    protected void run(CommandSender sender, Player target, boolean self) {
        PlayerUtil.heal(target, context.settings().healExtinguishFire());
        reply(sender, target, self, Message.HEALED, Message.HEALED_OTHER);
    }
}
