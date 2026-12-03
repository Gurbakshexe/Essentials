package exe.gurbaksh.listener;

import com.destroystokyo.paper.event.server.AsyncTabCompleteEvent;
import exe.gurbaksh.config.Settings;
import exe.gurbaksh.manager.VanishManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.server.TabCompleteEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Removes vanished players from tab completion for players who cannot see them
 * (both the synchronous and the asynchronous Paper tab complete events).
 */
public final class VanishTabListener implements Listener {

    private final VanishManager vanishManager;
    private final Settings settings;

    public VanishTabListener(VanishManager vanishManager, Settings settings) {
        this.vanishManager = vanishManager;
        this.settings = settings;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onTabComplete(TabCompleteEvent event) {
        Set<String> hidden = hiddenNamesFor(event.getSender());
        if (hidden.isEmpty()) {
            return;
        }
        List<String> completions = event.getCompletions();
        List<String> visible = new ArrayList<>(completions.size());
        for (String completion : completions) {
            if (!hidden.contains(completion.toLowerCase(Locale.ROOT))) {
                visible.add(completion);
            }
        }
        if (visible.size() != completions.size()) {
            event.setCompletions(visible);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onAsyncTabComplete(AsyncTabCompleteEvent event) {
        Set<String> hidden = hiddenNamesFor(event.getSender());
        if (hidden.isEmpty()) {
            return;
        }
        List<AsyncTabCompleteEvent.Completion> completions = event.completions();
        List<AsyncTabCompleteEvent.Completion> visible = new ArrayList<>(completions.size());
        for (AsyncTabCompleteEvent.Completion completion : completions) {
            if (!hidden.contains(completion.suggestion().toLowerCase(Locale.ROOT))) {
                visible.add(completion);
            }
        }
        if (visible.size() != completions.size()) {
            event.completions(visible);
        }
    }

    /** Lower-case names the sender must not see, empty when nothing has to be filtered. */
    private Set<String> hiddenNamesFor(Object sender) {
        if (!settings.vanish().hideTabComplete()
                || !vanishManager.hasVanished()
                || !(sender instanceof Player viewer)
                || vanishManager.canSeeVanished(viewer)) {
            return Set.of();
        }
        return vanishManager.vanishedNames();
    }
}
