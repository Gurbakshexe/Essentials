package exe.gurbaksh.manager;

import exe.gurbaksh.config.Message;
import exe.gurbaksh.config.Messages;
import exe.gurbaksh.config.Settings;
import exe.gurbaksh.util.CommandUtil;
import exe.gurbaksh.util.Permissions;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Per-player, per-command cooldowns (thread-safe for Folia). The length of each cooldown
 * comes from config.yml. Operators and players with {@link Permissions#COOLDOWN_BYPASS}
 * never get a cooldown.
 */
public final class CooldownManager {

    private final Settings settings;
    private final Messages messages;
    private final Map<UUID, Map<String, Long>> expiries = new ConcurrentHashMap<>();

    public CooldownManager(Settings settings, Messages messages) {
        this.settings = settings;
        this.messages = messages;
    }

    public boolean hasBypass(Player player) {
        return CommandUtil.has(player, Permissions.COOLDOWN_BYPASS);
    }

    /**
     * Checks the cooldown and tells the player how long is left when it is still running.
     *
     * @return true if the command must be blocked
     */
    public boolean isBlocked(Player player, String key) {
        // cheapest checks first: most commands have no cooldown at all
        if (settings.cooldownMillis(key) <= 0 || hasBypass(player)) {
            return false;
        }
        Long expiry = expiryOf(player.getUniqueId(), key);
        long now = System.currentTimeMillis();
        if (expiry == null || expiry <= now) {
            return false;
        }
        long secondsLeft = (expiry - now + 999L) / 1000L;
        messages.send(player, Message.COOLDOWN, "%time%", String.valueOf(secondsLeft));
        return true;
    }

    /** Starts the cooldown from config.yml (does nothing when it is 0 or the player bypasses cooldowns). */
    public void start(Player player, String key) {
        long millis = settings.cooldownMillis(key);
        if (millis > 0 && !hasBypass(player)) {
            startCooldown(player.getUniqueId(), key, millis);
        }
    }

    public boolean isOnCooldown(UUID playerId, String key) {
        Long expiry = expiryOf(playerId, key);
        return expiry != null && expiry > System.currentTimeMillis();
    }

    public void startCooldown(UUID playerId, String key, long millis) {
        expiries.computeIfAbsent(playerId, id -> new ConcurrentHashMap<>())
                .put(key, System.currentTimeMillis() + millis);
    }

    /** Drops finished cooldowns of a leaving player (running ones stay so relogging does not skip them). */
    public void cleanup(UUID playerId) {
        Map<String, Long> playerExpiries = expiries.get(playerId);
        if (playerExpiries == null) {
            return;
        }
        long now = System.currentTimeMillis();
        playerExpiries.values().removeIf(expiry -> expiry <= now);
        if (playerExpiries.isEmpty()) {
            expiries.remove(playerId, playerExpiries);
        }
    }

    public void clear() {
        expiries.clear();
    }

    private Long expiryOf(UUID playerId, String key) {
        Map<String, Long> playerExpiries = expiries.get(playerId);
        return playerExpiries == null ? null : playerExpiries.get(key);
    }
}
