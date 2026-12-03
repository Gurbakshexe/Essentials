package exe.gurbaksh.command.item;

import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.command.base.PlayerCommand;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.util.Permissions;
import exe.gurbaksh.util.TextUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;

/**
 * /itemrename (/ie) &lt;name&gt; - renames the held item. Supports legacy ({@code &6&l}) and
 * hex ({@code &#fcba03}) colour codes.
 */
public final class ItemRenameCommand extends PlayerCommand {

    public ItemRenameCommand(CommandContext context) {
        super(context, "itemrename", Permissions.ITEM_RENAME);
    }

    @Override
    protected boolean execute(Player player, String label, String[] args) {
        if (args.length == 0) {
            sendUsage(player, "/" + label + " <name>");
            return false;
        }

        PlayerInventory inventory = player.getInventory();
        ItemStack item = inventory.getItemInMainHand();
        ItemMeta meta = item.getType().isAir() ? null : item.getItemMeta();
        if (meta == null) {
            messages().send(player, Message.MUST_HOLD_ITEM);
            return false;
        }

        Component name = TextUtil.colorize(String.join(" ", args));

        int maxLength = context.settings().renameMaxLength();
        if (maxLength > 0 && PlainTextComponentSerializer.plainText().serialize(name).length() > maxLength) {
            messages().send(player, Message.ITEM_RENAME_TOO_LONG, "%max%", String.valueOf(maxLength));
            return false;
        }

        // custom item names are italic by default; only keep italics if the player asked for them (&o)
        if (context.settings().renameRemoveItalic()) {
            name = name.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
        }
        meta.displayName(name);
        item.setItemMeta(meta);
        inventory.setItemInMainHand(item);

        messages().send(player, Message.ITEM_RENAMED);
        return true;
    }
}
