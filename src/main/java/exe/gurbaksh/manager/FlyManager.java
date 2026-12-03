package exe.gurbaksh.manager;

import org.bukkit.GameMode;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

/**
 * Handles the "can fly in every game mode" state.
 *
 * <p>The state is stored on the player (persistent data container) so it survives relogs and
 * restarts. Minecraft resets flight whenever the game mode changes, so the listener re-applies it.</p>
 */
public final class FlyManager {

    private final Plugin plugin;
    private final NamespacedKey stateKey;

    public FlyManager(Plugin plugin) {
        this.plugin = plugin;
        this.stateKey = new NamespacedKey(plugin, "fly");
    }

    public boolean isEnabled(Player player) {
        PersistentDataContainer data = player.getPersistentDataContainer();
        Byte value = data.get(stateKey, PersistentDataType.BYTE);
        return value != null && value == (byte) 1;
    }

    /** Must run on the player's thread. */
    public void enable(Player player) {
        player.getPersistentDataContainer().set(stateKey, PersistentDataType.BYTE, (byte) 1);
        player.setAllowFlight(true);
    }

    /** Must run on the player's thread. Creative and spectator keep their built-in flight. */
    public void disable(Player player) {
        player.getPersistentDataContainer().remove(stateKey);
        GameMode mode = player.getGameMode();
        if (mode != GameMode.CREATIVE && mode != GameMode.SPECTATOR) {
            player.setFlying(false);
            player.setAllowFlight(false);
        }
    }

    /** Makes sure a player that has fly enabled is allowed to fly. */
    public void apply(Player player) {
        if (isEnabled(player) && !player.getAllowFlight()) {
            player.setAllowFlight(true);
        }
    }

    /** Re-applies on the next tick, after the server has finished resetting abilities (Folia-safe). */
    public void applyLater(Player player) {
        player.getScheduler().runDelayed(plugin, task -> {
            if (player.isOnline()) {
                apply(player);
            }
        }, null, 1L);
    }
}
