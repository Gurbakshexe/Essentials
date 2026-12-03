package exe.gurbaksh.command.item;

import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.command.base.PlayerCommand;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.util.Permissions;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.Map;

/**
 * /hat - puts the held item on your head. One item is used; whatever you were wearing
 * on your head goes back to your hand (or inventory / the ground if the hand stack is larger).
 */
public final class HatCommand extends PlayerCommand {

    public HatCommand(CommandContext context) {
        super(context, "hat", Permissions.HAT);
    }

    @Override
    protected boolean execute(Player player, String label, String[] args) {
        PlayerInventory inventory = player.getInventory();
        ItemStack held = inventory.getItemInMainHand();
        if (held.getType().isAir()) {
            messages().send(player, Message.MUST_HOLD_ITEM);
            return false;
        }

        ItemStack hat = held.clone();
        hat.setAmount(1);
        ItemStack currentHat = inventory.getHelmet();
        boolean hadHat = currentHat != null && !currentHat.getType().isAir();
        if (hadHat && player.getGameMode() != GameMode.CREATIVE
                && currentHat.containsEnchantment(Enchantment.BINDING_CURSE)) {
            // vanilla does not let a cursed helmet be taken off, so /hat must not either
            messages().send(player, Message.HAT_CURSED);
            return false;
        }
        ItemStack previousHat = hadHat ? currentHat.clone() : null;

        if (held.getAmount() > 1) {
            held.setAmount(held.getAmount() - 1);
            inventory.setItemInMainHand(held);
            if (hadHat) {
                giveOrDrop(player, previousHat);
            }
        } else {
            inventory.setItemInMainHand(hadHat ? previousHat : new ItemStack(Material.AIR));
        }

        inventory.setHelmet(hat);
        messages().send(player, Message.HAT_PLACED);
        return true;
    }

    private void giveOrDrop(Player player, ItemStack item) {
        Map<Integer, ItemStack> leftovers = player.getInventory().addItem(item);
        for (ItemStack leftover : leftovers.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), leftover);
        }
    }
}
