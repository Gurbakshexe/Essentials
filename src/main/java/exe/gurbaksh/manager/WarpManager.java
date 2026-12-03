package exe.gurbaksh.manager;

import exe.gurbaksh.storage.Database;
import exe.gurbaksh.util.FileUtil;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.regex.Pattern;

/**
 * Warps created with /setwarp, stored in the {@code warps} table of {@code Data/data.db}. Names are case-insensitive.
 */
public final class WarpManager {

    private static final Pattern VALID_NAME = Pattern.compile("[A-Za-z0-9_-]{1,32}");

    private final Plugin plugin;
    private final Database database;
    private final File legacyFile;
    private final Map<String, Warp> warps = new ConcurrentHashMap<>();

    public WarpManager(Plugin plugin, Database database) {
        this.plugin = plugin;
        this.database = database;
        this.legacyFile = new File(FileUtil.dataFolder(plugin), "warps.yml");
        FileUtil.migrate(new File(plugin.getDataFolder(), "warps.yml"), legacyFile);
        load();
    }

    /** A saved warp with its name as it was typed when it was created. */
    public record Warp(String name, StoredLocation location) {
    }

    public static boolean isValidName(String name) {
        return VALID_NAME.matcher(name).matches();
    }

    public Optional<Warp> get(String name) {
        return Optional.ofNullable(warps.get(key(name)));
    }

    /** Creates the warp, or moves it when it already exists. */
    public void set(String name, Location location) {
        warps.put(key(name), new Warp(name, StoredLocation.of(location)));
        save();
    }

    /** @return true if the warp existed and was removed */
    public boolean delete(String name) {
        boolean removed = warps.remove(key(name)) != null;
        if (removed) {
            save();
        }
        return removed;
    }

    /** All warp names, sorted. */
    public List<String> names() {
        List<String> names = new ArrayList<>(warps.size());
        for (Warp warp : warps.values()) {
            names.add(warp.name());
        }
        names.sort(String.CASE_INSENSITIVE_ORDER);
        return names;
    }

    /** Warp names that start with the prefix, sorted. */
    public List<String> namesStartingWith(String prefix) {
        String lowered = prefix.toLowerCase(Locale.ROOT);
        List<String> matches = new ArrayList<>();
        for (String name : names()) {
            if (name.toLowerCase(Locale.ROOT).startsWith(lowered)) {
                matches.add(name);
            }
        }
        return matches;
    }

    private static String key(String name) {
        return name.toLowerCase(Locale.ROOT);
    }

    private void load() {
        try {
            database.execute(c -> {
                try (var st = c.createStatement();
                     ResultSet rs = st.executeQuery("SELECT name, world, x, y, z, yaw, pitch FROM warps")) {
                    while (rs.next()) {
                        String name = rs.getString(1);
                        warps.put(key(name), new Warp(name, new StoredLocation(rs.getString(2), rs.getDouble(3),
                                rs.getDouble(4), rs.getDouble(5), (float) rs.getDouble(6), (float) rs.getDouble(7))));
                    }
                }
                return null;
            });
        } catch (SQLException exception) {
            plugin.getLogger().log(Level.SEVERE, "Could not read the warps from data.db", exception);
        }
        if (warps.isEmpty() && legacyFile.isFile()) {
            importLegacyYaml();
        }
    }

    /** One-time import of the warps an earlier version kept in Data/warps.yml. */
    private void importLegacyYaml() {
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(legacyFile);
        ConfigurationSection section = yaml.getConfigurationSection("warps");
        if (section == null) {
            return;
        }
        for (String id : section.getKeys(false)) {
            ConfigurationSection entry = section.getConfigurationSection(id);
            StoredLocation location = StoredLocation.read(entry);
            if (location == null) {
                plugin.getLogger().warning("warps.yml: the warp '" + id + "' is incomplete and was skipped.");
                continue;
            }
            String name = entry.getString("name", id);
            warps.put(key(name), new Warp(name, location));
        }
        if (!warps.isEmpty()) {
            save();
        }
    }

    private void save() {
        try {
            database.transaction(c -> {
                try (var st = c.createStatement()) {
                    st.executeUpdate("DELETE FROM warps");
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO warps (key, name, world, x, y, z, yaw, pitch) VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
                    for (Warp warp : warps.values()) {
                        StoredLocation l = warp.location();
                        ps.setString(1, key(warp.name()));
                        ps.setString(2, warp.name());
                        ps.setString(3, l.world());
                        ps.setDouble(4, l.x());
                        ps.setDouble(5, l.y());
                        ps.setDouble(6, l.z());
                        ps.setDouble(7, l.yaw());
                        ps.setDouble(8, l.pitch());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                return null;
            });
        } catch (SQLException exception) {
            plugin.getLogger().log(Level.SEVERE, "Could not save the warps to data.db", exception);
        }
    }
}
