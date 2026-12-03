package exe.gurbaksh.command.movement;

import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.util.Permissions;
import org.bukkit.entity.Player;

/** /flyspeed &lt;level&gt; - changes your flying speed. */
public final class FlySpeedCommand extends SpeedCommand {

    private static final double DEFAULT_FLY_SPEED = 0.1D;

    public FlySpeedCommand(CommandContext context) {
        super(context, "flyspeed", Permissions.FLY_SPEED, DEFAULT_FLY_SPEED, Message.FLY_SPEED_SET);
    }

    @Override
    protected void applySpeed(Player player, float speed) {
        player.setFlySpeed(speed);
    }
}
