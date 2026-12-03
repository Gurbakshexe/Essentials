package exe.gurbaksh.manager;

import exe.gurbaksh.storage.Database;
import exe.gurbaksh.util.FileUtil;
import org.bukkit.Location;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.logging.Level;

/**
 * The server spawn set with /setspawn, stored in the {@code spawn} table of {@code Data/data.db}.
 */
public final class SpawnManager {

    private final Plugin plugin;
    private final Database database;
    private final File legacyFile;
    private volatile StoredLocation spawn;

    public SpawnManager(Plugin plugin, Database database) {
        this.plugin = plugin;
        this.database = database;
        this.legacyFile = new File(FileUtil.dataFolder(plugin), "spawn.yml");
        FileUtil.migrate(new File(plugin.getDataFolder(), "spawn.yml"), legacyFile);
        load();
    }

    public Optional<StoredLocation> get() {
        return Optional.ofNullable(spawn);
    }

    public void set(Location location) {
        this.spawn = StoredLocation.of(location);
        save();
    }

    /** @return true if a spawn existed and was removed */
    public boolean delete() {
        boolean existed = spawn != null;
        spawn = null;
        if (existed) {
            save();
        }
        return existed;
    }

    private void load() {
        try {
            this.spawn = database.execute(c -> {
                try (var st = c.createStatement();
                     ResultSet rs = st.executeQuery("SELECT world, x, y, z, yaw, pitch FROM spawn WHERE id = 1")) {
                    if (rs.next()) {
                        return new StoredLocation(rs.getString(1), rs.getDouble(2), rs.getDouble(3), rs.getDouble(4),
                                (float) rs.getDouble(5), (float) rs.getDouble(6));
                    }
                }
                return null;
            });
        } catch (SQLException exception) {
            plugin.getLogger().log(Level.SEVERE, "Could not read the spawn from data.db", exception);
        }
        if (spawn == null && legacyFile.isFile()) {
            YamlConfiguration yaml = YamlConfiguration.loadConfiguration(legacyFile);
            this.spawn = StoredLocation.read(yaml.getConfigurationSection("spawn"));
            if (spawn != null) {
                save();
            }
        }
    }

    private void save() {
        StoredLocation current = spawn;
        try {
            database.transaction(c -> {
                try (var st = c.createStatement()) {
                    st.executeUpdate("DELETE FROM spawn");
                }
                if (current != null) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO spawn (id, world, x, y, z, yaw, pitch) VALUES (1, ?, ?, ?, ?, ?, ?)")) {
                        ps.setString(1, current.world());
                        ps.setDouble(2, current.x());
                        ps.setDouble(3, current.y());
                        ps.setDouble(4, current.z());
                        ps.setDouble(5, current.yaw());
                        ps.setDouble(6, current.pitch());
                        ps.executeUpdate();
                    }
                }
                return null;
            });
        } catch (SQLException exception) {
            plugin.getLogger().log(Level.SEVERE, "Could not save the spawn to data.db", exception);
        }
    }
}
