package exe.gurbaksh.storage;

import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;

/**
 * The single SQLite database of the plugin: {@code plugins/Essentials/Data/data.db}.
 * Accounts, pay switches, warps and the spawn all live in this one file.
 * The SQLite driver is bundled with Paper / Folia, so nothing has to be shaded.
 */
public final class Database implements AutoCloseable {

    private final Plugin plugin;
    private final File file;
    private final Object lock = new Object();
    private Connection connection;

    public Database(Plugin plugin) {
        this.plugin = plugin;
        this.file = new File(new File(plugin.getDataFolder(), "Data"), "data.db");
    }

    public File file() {
        return file;
    }

    /** Creates the Data folder and data.db when missing, opens the file and creates the tables. */
    public void open() throws SQLException, IOException {
        Files.createDirectories(file.getParentFile().toPath());
        try {
            // the driver ships with Paper/Folia; loading it by name does not depend on ServiceLoader visibility
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException missing) {
            throw new SQLException("The SQLite driver is not available on this server", missing);
        }
        synchronized (lock) {
            connection = DriverManager.getConnection("jdbc:sqlite:" + file.getAbsolutePath());
            try (Statement st = connection.createStatement()) {
                st.execute("PRAGMA busy_timeout=5000");
                st.execute("PRAGMA journal_mode=DELETE"); // no -wal / -shm side files: data.db is the only file
                st.execute("PRAGMA synchronous=FULL");
                st.execute("CREATE TABLE IF NOT EXISTS accounts ("
                        + "uuid TEXT PRIMARY KEY, name TEXT NOT NULL, money INTEGER NOT NULL)");
                st.execute("CREATE TABLE IF NOT EXISTS pay_options ("
                        + "uuid TEXT NOT NULL, option TEXT NOT NULL, PRIMARY KEY (uuid, option))");
                st.execute("CREATE TABLE IF NOT EXISTS warps ("
                        + "key TEXT PRIMARY KEY, name TEXT NOT NULL, world TEXT NOT NULL, "
                        + "x REAL NOT NULL, y REAL NOT NULL, z REAL NOT NULL, yaw REAL NOT NULL, pitch REAL NOT NULL)");
                st.execute("CREATE TABLE IF NOT EXISTS meta (key TEXT PRIMARY KEY, value TEXT NOT NULL)");
                st.execute("CREATE TABLE IF NOT EXISTS spawn ("
                        + "id INTEGER PRIMARY KEY CHECK (id = 1), world TEXT NOT NULL, "
                        + "x REAL NOT NULL, y REAL NOT NULL, z REAL NOT NULL, yaw REAL NOT NULL, pitch REAL NOT NULL)");
            }
        }
    }

    /** A unit of work on the connection. */
    @FunctionalInterface
    public interface Work<T> {
        T run(Connection connection) throws SQLException;
    }

    /** Runs the work on the shared connection (one thread at a time). */
    public <T> T execute(Work<T> work) throws SQLException {
        synchronized (lock) {
            if (connection == null) {
                throw new SQLException("The database is not open");
            }
            return work.run(connection);
        }
    }

    /** Runs the work inside one transaction: all of it is written, or none of it. */
    public void transaction(Work<Void> work) throws SQLException {
        synchronized (lock) {
            if (connection == null) {
                throw new SQLException("The database is not open");
            }
            boolean auto = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                work.run(connection);
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException ignored) {
                    // the original error is the one that matters
                }
                throw e;
            } finally {
                connection.setAutoCommit(auto);
            }
        }
    }

    /** True if the one-time marker (for example "the old YAML file was imported") is set. Errors count as set. */
    public boolean flag(String key) {
        try {
            return execute(c -> {
                try (var ps = c.prepareStatement("SELECT 1 FROM meta WHERE key = ?")) {
                    ps.setString(1, key);
                    try (var rs = ps.executeQuery()) {
                        return rs.next();
                    }
                }
            });
        } catch (SQLException e) {
            plugin.getLogger().log(Level.WARNING, "Could not read '" + key + "' from data.db", e);
            return true;
        }
    }

    /** Sets a one-time marker. */
    public void setFlag(String key) {
        try {
            execute(c -> {
                try (var ps = c.prepareStatement("INSERT OR REPLACE INTO meta (key, value) VALUES (?, '1')")) {
                    ps.setString(1, key);
                    ps.executeUpdate();
                }
                return null;
            });
        } catch (SQLException e) {
            plugin.getLogger().log(Level.WARNING, "Could not write '" + key + "' to data.db", e);
        }
    }

    @Override
    public void close() {
        synchronized (lock) {
            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException e) {
                    plugin.getLogger().log(Level.WARNING, "Could not close data.db", e);
                }
                connection = null;
            }
        }
    }
}
