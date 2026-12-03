package exe.gurbaksh.manager;

import exe.gurbaksh.config.Message;
import exe.gurbaksh.config.Messages;
import exe.gurbaksh.config.Settings;
import exe.gurbaksh.util.GuiHolder;
import exe.gurbaksh.util.ItemCodec;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Backs /enderchest with a menu whose size comes from config.yml.
 *
 * <p>The first 27 slots (3 rows) are the player's real vanilla ender chest, so ender chest
 * blocks and /enderchest always show the same items. Rows 4 to 6 are extra storage kept on
 * the player. Items outside the configured size are never deleted, so lowering the rows and
 * raising them again brings everything back.</p>
 *
 * <p>The menu is saved after every click (on the next tick) and when it is closed, so a crash
 * loses at most a moment of changes.</p>
 */
public final class EnderChestManager {

    private static final int VANILLA_SLOTS = 27;

    private final Plugin plugin;
    private final Settings settings;
    private final Messages messages;
    private final NamespacedKey extraKey;
    private final Map<UUID, GuiHolder> sessions = new ConcurrentHashMap<>();
    private final Set<UUID> pendingSaves = ConcurrentHashMap.newKeySet();

    public EnderChestManager(Plugin plugin, Settings settings, Messages messages) {
        this.plugin = plugin;
        this.settings = settings;
        this.messages = messages;
        this.extraKey = new NamespacedKey(plugin, "enderchest_extra");
    }

    /** Opens the ender chest. Must be called on the player's thread. */
    public void open(Player player) {
        GuiHolder previous = sessions.remove(player.getUniqueId());
        if (previous != null) {
            save(player, previous.getInventory());
        }

        int size = settings.enderChestRows() * 9;
        GuiHolder holder = new GuiHolder();
        Inventory inventory = Bukkit.createInventory(holder, size, messages.component(Message.ENDERCHEST_TITLE));
        holder.bind(inventory);
        inventory.setContents(load(player, size));

        sessions.put(player.getUniqueId(), holder);
        player.openInventory(inventory);
    }

    /** True if the inventory is this player's open /enderchest menu. */
    public boolean isMenu(Player player, Inventory inventory) {
        GuiHolder holder = sessions.get(player.getUniqueId());
        return holder != null && inventory.getHolder(false) == holder;
    }

    /** Saves the menu on the next tick. Several clicks in one tick cause a single save. */
    public void scheduleSave(Player player) {
        UUID id = player.getUniqueId();
        if (!pendingSaves.add(id)) {
            return;
        }
        player.getScheduler().run(plugin, task -> {
            pendingSaves.remove(id);
            GuiHolder holder = sessions.get(id);
            if (holder != null) {
                save(player, holder.getInventory());
            }
        }, () -> pendingSaves.remove(id));
    }

    /** Saves and forgets the menu when the player closes it. */
    public void handleClose(Player player, Inventory inventory) {
        if (!isMenu(player, inventory)) {
            return;
        }
        GuiHolder holder = sessions.remove(player.getUniqueId());
        if (holder != null) {
            save(player, holder.getInventory());
        }
    }

    /** Saves the menu of a leaving player. */
    public void handleQuit(Player player) {
        GuiHolder holder = sessions.remove(player.getUniqueId());
        if (holder != null) {
            save(player, holder.getInventory());
        }
    }

    /** Saves and closes every open menu (plugin disable). */
    public void shutdown() {
        for (UUID id : new ArrayList<>(sessions.keySet())) {
            GuiHolder holder = sessions.remove(id);
            Player player = Bukkit.getPlayer(id);
            if (holder == null || player == null) {
                continue;
            }
            try {
                save(player, holder.getInventory());
                player.closeInventory();
            } catch (RuntimeException exception) {
                plugin.getLogger().warning("Could not save the ender chest of " + player.getName() + ": " + exception.getMessage());
            }
        }
        pendingSaves.clear();
    }

    private ItemStack[] load(Player player, int size) {
        ItemStack[] contents = new ItemStack[size];
        Inventory vanilla = player.getEnderChest();
        for (int slot = 0; slot < Math.min(size, VANILLA_SLOTS); slot++) {
            contents[slot] = vanilla.getItem(slot);
        }
        if (size > VANILLA_SLOTS) {
            ItemStack[] extra = readExtra(player);
            for (int slot = VANILLA_SLOTS; slot < size; slot++) {
                int index = slot - VANILLA_SLOTS;
                if (index < extra.length) {
                    contents[slot] = extra[index];
                }
            }
        }
        return contents;
    }

    private void save(Player player, Inventory menu) {
        ItemStack[] contents = menu.getContents();
        int size = contents.length;

        Inventory vanilla = player.getEnderChest();
        for (int slot = 0; slot < Math.min(size, VANILLA_SLOTS); slot++) {
            vanilla.setItem(slot, contents[slot]);
        }

        if (size > VANILLA_SLOTS) {
            // keep items stored beyond the current size (the rows may have been lowered before)
            ItemStack[] previous = readExtra(player);
            ItemStack[] merged = new ItemStack[Math.max(previous.length, size - VANILLA_SLOTS)];
            System.arraycopy(previous, 0, merged, 0, previous.length);
            for (int slot = VANILLA_SLOTS; slot < size; slot++) {
                merged[slot - VANILLA_SLOTS] = contents[slot];
            }
            writeExtra(player, merged);
        }
    }

    private ItemStack[] readExtra(Player player) {
        byte[] data = player.getPersistentDataContainer().get(extraKey, PersistentDataType.BYTE_ARRAY);
        return data == null ? new ItemStack[0] : ItemCodec.decode(data);
    }

    private void writeExtra(Player player, ItemStack[] items) {
        PersistentDataContainer container = player.getPersistentDataContainer();
        boolean empty = true;
        for (ItemStack item : items) {
            if (item != null && !item.getType().isAir()) {
                empty = false;
                break;
            }
        }
        if (empty) {
            container.remove(extraKey);
        } else {
            container.set(extraKey, PersistentDataType.BYTE_ARRAY, ItemCodec.encode(items));
        }
    }
}
