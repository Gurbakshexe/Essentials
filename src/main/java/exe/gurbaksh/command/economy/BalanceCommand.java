package exe.gurbaksh.command.economy;

import exe.gurbaksh.command.base.BaseCommand;
import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.economy.Amounts;
import exe.gurbaksh.economy.EconomyManager;
import exe.gurbaksh.economy.account.Account;
import exe.gurbaksh.util.CommandUtil;
import exe.gurbaksh.util.Permissions;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/** /balance [player] (aliases /bal and /money). */
public final class BalanceCommand extends BaseCommand {

    private final EconomyManager economy;

    public BalanceCommand(CommandContext context, EconomyManager economy) {
        super(context);
        this.economy = economy;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // "/bal <own name>" (with or without the Bedrock prefix) only needs the self permission
        boolean namesSelf = args.length == 1 && sender instanceof Player self
                && self.equals(CommandUtil.findVisiblePlayer(sender, args[0]));
        if (args.length == 0 || namesSelf) {
            if (!(sender instanceof Player player)) {
                messages().send(sender, Message.ECO_CONSOLE_NEEDS_PLAYER);
                return true;
            }
            if (!checkPermission(player, Permissions.BALANCE) || context.cooldowns().isBlocked(player, "balance")) {
                return true;
            }
            Account account = economy.accounts().getOrCreate(player.getUniqueId(), player.getName());
            messages().send(player, Message.ECO_BALANCE_SELF, "%balance%", Amounts.format(account.balance()));
            context.cooldowns().start(player, "balance");
            return true;
        }

        if (!checkPermission(sender, Permissions.BALANCE_OTHERS)) {
            return true;
        }
        if (sender instanceof Player player && context.cooldowns().isBlocked(player, "balance")) {
            return true;
        }
        Account target = economy.findAccount(args[0]);
        if (target == null) {
            messages().send(sender, Message.ECO_UNKNOWN_PLAYER, "%player%", args[0]);
            return true;
        }
        messages().send(sender, Message.ECO_BALANCE_OTHER,
                "%player%", target.name(), "%balance%", Amounts.format(target.balance()));
        if (sender instanceof Player player) {
            context.cooldowns().start(player, "balance");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1 && CommandUtil.has(sender, Permissions.BALANCE_OTHERS)) {
            return CommandUtil.onlinePlayerNames(sender, args[0]);
        }
        return List.of();
    }
}
