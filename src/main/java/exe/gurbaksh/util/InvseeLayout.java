package exe.gurbaksh.util;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

/**
 * Layout of the /invsee menu (6 rows):
 * <pre>
 *  rows 1-3   main inventory (3 rows)
 *  row 4      hotbar
 *  row 5      helmet, chestplate, leggings, boots, off hand, then filler
 *  row 6      filler
 * </pre>
 */
public final class InvseeLayout {

    public static final int SIZE = 54;

    private static final int MAIN_SLOTS = 27;
    private static final int HOTBAR_SLOTS = 9;
    private static final int STORAGE_SLOTS = 36;

    public static final int HELMET = 36;
    public static final int CHESTPLATE = 37;
    public static final int LEGGINGS = 38;
    public static final int BOOTS = 39;
    public static final int OFF_HAND = 40;

    private InvseeLayout() {
    }

    /** True for slots that show real inventory content, false for filler. */
    public static boolean isEditable(int slot) {
        return slot >= 0 && slot <= OFF_HAND;
    }

    /** Builds the full menu (items plus filler). Must run on the player's thread. */
    public static ItemStack[] read(PlayerInventory inventory, Material fillerMaterial) {
        ItemStack[] view = Arrays.copyOf(readEditable(inventory), SIZE);
        ItemStack filler = createFiller(fillerMaterial);
        for (int i = OFF_HAND + 1; i < SIZE; i++) {
            view[i] = filler.clone();
        }
        return view;
    }

    /** Builds only the slots that show real inventory content (0 to {@link #OFF_HAND}). Must run on the player's thread. */
    public static ItemStack[] readEditable(PlayerInventory inventory) {
        ItemStack[] view = new ItemStack[OFF_HAND + 1];
        ItemStack[] storage = inventory.getStorageContents();
        for (int i = 0; i < MAIN_SLOTS; i++) {
            view[i] = copy(at(storage, i + HOTBAR_SLOTS));
        }
        for (int i = 0; i < HOTBAR_SLOTS; i++) {
            view[MAIN_SLOTS + i] = copy(at(storage, i));
        }
        view[HELMET] = copy(inventory.getHelmet());
        view[CHESTPLATE] = copy(inventory.getChestplate());
        view[LEGGINGS] = copy(inventory.getLeggings());
        view[BOOTS] = copy(inventory.getBoots());
        view[OFF_HAND] = copy(inventory.getItemInOffHand());
        return view;
    }

    /** Writes the editable part of the menu back into a player's inventory. Must run on that player's thread. */
    public static void write(ItemStack[] view, PlayerInventory inventory) {
        ItemStack[] storage = new ItemStack[STORAGE_SLOTS];
        for (int i = 0; i < MAIN_SLOTS; i++) {
            storage[i + HOTBAR_SLOTS] = at(view, i);
        }
        for (int i = 0; i < HOTBAR_SLOTS; i++) {
            storage[i] = at(view, MAIN_SLOTS + i);
        }
        inventory.setStorageContents(storage);
        inventory.setHelmet(at(view, HELMET));
        inventory.setChestplate(at(view, CHESTPLATE));
        inventory.setLeggings(at(view, LEGGINGS));
        inventory.setBoots(at(view, BOOTS));
        ItemStack offHand = at(view, OFF_HAND);
        inventory.setItemInOffHand(offHand == null ? new ItemStack(Material.AIR) : offHand);
    }

    /** True if both slots hold the same item (empty and air count as the same). */
    public static boolean sameItem(ItemStack first, ItemStack second) {
        boolean firstEmpty = first == null || first.getType().isAir();
        boolean secondEmpty = second == null || second.getType().isAir();
        if (firstEmpty || secondEmpty) {
            return firstEmpty && secondEmpty;
        }
        return first.equals(second);
    }

    private static ItemStack createFiller(Material material) {
        ItemStack filler = new ItemStack(material);
        ItemMeta meta = filler.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text(" "));
            filler.setItemMeta(meta);
        }
        return filler;
    }

    private static ItemStack at(ItemStack[] items, int index) {
        return index >= 0 && index < items.length ? items[index] : null;
    }

    private static ItemStack copy(ItemStack item) {
        return item == null || item.getType().isAir() ? null : item.clone();
    }
}
