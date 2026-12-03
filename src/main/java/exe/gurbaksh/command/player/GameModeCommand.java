package exe.gurbaksh.command.player;

import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.command.base.PlayerCommand;
import exe.gurbaksh.config.Message;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

/** /gmc, /gms, /gmsp and /gma - changes your own game mode (and tells you when you are already in it). */
public final class GameModeCommand extends PlayerCommand {

    private final GameMode gameMode;
    private final Message changedMessage;
    private final Message alreadyMessage;

    public GameModeCommand(CommandContext context, String cooldownKey, GameMode gameMode,
                           String permission, Message changedMessage, Message alreadyMessage) {
        super(context, cooldownKey, permission);
        this.gameMode = gameMode;
        this.changedMessage = changedMessage;
        this.alreadyMessage = alreadyMessage;
    }

    @Override
    protected boolean execute(Player player, String label, String[] args) {
        if (player.getGameMode() == gameMode) {
            // nothing changed, so no cooldown is started
            messages().send(player, alreadyMessage);
            return false;
        }
        player.setGameMode(gameMode);
        messages().send(player, changedMessage);
        return true;
    }
}
