package exe.gurbaksh.listener;

import exe.gurbaksh.config.Settings;
import exe.gurbaksh.util.ChatPlaceholders;
import exe.gurbaksh.util.TextUtil;
import io.papermc.paper.chat.ChatRenderer;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

/**
 * Applies config.yml "chat-format" to public chat. An empty format leaves chat untouched.
 * %chat% is the message, every other placeholder is resolved for the sender (see {@link ChatPlaceholders}).
 */
public final class ChatFormatListener implements Listener {

    private static final String CHAT = "%chat%";

    private final Settings settings;

    public ChatFormatListener(Settings settings) {
        this.settings = settings;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        String format = settings.chatFormat();
        if (format.isBlank()) {
            return;
        }
        // resolved once per message, before the player's own text is inserted, so the message is never parsed
        Component template = TextUtil.colorize(ChatPlaceholders.apply(event.getPlayer(), format));
        event.renderer(ChatRenderer.viewerUnaware((source, name, message) ->
                template.replaceText(builder -> builder.matchLiteral(CHAT).replacement(message))));
    }
}
