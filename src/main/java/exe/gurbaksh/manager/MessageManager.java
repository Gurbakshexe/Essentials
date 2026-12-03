package exe.gurbaksh.manager;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Remembers who has switched private messages off (/messagetoggle). The switch is saved on the player
 * (persistent data container) and mirrored in a thread-safe set, so /msg can check it from any region thread.
 */
public final class MessageManager {

    private final NamespacedKey key;
    private final Set<UUID> disabled = ConcurrentHashMap.newKeySet();

    public MessageManager(Plugin plugin) {
        this.key = new NamespacedKey(plugin, "msgtoggle");
    }

    public boolean isDisabled(UUID playerId) {
        return disabled.contains(playerId);
    }

    /** Flips the switch and returns true when private messages are now OFF. Must run on the player's thread. */
    public boolean toggle(Player player) {
        PersistentDataContainer data = player.getPersistentDataContainer();
        if (disabled.remove(player.getUniqueId())) {
            data.remove(key);
            return false;
        }
        disabled.add(player.getUniqueId());
        data.set(key, PersistentDataType.BYTE, (byte) 1);
        return true;
    }

    /** Loads the saved switch of a joining player. Must run on the player's thread. */
    public void handleJoin(Player player) {
        if (player.getPersistentDataContainer().has(key, PersistentDataType.BYTE)) {
            disabled.add(player.getUniqueId());
        }
    }

    public void handleQuit(UUID playerId) {
        disabled.remove(playerId);
    }
}
