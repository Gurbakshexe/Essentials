package exe.gurbaksh.economy.hook;

import exe.gurbaksh.economy.Amounts;
import exe.gurbaksh.util.PlayerNames;
import exe.gurbaksh.economy.EconomyManager;
import exe.gurbaksh.economy.account.Account;
import exe.gurbaksh.economy.account.AccountStore;
import java.util.List;
import java.util.Optional;
import net.milkbowl.vault.economy.EconomyResponse;
import net.milkbowl.vault.economy.EconomyResponse.ResponseType;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

/**
 * Vault economy backed by {@link AccountStore}. Balances are whole numbers:
 * charges are rounded up (a 0.5 price is never free), payouts rounded down. Only one account
 * exists per player, so the world-name overloads simply ignore the world.
 */
public final class VaultProvider implements net.milkbowl.vault.economy.Economy {
    private final EconomyManager economy;

    VaultProvider(EconomyManager economy) {
        this.economy = economy;
    }

    // ---- account lookup -------------------------------------------------

    private Optional<Account> existing(OfflinePlayer player) {
        return economy.accounts().find(player.getUniqueId());
    }

    private Account ensure(OfflinePlayer player) {
        return economy.accounts().getOrCreate(player.getUniqueId(), player.getName());
    }

    /** Cached lookup only: an unknown name must never trigger a blocking web request to Mojang. */
    private OfflinePlayer offline(String name) {
        return name == null ? null : Bukkit.getOfflinePlayerIfCached(name);
    }

    /** Stored account by name, also trying the Bedrock (Floodgate) prefix. */
    private Optional<Account> byName(String name) {
        Optional<Account> found = economy.accounts().findByName(name);
        String bedrock = PlayerNames.withBedrockPrefix(name);
        return found.isPresent() || bedrock == null ? found : economy.accounts().findByName(bedrock);
    }

    private Optional<Account> existing(String name) {
        Optional<Account> byName = byName(name);
        if (byName.isPresent()) {
            return byName;
        }
        OfflinePlayer player = offline(name);
        return player == null ? Optional.empty() : existing(player);
    }

    private Account ensure(String name) {
        Optional<Account> byName = byName(name);
        if (byName.isPresent()) {
            return byName.get();
        }
        OfflinePlayer player = offline(name);
        return player == null ? null : ensure(player);
    }

    // ---- general --------------------------------------------------------

    @Override
    public boolean isEnabled() {
        return economy.plugin().isEnabled();
    }

    @Override
    public String getName() {
        return "Economy";
    }

    @Override
    public boolean hasBankSupport() {
        return false;
    }

    @Override
    public int fractionalDigits() {
        return 0;
    }

    @Override
    public String format(double amount) {
        return "$" + Amounts.floor(amount);
    }

    @Override
    public String currencyNamePlural() {
        return "$";
    }

    @Override
    public String currencyNameSingular() {
        return "$";
    }

    // ---- accounts -------------------------------------------------------

    @Override
    public boolean hasAccount(String playerName) {
        return existing(playerName).isPresent();
    }

    @Override
    public boolean hasAccount(OfflinePlayer player) {
        return existing(player).isPresent();
    }

    @Override
    public boolean hasAccount(String playerName, String worldName) {
        return hasAccount(playerName);
    }

    @Override
    public boolean hasAccount(OfflinePlayer player, String worldName) {
        return hasAccount(player);
    }

    @Override
    public boolean createPlayerAccount(String playerName) {
        boolean isNew = !hasAccount(playerName);
        return ensure(playerName) != null && isNew;
    }

    @Override
    public boolean createPlayerAccount(OfflinePlayer player) {
        boolean isNew = !hasAccount(player);
        ensure(player);
        return isNew;
    }

    @Override
    public boolean createPlayerAccount(String playerName, String worldName) {
        return createPlayerAccount(playerName);
    }

    @Override
    public boolean createPlayerAccount(OfflinePlayer player, String worldName) {
        return createPlayerAccount(player);
    }

    // ---- balance --------------------------------------------------------

    @Override
    public double getBalance(String playerName) {
        return existing(playerName).map(Account::balance).orElse(0L);
    }

    @Override
    public double getBalance(OfflinePlayer player) {
        return existing(player).map(Account::balance).orElse(0L);
    }

    @Override
    public double getBalance(String playerName, String world) {
        return getBalance(playerName);
    }

    @Override
    public double getBalance(OfflinePlayer player, String world) {
        return getBalance(player);
    }

    @Override
    public boolean has(String playerName, double amount) {
        return getBalance(playerName) >= amount;
    }

    @Override
    public boolean has(OfflinePlayer player, double amount) {
        return getBalance(player) >= amount;
    }

    @Override
    public boolean has(String playerName, String worldName, double amount) {
        return has(playerName, amount);
    }

    @Override
    public boolean has(OfflinePlayer player, String worldName, double amount) {
        return has(player, amount);
    }

    // ---- withdraw / deposit --------------------------------------------

    private EconomyResponse withdraw(Account account, double amount) {
        if (account == null) {
            return new EconomyResponse(0, 0, ResponseType.FAILURE, "Unknown player");
        }
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount < 0) {
            return new EconomyResponse(0, account.balance(), ResponseType.FAILURE, "Amount must be positive");
        }
        long whole = Amounts.ceil(amount);
        if (!account.withdraw(whole)) {
            return new EconomyResponse(0, account.balance(), ResponseType.FAILURE, "Insufficient funds");
        }
        economy.accounts().markDirty();
        return new EconomyResponse(whole, account.balance(), ResponseType.SUCCESS, null);
    }

    private EconomyResponse deposit(Account account, double amount) {
        if (account == null) {
            return new EconomyResponse(0, 0, ResponseType.FAILURE, "Unknown player");
        }
        if (Double.isNaN(amount) || amount < 0) {
            return new EconomyResponse(0, account.balance(), ResponseType.FAILURE, "Amount must be positive");
        }
        if (Double.isInfinite(amount)) {
            return new EconomyResponse(0, account.balance(), ResponseType.FAILURE, "Amount must be finite");
        }
        long whole = account.deposit(Amounts.floor(amount));
        economy.accounts().markDirty();
        return new EconomyResponse(whole, account.balance(), ResponseType.SUCCESS, null);
    }

    @Override
    public EconomyResponse withdrawPlayer(String playerName, double amount) {
        return withdraw(ensure(playerName), amount);
    }

    @Override
    public EconomyResponse withdrawPlayer(OfflinePlayer player, double amount) {
        return withdraw(ensure(player), amount);
    }

    @Override
    public EconomyResponse withdrawPlayer(String playerName, String worldName, double amount) {
        return withdrawPlayer(playerName, amount);
    }

    @Override
    public EconomyResponse withdrawPlayer(OfflinePlayer player, String worldName, double amount) {
        return withdrawPlayer(player, amount);
    }

    @Override
    public EconomyResponse depositPlayer(String playerName, double amount) {
        return deposit(ensure(playerName), amount);
    }

    @Override
    public EconomyResponse depositPlayer(OfflinePlayer player, double amount) {
        return deposit(ensure(player), amount);
    }

    @Override
    public EconomyResponse depositPlayer(String playerName, String worldName, double amount) {
        return depositPlayer(playerName, amount);
    }

    @Override
    public EconomyResponse depositPlayer(OfflinePlayer player, String worldName, double amount) {
        return depositPlayer(player, amount);
    }

    // ---- banks (not supported) -----------------------------------------

    private EconomyResponse noBanks() {
        return new EconomyResponse(0, 0, ResponseType.NOT_IMPLEMENTED, "Banks are not supported");
    }

    @Override
    public EconomyResponse createBank(String name, String player) {
        return noBanks();
    }

    @Override
    public EconomyResponse createBank(String name, OfflinePlayer player) {
        return noBanks();
    }

    @Override
    public EconomyResponse deleteBank(String name) {
        return noBanks();
    }

    @Override
    public EconomyResponse bankBalance(String name) {
        return noBanks();
    }

    @Override
    public EconomyResponse bankHas(String name, double amount) {
        return noBanks();
    }

    @Override
    public EconomyResponse bankWithdraw(String name, double amount) {
        return noBanks();
    }

    @Override
    public EconomyResponse bankDeposit(String name, double amount) {
        return noBanks();
    }

    @Override
    public EconomyResponse isBankOwner(String name, String playerName) {
        return noBanks();
    }

    @Override
    public EconomyResponse isBankOwner(String name, OfflinePlayer player) {
        return noBanks();
    }

    @Override
    public EconomyResponse isBankMember(String name, String playerName) {
        return noBanks();
    }

    @Override
    public EconomyResponse isBankMember(String name, OfflinePlayer player) {
        return noBanks();
    }

    @Override
    public List<String> getBanks() {
        return List.of();
    }
}
