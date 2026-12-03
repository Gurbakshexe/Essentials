package exe.gurbaksh.listener;

import exe.gurbaksh.config.Settings;
import exe.gurbaksh.manager.VanishManager;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.world.GenericGameEvent;

/**
 * Stops vanished players from being noticed by the world: mobs ignore them, they do not pick up
 * items or experience (orbs do not fly towards them), they do not trigger pressure plates or tripwires, and sculk sensors
 * cannot hear them. Each protection can be switched off in config.yml.
 */
public final class VanishProtectionListener implements Listener {

    private final VanishManager vanishManager;
    private final Settings settings;

    public VanishProtectionListener(VanishManager vanishManager, Settings settings) {
        this.vanishManager = vanishManager;
        this.settings = settings;
    }

    /** Mobs never pick a vanished player as their target. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onTarget(EntityTargetEvent event) {
        if (event.getEntity() instanceof ExperienceOrb) {
            // Experience orbs are not mobs. Cancelling makes Paper keep the orb's previous target,
            // so the orb could still fly to a vanished player: clear the target instead.
            if (vanishManager.hasVanished() && settings.vanish().preventExperiencePickup()
                    && isVanishedPlayer(event.getTarget())) {
                event.setTarget(null);
            }
            return;
        }
        if (vanishManager.hasVanished() && settings.vanish().preventMobTargeting() && isVanishedPlayer(event.getTarget())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onItemPickup(EntityPickupItemEvent event) {
        if (vanishManager.hasVanished() && settings.vanish().preventItemPickup() && isVanishedPlayer(event.getEntity())) {
            event.setCancelled(true);
        }
    }

    /** Pressure plates, tripwires, turtle eggs and farmland ignore vanished players. */
    @EventHandler(priority = EventPriority.HIGH)
    public void onPhysicalInteract(PlayerInteractEvent event) {
        if (event.getAction() == Action.PHYSICAL
                && vanishManager.hasVanished()
                && settings.vanish().preventPhysicalTriggers()
                && vanishManager.isVanished(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    /** Sculk sensors, shriekers and wardens do not hear game events caused by vanished players. */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onGameEvent(GenericGameEvent event) {
        if (vanishManager.hasVanished() && settings.vanish().preventSculkVibrations()
                && isVanishedPlayer(event.getEntity())) {
            event.setCancelled(true);
        }
    }

    private boolean isVanishedPlayer(Entity entity) {
        return entity instanceof Player player && vanishManager.isVanished(player);
    }
}
