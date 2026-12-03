package exe.gurbaksh.util;

import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;

/**
 * Health and hunger helpers.
 */
public final class PlayerUtil {

    private static final double DEFAULT_MAX_HEALTH = 20.0D;

    /**
     * The max health attribute was renamed from GENERIC_MAX_HEALTH to MAX_HEALTH in 1.21.3,
     * so it is resolved by name to run on every supported version.
     */
    private static final Attribute MAX_HEALTH = resolveMaxHealth();

    private PlayerUtil() {
    }

    private static Attribute resolveMaxHealth() {
        for (String fieldName : new String[]{"MAX_HEALTH", "GENERIC_MAX_HEALTH"}) {
            try {
                Object value = Attribute.class.getField(fieldName).get(null);
                if (value instanceof Attribute attribute) {
                    return attribute;
                }
            } catch (ReflectiveOperationException | LinkageError ignored) {
                // try the next name
            }
        }
        return null;
    }

    /** Restores the player to full health. Must be called on the player's thread. */
    public static void heal(Player player, boolean extinguishFire) {
        if (player.isDead()) {
            return;
        }
        double max = DEFAULT_MAX_HEALTH;
        if (MAX_HEALTH != null) {
            AttributeInstance instance = player.getAttribute(MAX_HEALTH);
            if (instance != null) {
                max = instance.getValue();
            }
        }
        player.setHealth(max);
        if (extinguishFire) {
            player.setFireTicks(0);
        }
    }

    /** Sets food level and saturation. Must be called on the player's thread. */
    public static void feed(Player player, int foodLevel, float saturation) {
        player.setFoodLevel(foodLevel);
        player.setSaturation(saturation);
        player.setExhaustion(0.0F);
    }
}
