package exe.gurbaksh.economy.account;

import exe.gurbaksh.storage.Database;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Per-player {@link PayOption} switches, stored in the {@code pay_options} table of {@code Data/data.db}. */
public final class PayPreferences {
    private final Database database;
    private final File legacyFile;
    private final Logger logger;
    private final Map<PayOption, Set<UUID>> sets = new EnumMap<>(PayOption.class);
    private static final String IMPORTED_FLAG = "imported.pay-options-yml";
    private final AtomicBoolean dirty = new AtomicBoolean();

    public PayPreferences(Database database, File legacyFile, Logger logger) {
        this.database = database;
        this.legacyFile = legacyFile;
        this.logger = logger;
        for (PayOption option : PayOption.values()) {
            sets.put(option, ConcurrentHashMap.newKeySet());
        }
    }

    public boolean has(PayOption option, UUID player) {
        return sets.get(option).contains(player);
    }

    /** Flips the option and returns the new state (true = the option is now set). */
    public boolean toggle(PayOption option, UUID player) {
        Set<UUID> set = sets.get(option);
        // mark after the change: a save running right now could otherwise clear the flag and miss it
        boolean nowSet = !set.remove(player) && set.add(player);
        dirty.set(true);
        return nowSet;
    }

    public void load() {
        sets.values().forEach(Set::clear);
        try {
            database.execute(c -> {
                try (var st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT uuid, option FROM pay_options")) {
                    while (rs.next()) {
                        PayOption option = byKey(rs.getString(2));
                        if (option == null) {
                            continue;
                        }
                        try {
                            sets.get(option).add(UUID.fromString(rs.getString(1)));
                        } catch (IllegalArgumentException e) {
                            logger.warning("Skipping invalid UUID in data.db: " + rs.getString(1));
                        }
                    }
                }
                return null;
            });
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Could not read the pay options from data.db", e);
        }
        dirty.set(false);
        if (!sets.values().stream().allMatch(Set::isEmpty)) {
            database.setFlag(IMPORTED_FLAG);
        } else if (!database.flag(IMPORTED_FLAG)) {
            // only once: otherwise switching every option off would bring the old file back on restart
            importLegacyYaml();
        }
    }

    private static PayOption byKey(String key) {
        for (PayOption option : PayOption.values()) {
            if (option.key().equals(key)) {
                return option;
            }
        }
        return null;
    }

    /** One-time import of the switches an earlier version kept in Data/pay-options.yml. */
    private void importLegacyYaml() {
        if (legacyFile == null || !legacyFile.isFile()) {
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(legacyFile);
        for (PayOption option : PayOption.values()) {
            for (String value : yaml.getStringList(option.key())) {
                try {
                    sets.get(option).add(UUID.fromString(value));
                } catch (IllegalArgumentException e) {
                    logger.warning("Skipping invalid UUID in " + legacyFile.getName() + ": " + value);
                }
            }
        }
        save();
        if (!dirty.get()) {
            database.setFlag(IMPORTED_FLAG);
        }
    }

    public void saveIfDirty() {
        if (dirty.get()) {
            save();
        }
    }

    /** Writes every switch to data.db in one transaction. */
    public void save() {
        dirty.set(false);
        try {
            database.transaction(c -> {
                try (var st = c.createStatement()) {
                    st.executeUpdate("DELETE FROM pay_options");
                }
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO pay_options (uuid, option) VALUES (?, ?)")) {
                    for (PayOption option : PayOption.values()) {
                        for (UUID uuid : sets.get(option)) {
                            ps.setString(1, uuid.toString());
                            ps.setString(2, option.key());
                            ps.addBatch();
                        }
                    }
                    ps.executeBatch();
                }
                return null;
            });
        } catch (SQLException e) {
            dirty.set(true);
            logger.log(Level.SEVERE, "Could not save the pay options to data.db", e);
        }
    }
}
