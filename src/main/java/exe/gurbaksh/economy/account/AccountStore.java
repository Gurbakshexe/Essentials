package exe.gurbaksh.economy.account;

import exe.gurbaksh.storage.Database;

import java.io.File;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

/** All accounts, kept in memory and written to the {@code accounts} table of {@code Data/data.db}. */
public final class AccountStore {
    private final Database database;
    private final File legacyFile;
    private final Logger logger;
    private final Map<UUID, Account> accounts = new ConcurrentHashMap<>();
    private final Map<String, UUID> names = new ConcurrentHashMap<>();
    private final AtomicBoolean dirty = new AtomicBoolean();
    private static final String IMPORTED_FLAG = "imported.players-yml";
    private final Object transferLock = new Object();
    private volatile long startBalance;

    public AccountStore(Database database, File legacyFile, Logger logger) {
        this.database = database;
        this.legacyFile = legacyFile;
        this.logger = logger;
    }

    /** Balance given to accounts created from now on. */
    public void setStartBalance(long startBalance) {
        this.startBalance = Math.max(0, startBalance);
    }

    public Optional<Account> find(UUID uuid) {
        return Optional.ofNullable(accounts.get(uuid));
    }

    public Optional<Account> findByName(String name) {
        if (name == null || name.isEmpty()) {
            return Optional.empty();
        }
        String key = name.toLowerCase(Locale.ROOT);
        UUID id = names.get(key);
        if (id != null) {
            Account account = accounts.get(id);
            if (account != null) {
                return Optional.of(account);
            }
        }
        // the names index covers every account (load, creation and renames keep it current)
        return Optional.empty();
    }

    /** Returns the account, creating it (with the start balance) if the player has none yet. */
    public Account getOrCreate(UUID uuid, String name) {
        String safeName = name == null ? "" : name;
        boolean[] created = new boolean[1];
        Account account = accounts.computeIfAbsent(uuid, id -> {
            created[0] = true;
            return new Account(id, safeName, startBalance);
        });
        if (created[0]) {
            account.markDirty();
            dirty.set(true);
        }
        if (!safeName.isEmpty()) {
            if (!safeName.equals(account.name())) {
                if (!account.name().isEmpty()) {
                    names.remove(account.name().toLowerCase(Locale.ROOT), uuid);
                }
                account.rename(safeName);
                dirty.set(true);
            }
            UUID previousOwner = names.put(safeName.toLowerCase(Locale.ROOT), uuid);
            if (previousOwner != null && !previousOwner.equals(uuid)) {
                // another player used this name before: it no longer belongs to their account
                Account previous = accounts.get(previousOwner);
                if (previous != null && previous.name().equalsIgnoreCase(safeName)) {
                    previous.rename("");
                    previous.markDirty();
                    dirty.set(true);
                }
            }
        }
        return account;
    }

    /** Moves money atomically. Returns false (and changes nothing) if the sender cannot afford it. */
    public boolean transfer(Account from, Account to, long amount) {
        synchronized (transferLock) {
            // refuse instead of silently destroying the part that would go over the cap
            if (amount < 0 || (from != to && to.balance() > Account.MAX_BALANCE - amount) || !from.withdraw(amount)) {
                return false;
            }
            to.deposit(amount);
        }
        markDirty();
        return true;
    }

    public void markDirty() {
        dirty.set(true);
    }

    public void load() {
        accounts.clear();
        names.clear();
        try {
            database.execute(c -> {
                try (var st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT uuid, name, money FROM accounts")) {
                    while (rs.next()) {
                        try {
                            UUID uuid = UUID.fromString(rs.getString(1));
                            String name = rs.getString(2);
                            accounts.put(uuid, new Account(uuid, name, rs.getLong(3)));
                            if (name != null && !name.isEmpty()) {
                                names.put(name.toLowerCase(Locale.ROOT), uuid);
                            }
                        } catch (IllegalArgumentException e) {
                            logger.warning("Skipping invalid UUID in data.db: " + rs.getString(1));
                        }
                    }
                }
                return null;
            });
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Could not read the accounts from data.db", e);
        }
        dirty.set(false);
        if (!accounts.isEmpty()) {
            database.setFlag(IMPORTED_FLAG);
        } else if (!database.flag(IMPORTED_FLAG)) {
            importLegacyYaml();
        }
    }

    /** One-time import of the balances an earlier version kept in Data/players.yml. */
    private void importLegacyYaml() {
        if (legacyFile == null || !legacyFile.isFile()) {
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(legacyFile);
        ConfigurationSection players = yaml.getConfigurationSection("players");
        if (players == null) {
            return;
        }
        for (String key : players.getKeys(false)) {
            ConfigurationSection entry = players.getConfigurationSection(key);
            if (entry == null) {
                continue;
            }
            try {
                UUID uuid = UUID.fromString(key);
                String name = entry.getString("name", "");
                long money = (long) Math.floor(Math.max(0, entry.getDouble("money", 0)));
                Account imported = new Account(uuid, name, money);
                imported.markDirty();
                accounts.put(uuid, imported);
                if (!name.isEmpty()) {
                    names.put(name.toLowerCase(Locale.ROOT), uuid);
                }
            } catch (IllegalArgumentException e) {
                logger.warning("Skipping invalid UUID in " + legacyFile.getName() + ": " + key);
            }
        }
        save();
        if (!dirty.get()) {
            database.setFlag(IMPORTED_FLAG);
            logger.info("Imported " + accounts.size() + " accounts from " + legacyFile.getName() + " into data.db.");
        }
    }

    /**
     * Writes the changed accounts. Every account carries its own dirty flag, so this scans them too:
     * a balance changed through {@link Account} without {@link #markDirty()} is never lost.
     */
    public void saveIfDirty() {
        if (dirty.get() || accounts.values().stream().anyMatch(Account::isDirty)) {
            save();
        }
    }

    /** Writes the accounts that changed since the last save (insert or update) in one transaction. */
    public void save() {
        dirty.set(false);
        List<Account> changed = new ArrayList<>();
        for (Account account : accounts.values()) {
            if (account.isDirty()) {
                changed.add(account);
            }
        }
        if (changed.isEmpty()) {
            return;
        }
        try {
            database.transaction(c -> {
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO accounts (uuid, name, money) VALUES (?, ?, ?) "
                                + "ON CONFLICT(uuid) DO UPDATE SET name = excluded.name, money = excluded.money")) {
                    for (Account account : changed) {
                        // clear first: a change made while writing re-marks the account for the next save
                        account.clearDirty();
                        ps.setString(1, account.uuid().toString());
                        ps.setString(2, account.name());
                        ps.setLong(3, account.balance());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                return null;
            });
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Could not save the accounts to data.db", e);
            for (Account account : changed) {
                account.markDirty();
            }
            dirty.set(true);
        }
    }
}
