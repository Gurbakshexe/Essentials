package exe.gurbaksh.manager;

import exe.gurbaksh.config.DisplayMode;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.config.Messages;
import exe.gurbaksh.config.Settings;
import exe.gurbaksh.config.SoundSpec;
import exe.gurbaksh.config.TeleportProfile;
import exe.gurbaksh.config.TeleportSettings;
import exe.gurbaksh.util.Tasks;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Teleports players with the countdown used by /spawn and /warp.
 *
 * <p>Every second of the countdown shows the message (chat, action bar, title or subtitle,
 * chosen in config.yml) and plays the countdown sound. The countdown runs on the player's own
 * scheduler, so it is safe on Folia. Moving or taking damage cancels it (configurable).</p>
 */
public final class TeleportService {

    /** The two teleports that have a countdown, with the messages that belong to them. */
    public enum Kind {
        SPAWN(Message.SPAWN_TELEPORTING, Message.SPAWN_TELEPORTED),
        WARP(Message.WARP_TELEPORTING, Message.WARP_TELEPORTED);

        private final Message countdownMessage;
        private final Message arrivedMessage;

        Kind(Message countdownMessage, Message arrivedMessage) {
            this.countdownMessage = countdownMessage;
            this.arrivedMessage = arrivedMessage;
        }
    }

    /** Placeholder of the countdown message that holds the seconds left. */
    public static final String TIMER_PLACEHOLDER = "%timer%";
    /** Older spelling of the placeholder, still accepted so existing messages.yml files keep working. */
    private static final String LEGACY_TIMER_PLACEHOLDER = "%cooldowntimerhere%";

    private final Plugin plugin;
    private final Settings settings;
    private final Messages messages;
    private final CooldownManager cooldowns;
    private final Map<UUID, Pending> pending = new ConcurrentHashMap<>();
    /** Exact size of {@link #pending}; PlayerMoveEvent reads it instead of ConcurrentHashMap.isEmpty(). */
    private final AtomicInteger pendingCount = new AtomicInteger();

    public TeleportService(Plugin plugin, Settings settings, Messages messages, CooldownManager cooldowns) {
        this.plugin = plugin;
        this.settings = settings;
        this.messages = messages;
        this.cooldowns = cooldowns;
    }

    /** True while the player is waiting for a teleport (cheap check for hot event handlers). */
    public boolean hasPending() {
        return pendingCount.get() > 0;
    }

    private void track(UUID id, Pending state) {
        if (pending.put(id, state) == null) {
            pendingCount.incrementAndGet();
        }
    }

    private Pending untrack(UUID id) {
        Pending removed = pending.remove(id);
        if (removed != null) {
            pendingCount.decrementAndGet();
        }
        return removed;
    }

    private void untrack(UUID id, Pending state) {
        if (pending.remove(id, state)) {
            pendingCount.decrementAndGet();
        }
    }

    public boolean isPending(UUID playerId) {
        return pending.containsKey(playerId);
    }

    /**
     * Starts a teleport. Must be called on the player's thread.
     *
     * @param extra placeholder/value pairs for the messages (for example {@code "%warp%", name})
     * @return false if the teleport was refused (another one is already running)
     */
    public boolean begin(Player player, Kind kind, Location destination, String... extra) {
        if (pending.containsKey(player.getUniqueId())) {
            messages.send(player, Message.TELEPORT_ALREADY_PENDING);
            return false;
        }

        TeleportSettings teleport = settings.teleport();
        TeleportProfile profile = profile(teleport, kind);
        boolean skipDelay = teleport.bypassDelay() && cooldowns.hasBypass(player);
        if (profile.delaySeconds() <= 0 || skipDelay) {
            teleportNow(player, kind, profile, destination, extra);
            return true;
        }

        Pending state = new Pending(kind, destination, extra, profile.delaySeconds(), player.getLocation());
        track(player.getUniqueId(), state);
        showCountdown(player, kind, profile, state.remaining, extra);

        ScheduledTask task = player.getScheduler().runAtFixedRate(plugin,
                scheduled -> tick(player, state, scheduled),
                () -> untrack(player.getUniqueId(), state),
                20L, 20L);
        if (task == null) {
            // the player was removed while the countdown was being set up
            untrack(player.getUniqueId(), state);
        } else {
            state.task = task;
        }
        return true;
    }

    /** Cancels the player's countdown, if any, and tells them why. */
    public void cancel(Player player, Message reason) {
        Pending state = untrack(player.getUniqueId());
        if (state == null) {
            return;
        }
        state.stop();
        TeleportProfile profile = profile(settings.teleport(), state.kind);
        SoundSpec sound = profile.cancelSound();
        if (sound != null) {
            sound.play(player);
        }
        messages.send(player, reason);
    }

    /** Forgets the countdown of a player who left. */
    public void forget(UUID playerId) {
        Pending state = untrack(playerId);
        if (state != null) {
            state.stop();
        }
    }

    public void shutdown() {
        for (Pending state : pending.values()) {
            state.stop();
        }
        pending.clear();
        pendingCount.set(0);
    }

    /** True when the player has moved to another block (or world) since the countdown started. */
    public boolean hasMoved(Player player) {
        Pending state = pending.get(player.getUniqueId());
        if (state == null) {
            return false;
        }
        Location now = player.getLocation();
        Location start = state.start;
        return now.getWorld() != start.getWorld()
                || now.getBlockX() != start.getBlockX()
                || now.getBlockY() != start.getBlockY()
                || now.getBlockZ() != start.getBlockZ();
    }

    private void tick(Player player, Pending state, ScheduledTask scheduled) {
        if (pending.get(player.getUniqueId()) != state) {
            scheduled.cancel();
            return;
        }
        TeleportSettings teleport = settings.teleport();
        if (teleport.cancelOnMove() && hasMoved(player)) {
            cancel(player, Message.TELEPORT_CANCELLED_MOVED);
            return;
        }
        state.remaining--;
        TeleportProfile profile = profile(teleport, state.kind);
        if (state.remaining <= 0) {
            untrack(player.getUniqueId(), state);
            scheduled.cancel();
            teleportNow(player, state.kind, profile, state.destination, state.extra);
        } else {
            showCountdown(player, state.kind, profile, state.remaining, state.extra);
        }
    }

    private void teleportNow(Player player, Kind kind, TeleportProfile profile, Location destination, String[] extra) {
        player.teleportAsync(destination).whenComplete((success, error) ->
                Tasks.runOnEntity(plugin, player, () -> {
                    if (error == null && Boolean.TRUE.equals(success)) {
                        SoundSpec sound = profile.teleportSound();
                        if (sound != null) {
                            sound.play(player);
                        }
                        messages.send(player, kind.arrivedMessage, extra);
                    } else {
                        messages.send(player, Message.TELEPORT_FAILED);
                    }
                }));
    }

    private void showCountdown(Player player, Kind kind, TeleportProfile profile, int secondsLeft, String[] extra) {
        String[] replacements = withTimer(extra, secondsLeft);
        DisplayMode mode = profile.display();
        switch (mode) {
            case CHAT -> messages.send(player, kind.countdownMessage, replacements);
            case ACTION_BAR -> {
                Component text = messages.component(kind.countdownMessage, replacements);
                if (!Component.empty().equals(text)) {
                    player.sendActionBar(text);
                }
            }
            case TITLE, SUBTITLE -> {
                Component text = messages.component(kind.countdownMessage, replacements);
                if (!Component.empty().equals(text)) {
                    TeleportSettings teleport = settings.teleport();
                    Title.Times times = Title.Times.times(
                            ticks(teleport.titleFadeInTicks()), ticks(teleport.titleStayTicks()), ticks(teleport.titleFadeOutTicks()));
                    player.showTitle(mode == DisplayMode.TITLE
                            ? Title.title(text, Component.empty(), times)
                            : Title.title(Component.empty(), text, times));
                }
            }
        }
        SoundSpec sound = profile.countdownSound();
        if (sound != null) {
            sound.play(player);
        }
    }

    private static String[] withTimer(String[] extra, int secondsLeft) {
        String[] all = new String[extra.length + 4];
        System.arraycopy(extra, 0, all, 0, extra.length);
        all[extra.length] = TIMER_PLACEHOLDER;
        all[extra.length + 1] = String.valueOf(secondsLeft);
        all[extra.length + 2] = LEGACY_TIMER_PLACEHOLDER;
        all[extra.length + 3] = String.valueOf(secondsLeft);
        return all;
    }

    private static Duration ticks(int ticks) {
        return Duration.ofMillis(ticks * 50L);
    }

    private static TeleportProfile profile(TeleportSettings settings, Kind kind) {
        return kind == Kind.SPAWN ? settings.spawn() : settings.warp();
    }

    /** State of one running countdown. */
    private static final class Pending {
        private final Kind kind;
        private final Location destination;
        private final String[] extra;
        private final Location start;
        private int remaining;
        private volatile ScheduledTask task;

        private Pending(Kind kind, Location destination, String[] extra, int seconds, Location start) {
            this.kind = kind;
            this.destination = destination;
            this.extra = extra;
            this.remaining = seconds;
            this.start = start;
        }

        private void stop() {
            ScheduledTask current = task;
            if (current != null) {
                current.cancel();
            }
        }
    }
}
