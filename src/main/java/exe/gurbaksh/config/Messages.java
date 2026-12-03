package exe.gurbaksh.config;

import exe.gurbaksh.util.TextUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Loads messages.yml and sends messages to players.
 *
 * <p>The bundled messages.yml acts as the fallback, so a missing key in the server's copy
 * never breaks anything. Messages without placeholders are parsed once per reload.
 * Economy messages have their own prefix ({@code economy.prefix}).</p>
 */
public final class Messages {

    private static final String FILE_NAME = "messages.yml";

    private final Plugin plugin;
    private volatile Snapshot snapshot = Snapshot.EMPTY;

    public Messages(Plugin plugin) {
        this.plugin = plugin;
        reload();
    }

    /** Re-reads messages.yml from disk. */
    public void reload() {
        File file = new File(plugin.getDataFolder(), FILE_NAME);
        if (!file.exists()) {
            plugin.saveResource(FILE_NAME, false);
        }

        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        YamlConfiguration bundled = loadBundled();
        if (bundled != null) {
            config.setDefaults(bundled);
        }

        String prefix = prefix(config.getBoolean("prefix.enabled", true), config.getString("prefix.text"));
        String economyPrefix = prefix(config.getBoolean("economy.prefix-enabled", true), config.getString("economy.prefix"));

        Map<Message, String> templates = new EnumMap<>(Message.class);
        Map<Message, String> prefixes = new EnumMap<>(Message.class);
        Map<Message, Component> plain = new EnumMap<>(Message.class);
        Map<Message, Component> prefixed = new EnumMap<>(Message.class);
        for (Message message : Message.values()) {
            String text = config.getString(message.path());
            if (text == null) {
                plugin.getLogger().warning("messages.yml has no '" + message.path() + "' entry, the message is disabled.");
                text = "";
            }
            String messagePrefix = message.isEconomy() ? economyPrefix : prefix;
            templates.put(message, text);
            prefixes.put(message, messagePrefix);
            if (!text.isEmpty()) {
                plain.put(message, TextUtil.colorize(text));
                prefixed.put(message, TextUtil.colorize(messagePrefix + text));
            }
        }
        this.snapshot = new Snapshot(config, templates, prefixes, plain, prefixed);
    }

    private static String prefix(boolean enabled, String text) {
        return enabled && text != null ? text : "";
    }

    /**
     * Sends a message (with the prefix when enabled). Empty messages are not sent.
     *
     * @param replacements pairs of placeholder and value, for example {@code "%player%", name}
     */
    public void send(CommandSender receiver, Message message, String... replacements) {
        Snapshot current = snapshot;
        String template = current.templates.get(message);
        if (template == null || template.isEmpty()) {
            return;
        }
        if (replacements.length == 0) {
            receiver.sendMessage(current.prefixed.get(message));
        } else {
            receiver.sendMessage(TextUtil.colorize(current.prefixes.get(message) + apply(template, replacements)));
        }
    }

    /** The message as a component without the prefix (menu titles, screen titles, action bar). */
    public Component component(Message message, String... replacements) {
        Snapshot current = snapshot;
        String template = current.templates.get(message);
        if (template == null || template.isEmpty()) {
            return Component.empty();
        }
        if (replacements.length == 0) {
            return current.plain.get(message);
        }
        return TextUtil.colorize(apply(template, replacements));
    }

    /** False when the message is empty in messages.yml (empty messages are never sent). */
    public boolean isEnabled(Message message) {
        String template = snapshot.templates.get(message);
        return template != null && !template.isEmpty();
    }

    /**
     * Shows a message to a player in chat, on the action bar, as a title or as a subtitle.
     * Chat gets the prefix (when enabled), the other places never do. Must run on the player's thread.
     *
     * @param times fade in, stay and fade out of the title and subtitle (ignored for chat and action bar)
     */
    public void show(Player receiver, Message message, DisplayMode mode, Title.Times times, String... replacements) {
        if (!isEnabled(message)) {
            return;
        }
        switch (mode) {
            case CHAT -> send(receiver, message, replacements);
            case ACTION_BAR -> receiver.sendActionBar(component(message, replacements));
            case TITLE -> receiver.showTitle(Title.title(component(message, replacements), Component.empty(), times));
            case SUBTITLE -> receiver.showTitle(Title.title(Component.empty(), component(message, replacements), times));
        }
    }

    /** Title timing from ticks (20 ticks = 1 second). */
    public static Title.Times times(int fadeInTicks, int stayTicks, int fadeOutTicks) {
        return Title.Times.times(Duration.ofMillis(fadeInTicks * 50L), Duration.ofMillis(stayTicks * 50L),
                Duration.ofMillis(fadeOutTicks * 50L));
    }

    /** A free-form text from messages.yml (used for menu item names), empty when missing. */
    public String text(String path, String... replacements) {
        String text = snapshot.config.getString(path, "");
        return replacements.length == 0 ? text : apply(text, replacements);
    }

    /** A list of texts from messages.yml (used for menu item lore). */
    public List<String> texts(String path, String... replacements) {
        List<String> lines = snapshot.config.getStringList(path);
        if (replacements.length == 0) {
            return lines;
        }
        return lines.stream().map(line -> apply(line, replacements)).toList();
    }

    private static String apply(String template, String[] replacements) {
        if (replacements.length % 2 != 0) {
            throw new IllegalArgumentException("Replacements must be placeholder/value pairs");
        }
        String result = template;
        for (int i = 0; i < replacements.length; i += 2) {
            result = result.replace(replacements[i], replacements[i + 1]);
            if (replacements[i].equals("%player%")) {
                // the old spelling keeps working in messages.yml files written by earlier versions
                result = result.replace("%player_name%", replacements[i + 1]);
            }
        }
        return result;
    }

    private YamlConfiguration loadBundled() {
        InputStream stream = plugin.getResource(FILE_NAME);
        if (stream == null) {
            return null;
        }
        try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return YamlConfiguration.loadConfiguration(reader);
        } catch (IOException exception) {
            return null;
        }
    }

    private record Snapshot(YamlConfiguration config,
                            Map<Message, String> templates,
                            Map<Message, String> prefixes,
                            Map<Message, Component> plain,
                            Map<Message, Component> prefixed) {

        static final Snapshot EMPTY = new Snapshot(new YamlConfiguration(), new EnumMap<>(Message.class),
                new EnumMap<>(Message.class), new EnumMap<>(Message.class), new EnumMap<>(Message.class));
    }
}
