package exe.gurbaksh.manager;

import exe.gurbaksh.config.Settings;
import exe.gurbaksh.util.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

/**
 * Handles night vision state.
 *
 * <p>State is stored in the player's own persistent data container, so it survives relogs and
 * restarts without the plugin creating any files. The effect itself (level, particles, icon)
 * comes from config.yml.</p>
 */
public final class NightVisionManager {

    private final Plugin plugin;
    private final Settings settings;
    private final NamespacedKey stateKey;

    public NightVisionManager(Plugin plugin, Settings settings) {
        this.plugin = plugin;
        this.settings = settings;
        this.stateKey = new NamespacedKey(plugin, "nightvision");
    }

    /** @return true if the player has toggled night vision on. */
    public boolean isEnabled(Player player) {
        PersistentDataContainer data = player.getPersistentDataContainer();
        Byte value = data.get(stateKey, PersistentDataType.BYTE);
        return value != null && value == (byte) 1;
    }

    /** Toggles night vision and returns the new state. Must run on the player's thread. */
    public boolean toggle(Player player) {
        if (isEnabled(player)) {
            disable(player);
            return false;
        }
        enable(player);
        return true;
    }

    public void enable(Player player) {
        player.getPersistentDataContainer().set(stateKey, PersistentDataType.BYTE, (byte) 1);
        apply(player);
    }

    public void disable(Player player) {
        player.getPersistentDataContainer().remove(stateKey);
        player.removePotionEffect(PotionEffectType.NIGHT_VISION);
    }

    /** Ensures the infinite effect with the configured level is present. */
    public void apply(Player player) {
        int amplifier = settings.nightVisionAmplifier();
        PotionEffect current = player.getPotionEffect(PotionEffectType.NIGHT_VISION);
        if (current != null
                && current.getDuration() == PotionEffect.INFINITE_DURATION
                && current.getAmplifier() == amplifier) {
            return;
        }
        player.addPotionEffect(new PotionEffect(
                PotionEffectType.NIGHT_VISION,
                PotionEffect.INFINITE_DURATION,
                amplifier,
                false, // ambient
                settings.nightVisionParticles(),
                settings.nightVisionIcon()));
    }

    /** Re-applies on the next tick if the player still has it enabled (Folia-safe). */
    public void applyLater(Player player) {
        player.getScheduler().runDelayed(plugin, task -> {
            if (player.isOnline() && isEnabled(player)) {
                apply(player);
            }
        }, null, 1L);
    }

    /** Applies changed settings to everybody who has night vision on (used by /essentials reload). */
    public void refreshOnline() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            Tasks.runOnEntity(plugin, player, () -> {
                if (isEnabled(player)) {
                    apply(player);
                }
            });
        }
    }
}
