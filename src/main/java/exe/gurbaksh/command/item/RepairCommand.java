package exe.gurbaksh.command.item;

import exe.gurbaksh.command.base.BaseCommand;
import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.manager.CooldownManager;
import exe.gurbaksh.util.CommandUtil;
import exe.gurbaksh.util.Permissions;
import exe.gurbaksh.util.Tasks;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.Locale;

/**
 * /repair - repairs the item in the main hand.
 * /repair all - repairs every damaged item in the inventory, armour slots and off hand.
 * /repair all &lt;player&gt; - the same for another online player (essentials.repair.all.others).
 *
 * <p>Both have their own cooldown (see config.yml), which only starts when something was
 * actually repaired. The player name is only suggested to operators and to players with
 * essentials.repair.all.others.</p>
 */
public final class RepairCommand extends BaseCommand {

    private static final String ALL = "all";
    private static final String COOLDOWN_HAND = "repair";
    private static final String COOLDOWN_ALL = "repair-all";

    public RepairCommand(CommandContext context) {
        super(context);
    }

    private CooldownManager cooldowns() {
        return context.cooldowns();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            Player player = requirePlayer(sender);
            if (player != null && checkPermission(player, Permissions.REPAIR) && !cooldowns().isBlocked(player, COOLDOWN_HAND)) {
                repairHand(player);
            }
            return true;
        }

        // "/repair all <own name>" (also as a Bedrock player without the prefix) behaves like "/repair all"
        boolean namesSelf = args.length == 2 && sender instanceof Player self
                && self.equals(CommandUtil.findVisiblePlayer(sender, args[1]));
        if (args[0].equalsIgnoreCase(ALL) && (args.length == 1 || namesSelf)) {
            Player player = requirePlayer(sender);
            if (player != null && checkPermission(player, Permissions.REPAIR_ALL)
                    && !cooldowns().isBlocked(player, COOLDOWN_ALL)) {
                if (repairEverything(player)) {
                    cooldowns().start(player, COOLDOWN_ALL);
                    messages().send(player, Message.REPAIRED_ALL);
                } else {
                    messages().send(player, Message.NOTHING_TO_REPAIR);
                }
            }
            return true;
        }

        if (args[0].equalsIgnoreCase(ALL) && args.length == 2) {
            repairOther(sender, args[1]);
            return true;
        }

        if (CommandUtil.has(sender, Permissions.REPAIR) || CommandUtil.has(sender, Permissions.REPAIR_ALL)) {
            sendUsage(sender, "/" + label + " [all]"
                    + (CommandUtil.has(sender, Permissions.REPAIR_ALL_OTHERS) ? " [player]" : ""));
        } else {
            messages().send(sender, Message.NO_PERMISSION);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1
                && CommandUtil.has(sender, Permissions.REPAIR_ALL)
                && ALL.startsWith(args[0].toLowerCase(Locale.ROOT))) {
            return List.of(ALL);
        }
        // player names are only offered to players who may repair other people's items
        if (args.length == 2
                && args[0].equalsIgnoreCase(ALL)
                && CommandUtil.has(sender, Permissions.REPAIR_ALL)
                && CommandUtil.has(sender, Permissions.REPAIR_ALL_OTHERS)) {
            return CommandUtil.onlinePlayerNames(sender, args[1]);
        }
        return List.of();
    }

    /** /repair all &lt;player&gt; */
    private void repairOther(CommandSender sender, String name) {
        if (!checkPermission(sender, Permissions.REPAIR_ALL) || !checkPermission(sender, Permissions.REPAIR_ALL_OTHERS)) {
            return;
        }
        Player target = CommandUtil.findVisiblePlayer(sender, name);
        if (target == null) {
            messages().send(sender, Message.PLAYER_NOT_FOUND);
            return;
        }
        Player senderPlayer = sender instanceof Player player ? player : null;
        if (senderPlayer != null && cooldowns().isBlocked(senderPlayer, COOLDOWN_ALL)) {
            return;
        }
        // the inventory belongs to the target's thread (Folia)
        Tasks.runOnEntity(context.plugin(), target, () -> {
            boolean self = senderPlayer != null && senderPlayer.getUniqueId().equals(target.getUniqueId());
            if (repairEverything(target)) {
                if (senderPlayer != null) {
                    cooldowns().start(senderPlayer, COOLDOWN_ALL);
                }
                if (self) {
                    messages().send(target, Message.REPAIRED_ALL);
                } else {
                    messages().send(sender, Message.REPAIRED_ALL_OTHER, "%player%", target.getName());
                    messages().send(target, Message.REPAIRED_ALL);
                }
            } else if (self) {
                messages().send(target, Message.NOTHING_TO_REPAIR);
            } else {
                messages().send(sender, Message.NOTHING_TO_REPAIR_OTHER, "%player%", target.getName());
            }
        });
    }

    private void repairHand(Player player) {
        PlayerInventory inventory = player.getInventory();
        ItemStack item = inventory.getItemInMainHand();
        if (repair(item)) {
            inventory.setItemInMainHand(item);
            cooldowns().start(player, COOLDOWN_HAND);
            messages().send(player, Message.REPAIRED_ITEM);
        } else {
            messages().send(player, Message.CANNOT_REPAIR_ITEM);
        }
    }

    /** Repairs everything the player carries. Returns true if at least one item was repaired. */
    private boolean repairEverything(Player player) {
        PlayerInventory inventory = player.getInventory();
        boolean repairedAny = false;

        ItemStack[] storage = inventory.getStorageContents();
        if (repairAll(storage)) {
            inventory.setStorageContents(storage);
            repairedAny = true;
        }
        ItemStack[] armor = inventory.getArmorContents();
        if (repairAll(armor)) {
            inventory.setArmorContents(armor);
            repairedAny = true;
        }
        ItemStack offHand = inventory.getItemInOffHand();
        if (repair(offHand)) {
            inventory.setItemInOffHand(offHand);
            repairedAny = true;
        }
        return repairedAny;
    }

    private boolean repairAll(ItemStack[] items) {
        boolean changed = false;
        for (ItemStack item : items) {
            if (repair(item)) {
                changed = true;
            }
        }
        return changed;
    }

    /** Resets the durability damage of the item. Returns true if the item was damaged and got repaired. */
    private boolean repair(ItemStack item) {
        if (item == null || item.getType().isAir()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta instanceof Damageable damageable && damageable.hasDamage()) {
            damageable.setDamage(0);
            item.setItemMeta(meta);
            return true;
        }
        return false;
    }
}
