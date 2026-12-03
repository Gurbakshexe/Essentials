package exe.gurbaksh.command.player;

import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.command.base.PlayerCommand;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.manager.MessageManager;
import exe.gurbaksh.util.Permissions;
import org.bukkit.entity.Player;

/** /messagetoggle (/msgtoggle) - switches private messages to you off or on. */
public final class MessageToggleCommand extends PlayerCommand {

    private final MessageManager manager;

    public MessageToggleCommand(CommandContext context, MessageManager manager) {
        super(context, "msgtoggle", Permissions.MSG_TOGGLE);
        this.manager = manager;
    }

    @Override
    protected boolean execute(Player player, String label, String[] args) {
        boolean off = manager.toggle(player);
        messages().send(player, off ? Message.MSG_TOGGLE_OFF : Message.MSG_TOGGLE_ON);
        return true;
    }
}
