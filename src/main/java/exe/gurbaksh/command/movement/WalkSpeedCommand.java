package exe.gurbaksh.command.movement;

import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.util.Permissions;
import org.bukkit.entity.Player;

/** /walkspeed &lt;level&gt; - changes your walking speed. */
public final class WalkSpeedCommand extends SpeedCommand {

    private static final double DEFAULT_WALK_SPEED = 0.2D;

    public WalkSpeedCommand(CommandContext context) {
        super(context, "walkspeed", Permissions.WALK_SPEED, DEFAULT_WALK_SPEED, Message.WALK_SPEED_SET);
    }

    @Override
    protected void applySpeed(Player player, float speed) {
        player.setWalkSpeed(speed);
    }
}
