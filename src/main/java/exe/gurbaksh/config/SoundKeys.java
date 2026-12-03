package exe.gurbaksh.config;

import net.kyori.adventure.key.InvalidKeyException;
import net.kyori.adventure.key.Key;
import org.bukkit.Keyed;
import org.bukkit.Registry;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Turns the sound names written in config.yml into sound keys.
 *
 * <p>Accepted spellings: {@code block.note_block.pling}, {@code minecraft:block.note_block.pling}
 * and the enum style {@code BLOCK_NOTE_BLOCK_PLING}. The enum style is matched against the
 * server's sound registry, so it keeps working even though the Bukkit Sound type changed.</p>
 */
final class SoundKeys {

    private static volatile Map<String, Key> registry;

    private SoundKeys() {
    }

    /** @return the key, or null when the name is not a sound of this server */
    static Key resolve(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        String text = name.trim().toLowerCase(Locale.ROOT);
        try {
            if (text.indexOf(':') >= 0 || text.indexOf('.') >= 0) {
                return Key.key(text.indexOf(':') >= 0 ? text : "minecraft:" + text);
            }
        } catch (InvalidKeyException exception) {
            return null;
        }
        return registry().get(normalize(text));
    }

    private static String normalize(String text) {
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = Character.toLowerCase(text.charAt(i));
            if (Character.isLetterOrDigit(c)) {
                out.append(c);
            }
        }
        return out.toString();
    }

    private static Map<String, Key> registry() {
        Map<String, Key> current = registry;
        if (current == null) {
            current = load();
            registry = current;
        }
        return current;
    }

    private static Map<String, Key> load() {
        Map<String, Key> map = new HashMap<>();
        try {
            // read through the stable Keyed interface so this works whether Sound is an enum or an interface
            for (Object entry : Registry.SOUNDS) {
                if (entry instanceof Keyed keyed) {
                    String key = keyed.getKey().toString();
                    map.put(normalize(keyed.getKey().getKey()), Key.key(key));
                }
            }
        } catch (RuntimeException | LinkageError ignored) {
            // an empty registry only means enum-style names cannot be resolved
        }
        return map;
    }
}
