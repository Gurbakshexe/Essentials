package exe.gurbaksh.listener;

import exe.gurbaksh.manager.NightVisionManager;
import exe.gurbaksh.util.CommandUtil;
import exe.gurbaksh.util.Permissions;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.potion.PotionEffectType;

/** Keeps night vision persistent across joins, respawns, totems, milk, /effect clear, etc. */
public final class NightVisionListener implements Listener {

    private final NightVisionManager manager;

    public NightVisionListener(NightVisionManager manager) {
        this.manager = manager;
    }

    /** Restores the effect when a player who left with night vision on joins again. */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (!manager.isEnabled(player)) {
            return;
        }
        if (!CommandUtil.has(player, Permissions.NIGHT_VISION)) {
            // permission was removed while it was on, so the player must not keep it forever
            manager.disable(player);
            return;
        }
        manager.apply(player);
        manager.applyLater(player);
    }

    /** Death clears all effects, so restore after respawn. */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        if (manager.isEnabled(player)) {
            manager.applyLater(player);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onWorldChange(PlayerChangedWorldEvent event) {
        Player player = event.getPlayer();
        if (manager.isEnabled(player)) {
            manager.applyLater(player);
        }
    }

    /**
     * Blocks anything other than this plugin (and death) from removing or replacing
     * the night vision effect: totem pops, milk, /effect clear, other potions, etc.
     */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPotionEffect(EntityPotionEffectEvent event) {
        EntityPotionEffectEvent.Cause cause = event.getCause();
        if (cause == EntityPotionEffectEvent.Cause.PLUGIN || cause == EntityPotionEffectEvent.Cause.DEATH) {
            return;
        }

        // this event fires for every entity, so exit on the cheap checks before touching player data
        PotionEffectType type = event.getModifiedType();
        boolean touchesNightVision = type == PotionEffectType.NIGHT_VISION;
        boolean bulkClear = type == null && event.getAction() == EntityPotionEffectEvent.Action.CLEARED;
        if (!touchesNightVision && !bulkClear) {
            return;
        }
        if (!(event.getEntity() instanceof Player player) || !manager.isEnabled(player)) {
            return;
        }

        if (touchesNightVision) {
            event.setCancelled(true);
        } else {
            // a bulk clear did not report a type, so verify next tick
            manager.applyLater(player);
        }
    }
}
