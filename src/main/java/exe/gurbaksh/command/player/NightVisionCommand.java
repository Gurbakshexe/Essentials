package exe.gurbaksh.command.player;

import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.command.base.PlayerCommand;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.manager.NightVisionManager;
import exe.gurbaksh.util.Permissions;
import org.bukkit.entity.Player;

/** /nightvision (/nv) - toggles permanent night vision. */
public final class NightVisionCommand extends PlayerCommand {

    private final NightVisionManager manager;

    public NightVisionCommand(CommandContext context, NightVisionManager manager) {
        super(context, "nightvision", Permissions.NIGHT_VISION);
        this.manager = manager;
    }

    @Override
    protected boolean execute(Player player, String label, String[] args) {
        boolean enabled = manager.toggle(player);
        messages().send(player, enabled ? Message.NIGHT_VISION_ENABLED : Message.NIGHT_VISION_DISABLED);
        return true;
    }
}
