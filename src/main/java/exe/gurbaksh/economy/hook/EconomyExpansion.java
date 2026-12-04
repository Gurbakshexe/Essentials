package exe.gurbaksh.economy.hook;

import exe.gurbaksh.util.PlayerNames;
import exe.gurbaksh.economy.Amounts;
import exe.gurbaksh.economy.EconomyManager;
import exe.gurbaksh.economy.account.Account;
import java.util.Optional;
import java.util.function.LongFunction;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

/**
 * PlaceholderAPI placeholders:
 * {@code %economy_raw%}, {@code %economy_formatted%} for the viewing player, and
 * {@code %economy_raw_<name>%}, {@code %economy_formatted_<name>%} for a named player.
 */
public final class EconomyExpansion extends PlaceholderExpansion {
    private final EconomyManager economy;

    EconomyExpansion(EconomyManager economy) {
        this.economy = economy;
    }

    @Override
    public String getIdentifier() {
        return "economy";
    }

    @Override
    public String getAuthor() {
        return "Gurbaksh";
    }

    @Override
    public String getVersion() {
        return economy.plugin().getPluginMeta().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        if (params == null || params.isBlank()) {
            return null;
        }
        String p = params.trim();
        if (p.equalsIgnoreCase("raw")) {
            return own(player, Long::toString);
        }
        if (p.equalsIgnoreCase("formatted") || p.equalsIgnoreCase("format")) {
            return own(player, Amounts::format);
        }
        if (startsWith(p, "raw_")) {
            return named(p.substring(4), Long::toString);
        }
        if (startsWith(p, "formatted_")) {
            return named(p.substring(10), Amounts::format);
        }
        if (startsWith(p, "format_")) {
            return named(p.substring(7), Amounts::format);
        }
        return null;
    }

    private static boolean startsWith(String text, String prefix) {
        return text.regionMatches(true, 0, prefix, 0, prefix.length());
    }

    private String own(OfflinePlayer player, LongFunction<String> view) {
        if (player == null) {
            return view.apply(0);
        }
        long balance = economy.accounts().find(player.getUniqueId()).map(Account::balance).orElse(0L);
        return view.apply(balance);
    }

    private String named(String rawName, LongFunction<String> view) {
        String name = rawName.trim();
        if (name.isEmpty()) {
            return null;
        }
        Optional<Account> account = economy.accounts().findByName(name);
        if (account.isEmpty() && PlayerNames.withBedrockPrefix(name) != null) {
            account = economy.accounts().findByName(PlayerNames.withBedrockPrefix(name));
        }
        if (account.isEmpty()) {
            Player online = PlayerNames.findOnline(name);
            account = online == null ? Optional.empty() : economy.accounts().find(online.getUniqueId());
        }
        return account.map(a -> view.apply(a.balance())).orElse(null);
    }
}
