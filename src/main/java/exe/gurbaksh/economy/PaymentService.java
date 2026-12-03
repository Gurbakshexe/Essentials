package exe.gurbaksh.economy;

import exe.gurbaksh.config.EconomySettings;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.config.Messages;
import exe.gurbaksh.config.Settings;
import exe.gurbaksh.economy.account.Account;
import exe.gurbaksh.economy.account.AccountStore;
import exe.gurbaksh.economy.account.PayOption;
import exe.gurbaksh.economy.account.PayPreferences;
import exe.gurbaksh.util.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.UUID;

/** Player-to-player payments. */
public final class PaymentService {

    private final Plugin plugin;
    private final Settings settings;
    private final Messages messages;
    private final AccountStore accounts;
    private final PayPreferences preferences;

    PaymentService(Plugin plugin, Settings settings, Messages messages, AccountStore accounts, PayPreferences preferences) {
        this.plugin = plugin;
        this.settings = settings;
        this.messages = messages;
        this.accounts = accounts;
        this.preferences = preferences;
    }

    /**
     * Sends money from the player to the target and tells both sides. Re-checks the rules, because
     * on the confirmation screen they may have changed since the command was typed.
     * Must be called on the sender's thread.
     */
    public void settle(Player sender, UUID targetId, String targetName, long amount) {
        EconomySettings economy = settings.economy();
        if (!economy.payEnabled()) {
            messages.send(sender, Message.ECO_PAY_DISABLED);
            return;
        }
        if (amount < economy.payMinimum()) {
            messages.send(sender, Message.ECO_PAY_TOO_SMALL, "%minimum%", Amounts.format(economy.payMinimum()));
            return;
        }
        if (preferences.has(PayOption.BLOCKED, targetId)) {
            messages.send(sender, Message.ECO_PAY_BLOCKED, "%player%", targetName);
            return;
        }

        Account from = accounts.getOrCreate(sender.getUniqueId(), sender.getName());
        Account to = accounts.getOrCreate(targetId, targetName);

        if (!accounts.transfer(from, to, amount)) {
            messages.send(sender, Message.ECO_PAY_INSUFFICIENT, "%balance%", Amounts.format(from.balance()));
            return;
        }

        messages.send(sender, Message.ECO_PAY_SENT, "%player%", to.name(), "%amount%", Amounts.format(amount));

        Player receiver = Bukkit.getPlayer(targetId);
        if (receiver != null && !preferences.has(PayOption.SILENT, targetId)) {
            String senderName = sender.getName();
            // The receiver may live in another Folia region, so message them on their own thread.
            Tasks.runOnEntity(plugin, receiver, () -> messages.send(receiver, Message.ECO_PAY_RECEIVED,
                    "%player%", senderName, "%amount%", Amounts.format(amount)));
        }
    }
}
