package exe.gurbaksh.manager;

import exe.gurbaksh.config.Message;
import exe.gurbaksh.config.Messages;
import exe.gurbaksh.config.Settings;
import exe.gurbaksh.util.GuiHolder;
import exe.gurbaksh.util.InvseeLayout;
import exe.gurbaksh.util.Tasks;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Runs the /invsee menus.
 *
 * <p>The menu is a copy of the target's inventory. A task on the target's thread keeps both in
 * sync every tick: when the viewer changed something the menu is written to the target,
 * otherwise the target's current items are shown in the menu. Closing the menu writes any
 * last change.</p>
 *
 * <p>On Folia the viewer and the target can be on different threads, so there is a short
 * quiet period after each edit during which the menu is not refreshed from the target.</p>
 */
public final class InvseeManager {

    /** After an edit the menu is not refreshed for this long, so a click can never be overwritten. */
    private static final long QUIET_MILLIS = 150L;

    /** The menu and the target are compared every second tick, which is still smooth and half the work. */
    private static final long SYNC_PERIOD_TICKS = 2L;

    private final Plugin plugin;
    private final Settings settings;
    private final Messages messages;
    private final Map<UUID, Session> sessions = new ConcurrentHashMap<>();

    public InvseeManager(Plugin plugin, Settings settings, Messages messages) {
        this.plugin = plugin;
        this.settings = settings;
        this.messages = messages;
    }

    /** Opens the target's inventory for the viewer. Must be called on the viewer's thread. */
    public void open(Player viewer, Player target) {
        Tasks.runOnEntity(plugin, target, () -> {
            ItemStack[] snapshot = InvseeLayout.read(target.getInventory(), settings.invseeFiller());
            Tasks.runOnEntity(plugin, viewer, () -> start(viewer, target, snapshot));
        });
    }

    /** True if the inventory is this viewer's open /invsee menu. */
    public boolean isMenu(Player viewer, Inventory inventory) {
        Session session = sessions.get(viewer.getUniqueId());
        return session != null && inventory.getHolder(false) == session.holder;
    }

    /** Records that the viewer is changing the menu, so it is written to the target on the next sync. */
    public void markEdited(Player viewer) {
        Session session = sessions.get(viewer.getUniqueId());
        if (session == null) {
            return;
        }
        session.touch();
        if (Tasks.isFolia()) {
            // the click is applied after the event, so mark again once it is done
            viewer.getScheduler().run(plugin, task -> session.touch(), null);
        }
    }

    /** Ends the viewer's session when they close the menu. */
    public void handleClose(Player viewer, Inventory inventory) {
        if (isMenu(viewer, inventory)) {
            close(viewer.getUniqueId());
        }
    }

    /** Ends the viewer's session without any check (the viewer is leaving). */
    public void handleQuit(Player viewer) {
        close(viewer.getUniqueId());
    }

    /** Ends every session and closes the menus (plugin disable). */
    public void shutdown() {
        for (UUID id : new ArrayList<>(sessions.keySet())) {
            Session session = sessions.remove(id);
            if (session == null) {
                continue;
            }
            session.active = false;
            try {
                if (session.dirty && session.target.isOnline()) {
                    push(session);
                }
                Player viewer = Bukkit.getPlayer(id);
                if (viewer != null) {
                    viewer.closeInventory();
                }
            } catch (RuntimeException exception) {
                plugin.getLogger().warning("Could not finish an /invsee session: " + exception.getMessage());
            }
        }
    }

    private void start(Player viewer, Player target, ItemStack[] snapshot) {
        if (!viewer.isOnline() || !target.isOnline()) {
            return;
        }
        UUID viewerId = viewer.getUniqueId();
        close(viewerId);

        GuiHolder holder = new GuiHolder();
        Inventory inventory = Bukkit.createInventory(holder, InvseeLayout.SIZE,
                messages.component(Message.INVSEE_TITLE, "%player%", target.getName()));
        holder.bind(inventory);
        inventory.setContents(snapshot);

        Session session = new Session(holder, inventory, target);
        sessions.put(viewerId, session);
        viewer.openInventory(inventory);

        ScheduledTask task = target.getScheduler().runAtFixedRate(plugin,
                scheduled -> tick(session, scheduled),
                () -> targetGone(viewerId, session),
                1L, SYNC_PERIOD_TICKS);
        if (task == null) {
            targetGone(viewerId, session);
        }
    }

    /** Runs every {@link #SYNC_PERIOD_TICKS} ticks on the target's thread. */
    private void tick(Session session, ScheduledTask scheduled) {
        if (!session.active) {
            scheduled.cancel();
            return;
        }
        if (session.dirty) {
            session.dirty = false;
            push(session);
        } else if (System.currentTimeMillis() - session.lastEdit > QUIET_MILLIS) {
            pull(session);
        }
    }

    /** Menu to target. */
    private void push(Session session) {
        InvseeLayout.write(session.inventory.getContents(), session.target.getInventory());
    }

    /** Target to menu, changing only the slots that differ. */
    private void pull(Session session) {
        ItemStack[] fresh = InvseeLayout.readEditable(session.target.getInventory());
        ItemStack[] shown = session.inventory.getContents();
        for (int slot = 0; slot <= InvseeLayout.OFF_HAND; slot++) {
            if (!InvseeLayout.sameItem(fresh[slot], shown[slot])) {
                session.inventory.setItem(slot, fresh[slot]);
            }
        }
    }

    private void close(UUID viewerId) {
        Session session = sessions.remove(viewerId);
        if (session == null) {
            return;
        }
        session.active = false;
        if (session.dirty) {
            // write the last edit to the target
            Tasks.runOnEntity(plugin, session.target, () -> {
                if (session.target.isOnline()) {
                    push(session);
                }
            });
        }
    }

    /** The target logged out or was removed: end the session and close the viewer's menu. */
    private void targetGone(UUID viewerId, Session session) {
        session.active = false;
        sessions.remove(viewerId, session);
        Player viewer = Bukkit.getPlayer(viewerId);
        if (viewer != null) {
            Tasks.runOnEntity(plugin, viewer, viewer::closeInventory);
        }
    }

    private static final class Session {

        private final GuiHolder holder;
        private final Inventory inventory;
        private final Player target;
        private volatile boolean active = true;
        private volatile boolean dirty;
        private volatile long lastEdit;

        private Session(GuiHolder holder, Inventory inventory, Player target) {
            this.holder = holder;
            this.inventory = inventory;
            this.target = target;
        }

        private void touch() {
            this.dirty = true;
            this.lastEdit = System.currentTimeMillis();
        }
    }
}
