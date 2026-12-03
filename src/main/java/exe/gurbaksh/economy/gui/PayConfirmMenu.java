package exe.gurbaksh.economy.gui;

import exe.gurbaksh.config.EconomySettings.ConfirmMenuSettings;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.config.Messages;
import exe.gurbaksh.economy.Amounts;
import exe.gurbaksh.economy.PaymentService;
import exe.gurbaksh.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.UUID;

/**
 * The "Pay | Confirm" screen. Layout comes from config.yml (economy.pay.confirm-menu), the texts
 * from messages.yml (economy.confirm-menu). Clicks are handled by {@link PayConfirmListener}.
 */
public final class PayConfirmMenu implements InventoryHolder {

    private final Messages messages;
    private final PaymentService payments;
    private final Player viewer;
    private final UUID target;
    private final String targetName;
    private final long amount;
    private final ConfirmMenuSettings menu;
    private final String[] values;
    private final long openedAt = System.currentTimeMillis();
    private final Inventory inventory;
    private boolean handled;

    public PayConfirmMenu(Messages messages, PaymentService payments, ConfirmMenuSettings menu,
                          Player viewer, UUID target, String targetName, long amount) {
        this.messages = messages;
        this.payments = payments;
        this.menu = menu;
        this.viewer = viewer;
        this.target = target;
        this.targetName = targetName;
        this.amount = amount;
        this.values = new String[]{"%player%", targetName, "%amount%", Amounts.format(amount)};
        this.inventory = Bukkit.createInventory(this, menu.rows() * 9,
                TextUtil.colorize(messages.text("economy.confirm-menu.title", values)));
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    public void open() {
        draw();
        viewer.openInventory(inventory);
    }

    private void draw() {
        ItemStack filler = build(menu.filler(), null);
        if (filler != null) {
            for (int slot = 0; slot < inventory.getSize(); slot++) {
                inventory.setItem(slot, filler);
            }
        }
        inventory.setItem(menu.cancelSlot(), build(menu.cancel(), "cancel"));
        inventory.setItem(menu.subjectSlot(), build(menu.subject(), "subject"));
        inventory.setItem(menu.confirmSlot(), build(menu.confirm(), "confirm"));
    }

    /** Builds an item; {@code textKey} selects its name and lore in messages.yml (null = blank filler). */
    private ItemStack build(Material material, String textKey) {
        if (material == null) {
            return null;
        }
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            if (textKey == null) {
                meta.displayName(Component.space());
            } else {
                String base = "economy.confirm-menu." + textKey;
                meta.displayName(TextUtil.item(messages.text(base + ".name", values)));
                List<Component> lore = messages.texts(base + ".lore", values).stream().map(TextUtil::item).toList();
                if (!lore.isEmpty()) {
                    meta.lore(lore);
                }
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    /** Called for a click on a slot of this screen's own (top) inventory. */
    void click(int slot) {
        if (handled) {
            return;
        }
        if (slot == menu.cancelSlot()) {
            handled = true;
            viewer.closeInventory();
            messages.send(viewer, Message.ECO_PAY_CANCELLED);
        } else if (slot == menu.confirmSlot()) {
            // Clicks right after opening are ignored: the button sits where the chat line was.
            if (System.currentTimeMillis() - openedAt >= menu.guardMillis()) {
                handled = true;
                viewer.closeInventory();
                payments.settle(viewer, target, targetName, amount);
            }
        }
    }

    boolean isViewer(Player player) {
        return viewer.getUniqueId().equals(player.getUniqueId());
    }
}
