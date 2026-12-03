package exe.gurbaksh.command.economy;

import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.command.base.PlayerCommand;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.economy.EconomyManager;
import exe.gurbaksh.economy.account.PayOption;
import org.bukkit.entity.Player;

/** /payments, /payalerts and /payconfirm: each flips one {@link PayOption} for the sender. */
public final class PayToggleCommand extends PlayerCommand {

    private final EconomyManager economy;
    private final PayOption option;
    private final Message onMessage;
    private final Message offMessage;

    /**
     * @param onMessage  sent when the feature is on after the toggle
     * @param offMessage sent when the feature is off after the toggle
     */
    public PayToggleCommand(CommandContext context, EconomyManager economy, PayOption option,
                            String permission, Message onMessage, Message offMessage) {
        super(context, "paytoggle", permission);
        this.economy = economy;
        this.option = option;
        this.onMessage = onMessage;
        this.offMessage = offMessage;
    }

    @Override
    protected boolean execute(Player player, String label, String[] args) {
        boolean set = economy.preferences().toggle(option, player.getUniqueId());
        // BLOCKED and SILENT switch the feature off when set; CONFIRM switches it on.
        boolean featureOn = option == PayOption.CONFIRM ? set : !set;
        messages().send(player, featureOn ? onMessage : offMessage);
        return false;
    }
}
