package exe.gurbaksh.util;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;

/**
 * Folia-safe task helper. On Paper everything runs on the main thread, on Folia the
 * action is executed on the region thread that owns the entity.
 */
public final class Tasks {

    private static final boolean FOLIA = detectFolia();

    private Tasks() {
    }

    private static boolean detectFolia() {
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            return true;
        } catch (ClassNotFoundException exception) {
            return false;
        }
    }

    /** True when running on Folia (several threads) instead of Paper (one main thread). */
    public static boolean isFolia() {
        return FOLIA;
    }

    public static void runOnEntity(Plugin plugin, Entity entity, Runnable action) {
        if (Bukkit.isOwnedByCurrentRegion(entity)) {
            action.run();
            return;
        }
        entity.getScheduler().run(plugin, task -> action.run(), null);
    }

    /**
     * Runs the action where world-wide state (time, weather) may be changed: on Folia that is the
     * global region thread, on Paper the main thread.
     */
    public static void runGlobal(Plugin plugin, Runnable action) {
        // isGlobalTickThread() does not exist in the 1.21.1 API this is compiled against
        if (!FOLIA && Bukkit.isPrimaryThread()) {
            action.run();
            return;
        }
        Bukkit.getGlobalRegionScheduler().run(plugin, task -> action.run());
    }
}
