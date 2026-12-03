package exe.gurbaksh.command.movement;

import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.command.base.PlayerCommand;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.manager.DeathLocationManager;
import exe.gurbaksh.util.Permissions;
import exe.gurbaksh.util.Tasks;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Optional;

/** /back - teleports the player to the location where they last died. */
public final class BackCommand extends PlayerCommand {

    private final DeathLocationManager deathLocations;

    public BackCommand(CommandContext context, DeathLocationManager deathLocations) {
        super(context, "back", Permissions.BACK);
        this.deathLocations = deathLocations;
    }

    @Override
    protected boolean execute(Player player, String label, String[] args) {
        Optional<Location> destination = deathLocations.get(player.getUniqueId());
        if (destination.isEmpty()) {
            messages().send(player, Message.NO_DEATH_LOCATION);
            return false;
        }

        // teleportAsync works on both Paper and Folia (the target chunk may live in another region)
        player.teleportAsync(destination.get()).whenComplete((success, error) ->
                Tasks.runOnEntity(context.plugin(), player, () -> {
                    if (error == null && Boolean.TRUE.equals(success)) {
                        messages().send(player, Message.TELEPORTED);
                    } else {
                        messages().send(player, Message.TELEPORT_FAILED);
                    }
                }));
        return true;
    }
}
