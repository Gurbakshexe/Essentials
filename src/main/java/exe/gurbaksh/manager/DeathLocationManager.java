package exe.gurbaksh.manager;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Remembers the last death location of every player (in memory, thread-safe for Folia).
 */
public final class DeathLocationManager {

    private final Map<UUID, DeathPoint> deathPoints = new ConcurrentHashMap<>();

    public void set(UUID playerId, Location location) {
        World world = location.getWorld();
        if (world == null) {
            return;
        }
        deathPoints.put(playerId, new DeathPoint(
                world.getUID(), location.getX(), location.getY(), location.getZ(),
                location.getYaw(), location.getPitch()));
    }

    /** The last death location, or empty if there is none or its world is no longer loaded. */
    public Optional<Location> get(UUID playerId) {
        DeathPoint point = deathPoints.get(playerId);
        if (point == null) {
            return Optional.empty();
        }
        World world = Bukkit.getWorld(point.worldId());
        if (world == null) {
            return Optional.empty();
        }
        return Optional.of(new Location(world, point.x(), point.y(), point.z(), point.yaw(), point.pitch()));
    }

    public void clear() {
        deathPoints.clear();
    }

    private record DeathPoint(UUID worldId, double x, double y, double z, float yaw, float pitch) {
    }
}
