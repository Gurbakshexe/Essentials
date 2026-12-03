package exe.gurbaksh.command.base;

import exe.gurbaksh.config.Messages;
import exe.gurbaksh.config.Settings;
import exe.gurbaksh.manager.CooldownManager;
import org.bukkit.plugin.Plugin;

/**
 * The services every command needs, bundled so command constructors stay short.
 */
public record CommandContext(Plugin plugin, Settings settings, Messages messages, CooldownManager cooldowns) {
}
