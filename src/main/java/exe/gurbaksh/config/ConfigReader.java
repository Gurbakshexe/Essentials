package exe.gurbaksh.config;

import net.kyori.adventure.key.Key;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.List;
import java.util.logging.Logger;

/**
 * Reads and validates config.yml values. An invalid value is replaced by the nearest valid
 * (or the default) one and reported once in the console.
 */
public final class ConfigReader {

    private final FileConfiguration config;
    private final Logger logger;

    public ConfigReader(FileConfiguration config, Logger logger) {
        this.config = config;
        this.logger = logger;
    }

    public boolean bool(String path, boolean def) {
        return config.getBoolean(path, def);
    }

    public String string(String path, String def) {
        String value = config.getString(path, def);
        return value == null ? def : value;
    }

    public List<String> strings(String path) {
        return config.getStringList(path);
    }

    public boolean has(String path) {
        return config.contains(path);
    }

    public int integer(String path, int def, int min, int max) {
        int value = config.getInt(path, def);
        if (value < min || value > max) {
            warn(path, value, min + " to " + max);
            return Math.max(min, Math.min(max, value));
        }
        return value;
    }

    public long longValue(String path, long def, long min, long max) {
        long value = config.getLong(path, def);
        if (value < min || value > max) {
            warn(path, value, min + " to " + max);
            return Math.max(min, Math.min(max, value));
        }
        return value;
    }

    public double decimal(String path, double def, double min, double max) {
        double value = config.getDouble(path, def);
        if (Double.isNaN(value) || value < min || value > max) {
            warn(path, value, min + " to " + max);
            return Double.isNaN(value) ? def : Math.max(min, Math.min(max, value));
        }
        return value;
    }

    /** An item material; air is only accepted when {@code allowAir} is true. */
    public Material material(String path, Material def, boolean allowAir) {
        String name = config.getString(path, def.name());
        Material material = name == null ? null : Material.matchMaterial(name.trim());
        boolean valid = material != null && (material.isAir() ? allowAir : material.isItem());
        if (!valid) {
            logger.warning("config.yml: '" + path + "' is not a valid item (" + name + "), using " + def.name() + ".");
            return def;
        }
        return material;
    }

    /** Reads an enum value (case-insensitive, '-' and ' ' count as '_'); the default is used when it is unknown. */
    public <E extends Enum<E>> E enumValue(String path, Class<E> type, E def) {
        String text = config.getString(path, def.name());
        if (text != null) {
            String normalized = text.trim().toUpperCase(java.util.Locale.ROOT).replace('-', '_').replace(' ', '_');
            for (E constant : type.getEnumConstants()) {
                if (constant.name().equals(normalized)) {
                    return constant;
                }
            }
        }
        logger.warning("config.yml: '" + path + "' is '" + text + "' which is not valid. Using " + def.name() + ".");
        return def;
    }

    public DisplayMode displayMode(String path, DisplayMode def) {
        String text = config.getString(path, def.name());
        DisplayMode mode = DisplayMode.parse(text);
        if (mode == null) {
            logger.warning("config.yml: '" + path + "' is '" + text + "' but must be Chat, ActionBar, Title or Subtitle. Using "
                    + def.name() + ".");
            return def;
        }
        return mode;
    }

    /**
     * Reads a sound section ({@code enabled}, {@code sound}, {@code volume}, {@code pitch}).
     *
     * @return the sound, or null when it is switched off or its name is unknown
     */
    public SoundSpec sound(String path, String defName) {
        if (!config.getBoolean(path + ".enabled", true)) {
            return null;
        }
        String name = config.getString(path + ".sound", defName);
        Key key = SoundKeys.resolve(name);
        if (key == null) {
            logger.warning("config.yml: '" + path + ".sound' is '" + name + "' which is not a sound on this server. The sound is disabled.");
            return null;
        }
        float volume = (float) decimal(path + ".volume", 1.0D, 0.0D, 10.0D);
        float pitch = (float) decimal(path + ".pitch", 1.0D, 0.5D, 2.0D);
        return new SoundSpec(key, volume, pitch);
    }

    private void warn(String path, Object value, String allowed) {
        logger.warning("config.yml: '" + path + "' is " + value + " but must be " + allowed
                + ". The nearest allowed value is used.");
    }
}
