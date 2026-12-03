package exe.gurbaksh.command.economy;

import exe.gurbaksh.command.base.BaseCommand;
import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.config.EconomySettings;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.economy.Amounts;
import exe.gurbaksh.economy.EconomyManager;
import exe.gurbaksh.economy.account.Account;
import exe.gurbaksh.economy.account.PayOption;
import exe.gurbaksh.economy.gui.PayConfirmMenu;
import exe.gurbaksh.util.CommandUtil;
import exe.gurbaksh.util.Permissions;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.OptionalLong;

/** /pay &lt;player&gt; &lt;amount&gt; */
public final class PayCommand extends BaseCommand {

    private static final String COOLDOWN_KEY = "pay";

    private final EconomyManager economy;

    public PayCommand(CommandContext context, EconomyManager economy) {
        super(context);
        this.economy = economy;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Player player = requirePlayer(sender);
        if (player == null || !checkPermission(player, Permissions.PAY)) {
            return true;
        }
        EconomySettings settings = context.settings().economy();
        if (!settings.payEnabled()) {
            messages().send(player, Message.ECO_PAY_DISABLED);
            return true;
        }
        if (args.length < 2) {
            messages().send(player, Message.ECO_PAY_USAGE);
            return true;
        }
        if (context.cooldowns().isBlocked(player, COOLDOWN_KEY)) {
            return true;
        }

        Account target = economy.findAccount(args[0]);
        if (target == null) {
            messages().send(player, Message.ECO_UNKNOWN_PLAYER, "%player%", args[0]);
            return true;
        }
        if (target.uuid().equals(player.getUniqueId())) {
            messages().send(player, Message.ECO_PAY_SELF);
            return true;
        }

        OptionalLong parsed = Amounts.parse(args[1]);
        if (parsed.isEmpty()) {
            messages().send(player, Message.ECO_INVALID_AMOUNT, "%input%", args[1]);
            return true;
        }
        long amount = parsed.getAsLong();
        if (amount < settings.payMinimum()) {
            messages().send(player, Message.ECO_PAY_TOO_SMALL, "%minimum%", Amounts.format(settings.payMinimum()));
            return true;
        }
        if (economy.preferences().has(PayOption.BLOCKED, target.uuid())) {
            messages().send(player, Message.ECO_PAY_BLOCKED, "%player%", target.name());
            return true;
        }

        context.cooldowns().start(player, COOLDOWN_KEY);
        if (settings.menu().enabled() && economy.preferences().has(PayOption.CONFIRM, player.getUniqueId())) {
            new PayConfirmMenu(messages(), economy.payments(), settings.menu(),
                    player, target.uuid(), target.name(), amount).open();
        } else {
            economy.payments().settle(player, target.uuid(), target.name(), amount);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1 && CommandUtil.has(sender, Permissions.PAY)) {
            return CommandUtil.onlinePlayerNames(sender, args[0]);
        }
        return List.of();
    }
}
