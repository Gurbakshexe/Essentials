package exe.gurbaksh.listener;

import exe.gurbaksh.config.Message;
import exe.gurbaksh.config.Messages;
import exe.gurbaksh.config.Settings;
import exe.gurbaksh.config.WelcomeSettings;
import exe.gurbaksh.manager.VanishManager;
import exe.gurbaksh.util.Tasks;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.Plugin;

/**
 * Replaces the vanilla "player joined the game" message with the welcome message from messages.yml,
 * shown in chat, on the action bar, as a title or as a subtitle (config.yml: welcome).
 *
 * <p>Runs after the other join handlers so it has the last word over the vanilla message.
 * A vanished player whose join is hidden gets no welcome message at all.</p>
 */
public final class WelcomeListener implements Listener {

    private final Plugin plugin;
    private final Settings settings;
    private final Messages messages;
    private final VanishManager vanishManager;

    public WelcomeListener(Plugin plugin, Settings settings, Messages messages, VanishManager vanishManager) {
        this.plugin = plugin;
        this.settings = settings;
        this.messages = messages;
        this.vanishManager = vanishManager;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onJoin(PlayerJoinEvent event) {
        WelcomeSettings welcome = settings.welcome();
        if (!welcome.enabled()) {
            return;
        }
        Player player = event.getPlayer();
        if (settings.vanish().hideJoinQuit() && vanishManager.isVanished(player)) {
            // the join of a vanished player is a secret (the vanilla message was already removed)
            return;
        }
        if (welcome.replaceVanilla()) {
            event.joinMessage(null);
        }

        Message message = !player.hasPlayedBefore() && messages.isEnabled(Message.WELCOME_FIRST_JOIN)
                ? Message.WELCOME_FIRST_JOIN : Message.WELCOME;
        if (!messages.isEnabled(message)) {
            return;
        }

        if (welcome.delayTicks() <= 0) {
            deliver(player, message);
        } else {
            player.getScheduler().runDelayed(plugin, task -> deliver(player, message), null, welcome.delayTicks());
        }
    }

    private void deliver(Player joined, Message message) {
        if (!joined.isOnline()) {
            return;
        }
        WelcomeSettings welcome = settings.welcome();
        Title.Times times = Messages.times(welcome.fadeInTicks(), welcome.stayTicks(), welcome.fadeOutTicks());
        String[] replacements = {
                "%player%", joined.getName(),
                "%online%", String.valueOf(Math.max(0, Bukkit.getOnlinePlayers().size() - vanishManager.vanishedIds().size())),
                "%max%", String.valueOf(Bukkit.getMaxPlayers())};

        if (welcome.audience() == WelcomeSettings.Audience.PLAYER) {
            messages.show(joined, message, welcome.display(), times, replacements);
            return;
        }
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            // each viewer is served on their own thread (Folia)
            Tasks.runOnEntity(plugin, viewer, () -> messages.show(viewer, message, welcome.display(), times, replacements));
        }
    }
}
