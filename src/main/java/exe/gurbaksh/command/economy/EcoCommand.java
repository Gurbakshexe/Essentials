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

import java.util.List;
import java.util.Locale;
import java.util.OptionalLong;

/** /eco &lt;give|take|set&gt; &lt;player&gt; &lt;amount&gt; - administrators only. (Reloading is done with /essentials reload.) */
public final class EcoCommand extends BaseCommand {

    private static final List<String> ACTIONS = List.of("give", "take", "set");

    private final EconomyManager economy;

    public EcoCommand(CommandContext context, EconomyManager economy) {
        super(context);
        this.economy = economy;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!checkPermission(sender, Permissions.ECO)) {
            return true;
        }

        String action = args.length > 0 ? args[0].toLowerCase(Locale.ROOT) : "";
        if (args.length < 3 || !ACTIONS.contains(action)) {
            messages().send(sender, Message.ECO_USAGE);
            return true;
        }

        Account target = economy.findAccount(args[1]);
        if (target == null) {
            messages().send(sender, Message.ECO_UNKNOWN_PLAYER, "%player%", args[1]);
            return true;
        }
        OptionalLong parsed = Amounts.parse(args[2]);
        if (parsed.isEmpty()) {
            messages().send(sender, Message.ECO_INVALID_AMOUNT, "%input%", args[2]);
            return true;
        }
        long amount = parsed.getAsLong();

        switch (action) {
            case "give" -> target.deposit(amount);
            case "take" -> {
                // withdraw() is atomic and refuses (changing nothing) if the balance is too low
                if (!target.withdraw(amount)) {
                    messages().send(sender, Message.ECO_TAKE_INSUFFICIENT, "%player%", target.name(),
                            "%amount%", Amounts.format(amount), "%balance%", Amounts.format(target.balance()));
                    return true;
                }
            }
            default -> target.set(amount);
        }
        economy.accounts().markDirty();
        messages().send(sender, Message.ECO_RESULT,
                "%player%", target.name(), "%balance%", Amounts.format(target.balance()));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!CommandUtil.has(sender, Permissions.ECO)) {
            return List.of();
        }
        if (args.length == 1) {
            String partial = args[0].toLowerCase(Locale.ROOT);
            return ACTIONS.stream().filter(option -> option.startsWith(partial)).toList();
        }
        if (args.length == 2) {
            return CommandUtil.onlinePlayerNames(sender, args[1]);
        }
        return List.of();
    }
}
