package exe.gurbaksh.listener;

import exe.gurbaksh.config.Message;
import exe.gurbaksh.config.Messages;
import exe.gurbaksh.config.Settings;
import exe.gurbaksh.config.VanishSettings;
import exe.gurbaksh.manager.VanishManager;
import exe.gurbaksh.util.PlayerNames;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Keeps vanished players out of commands: the vanilla /list does not show them, and commands
 * that need an online target (/msg, /tp ...) answer "player not found" when the target is vanished.
 */
public final class VanishCommandListener implements Listener {

    private final VanishManager vanishManager;
    private final Settings settings;
    private final Messages messages;

    public VanishCommandListener(VanishManager vanishManager, Settings settings, Messages messages) {
        this.vanishManager = vanishManager;
        this.settings = settings;
        this.messages = messages;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (!vanishManager.hasVanished() || vanishManager.canSeeVanished(player)) {
            return;
        }

        String[] parts = event.getMessage().trim().split("\\s+");
        String command = parts[0].startsWith("/") ? parts[0].substring(1) : parts[0];
        int colon = command.lastIndexOf(':');
        if (colon >= 0) {
            command = command.substring(colon + 1);
        }
        command = command.toLowerCase(Locale.ROOT);

        VanishSettings vanish = settings.vanish();
        if (vanish.hideFromListCommand() && command.equals("list")) {
            event.setCancelled(true);
            sendVisiblePlayerList(player);
            return;
        }

        if (vanish.blockTargetedCommands() && vanish.targetedCommands().contains(command) && parts.length > 1) {
            Set<String> hidden = vanishManager.vanishedNames();
            for (int i = 1; i < parts.length; i++) {
                String typed = parts[i].toLowerCase(Locale.ROOT);
                String bedrock = PlayerNames.withBedrockPrefix(typed);
                if (hidden.contains(typed) || (bedrock != null && hidden.contains(bedrock))) {
                    event.setCancelled(true);
                    messages.send(player, Message.PLAYER_NOT_FOUND);
                    return;
                }
            }
        }
    }

    private void sendVisiblePlayerList(Player viewer) {
        List<String> names = new ArrayList<>();
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (viewer.canSee(online)) {
                names.add(online.getName());
            }
        }
        names.sort(String.CASE_INSENSITIVE_ORDER);
        messages.send(viewer, Message.VANISH_LIST,
                "%online%", String.valueOf(names.size()),
                "%max%", String.valueOf(Bukkit.getMaxPlayers()),
                "%players%", String.join(", ", names));
    }
}
