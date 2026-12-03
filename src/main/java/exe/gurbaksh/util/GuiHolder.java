package exe.gurbaksh.util;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

/**
 * Marks an inventory as one of this plugin's menus. Identifying menus by their holder is
 * reliable on every server version, unlike comparing inventory objects.
 */
public final class GuiHolder implements InventoryHolder {

    private Inventory inventory;

    /** Links the holder to the inventory that was created with it. */
    public void bind(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
