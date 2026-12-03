package exe.gurbaksh.command.movement;

import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.command.base.TargetCommand;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.manager.FlyManager;
import exe.gurbaksh.util.Permissions;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** /fly [player] - toggles the ability to fly in every game mode. */
public final class FlyCommand extends TargetCommand {

    private final FlyManager flyManager;

    public FlyCommand(CommandContext context, FlyManager flyManager) {
        super(context, "fly", Permissions.FLY, Permissions.FLY_OTHERS);
        this.flyManager = flyManager;
    }

    @Override
    protected void run(CommandSender sender, Player target, boolean self) {
        boolean enable = !flyManager.isEnabled(target);
        if (enable) {
            flyManager.enable(target);
        } else {
            flyManager.disable(target);
        }
        reply(sender, target, self,
                enable ? Message.FLY_ENABLED : Message.FLY_DISABLED,
                enable ? Message.FLY_ENABLED_OTHER : Message.FLY_DISABLED_OTHER);
    }
}
