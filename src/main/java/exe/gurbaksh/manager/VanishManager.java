package exe.gurbaksh.manager;

import exe.gurbaksh.config.Settings;
import exe.gurbaksh.util.CommandUtil;
import exe.gurbaksh.util.Permissions;
import exe.gurbaksh.util.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Keeps track of vanished players and applies the visibility rules.
 *
 * <p>When enabled in config.yml, vanish is stored on the player (persistent data container),
 * so it survives relogs and restarts. Players holding {@link Permissions#VANISH} (and operators)
 * can see vanished players, everybody else cannot see them at all.</p>
 */
public final class VanishManager {

    private final Plugin plugin;
    private final Settings settings;
    private final NamespacedKey vanishKey;
    private final Set<UUID> vanished = ConcurrentHashMap.newKeySet();
    /** Exact size of {@link #vanished}; reading it is far cheaper than ConcurrentHashMap.isEmpty(). */
    private final AtomicInteger vanishedCount = new AtomicInteger();

    public VanishManager(Plugin plugin, Settings settings) {
        this.plugin = plugin;
        this.settings = settings;
        this.vanishKey = new NamespacedKey(plugin, "vanished");
    }

    public boolean isVanished(Player player) {
        return vanished.contains(player.getUniqueId());
    }

    /** True if the viewer is allowed to see vanished players. */
    public boolean canSeeVanished(Player viewer) {
        return CommandUtil.has(viewer, Permissions.VANISH);
    }

    /** True if anybody is vanished (cheap check used by hot paths). */
    public boolean hasVanished() {
        return vanishedCount.get() > 0;
    }

    /** Ids of all vanished online players (a copy, safe to use from any thread). */
    public Set<UUID> vanishedIds() {
        return Set.copyOf(vanished);
    }

    /** Lower-case names of all vanished online players. */
    public Set<String> vanishedNames() {
        Set<String> names = new HashSet<>();
        for (UUID id : vanished) {
            Player player = Bukkit.getPlayer(id);
            if (player != null) {
                names.add(player.getName().toLowerCase(Locale.ROOT));
            }
        }
        return names;
    }

    private void markVanished(UUID id) {
        if (vanished.add(id)) {
            vanishedCount.incrementAndGet();
        }
    }

    private void unmarkVanished(UUID id) {
        if (vanished.remove(id)) {
            vanishedCount.decrementAndGet();
        }
    }

    /** Vanishes or reveals the player. Must be called on the player's thread. */
    public void setVanished(Player player, boolean vanish) {
        PersistentDataContainer data = player.getPersistentDataContainer();
        if (vanish) {
            markVanished(player.getUniqueId());
            if (settings.vanish().persist()) {
                data.set(vanishKey, PersistentDataType.BYTE, (byte) 1);
            }
        } else {
            unmarkVanished(player.getUniqueId());
            data.remove(vanishKey);
        }
        updateViewers(player);
    }

    /** Restores a player's saved vanish state and hides everyone who is vanished from them. */
    public void handleJoin(Player player) {
        boolean allowed = canSeeVanished(player);
        PersistentDataContainer data = player.getPersistentDataContainer();
        if (data.has(vanishKey, PersistentDataType.BYTE)) {
            if (allowed && settings.vanish().persist()) {
                markVanished(player.getUniqueId());
            } else {
                // persistence is off, or the permission was removed while vanished
                data.remove(vanishKey);
            }
        }

        if (!allowed) {
            for (UUID id : vanished) {
                Player other = Bukkit.getPlayer(id);
                if (other != null && !other.getUniqueId().equals(player.getUniqueId())) {
                    player.hidePlayer(plugin, other);
                }
            }
        }

        if (isVanished(player)) {
            updateViewers(player);
        } else {
            // hidePlayer is remembered by UUID, so a player who left vanished and comes back visible
            // (persistence off, permission removed) would otherwise stay hidden from everybody
            for (Player viewer : Bukkit.getOnlinePlayers()) {
                if (viewer.getUniqueId().equals(player.getUniqueId())) {
                    continue;
                }
                Tasks.runOnEntity(plugin, viewer, () -> {
                    if (!isVanished(player) && !viewer.canSee(player)) {
                        viewer.showPlayer(plugin, player);
                    }
                });
            }
        }
    }

    /** Forgets the runtime state of a leaving player (the saved state stays on the player). */
    public void handleQuit(Player player) {
        unmarkVanished(player.getUniqueId());
    }

    /** Re-applies saved state to everybody already online (used when the plugin is enabled at runtime). */
    public void restoreOnlinePlayers() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            Tasks.runOnEntity(plugin, player, () -> handleJoin(player));
        }
    }

    /**
     * Applies the visibility rules again to everybody (after /essentials reload, for example when a
     * permission changed). Safe to call from any thread.
     */
    public void refreshAll() {
        for (UUID id : vanished) {
            Player player = Bukkit.getPlayer(id);
            if (player != null) {
                updateViewers(player);
            }
        }
    }

    /** Shows or hides the target for every other online player. */
    private void updateViewers(Player target) {
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            if (viewer.getUniqueId().equals(target.getUniqueId())) {
                continue;
            }
            // evaluated on the viewer's own thread so that Folia region rules are respected
            Tasks.runOnEntity(plugin, viewer, () -> {
                if (isVanished(target) && !canSeeVanished(viewer)) {
                    viewer.hidePlayer(plugin, target);
                } else {
                    viewer.showPlayer(plugin, target);
                }
            });
        }
    }
}
