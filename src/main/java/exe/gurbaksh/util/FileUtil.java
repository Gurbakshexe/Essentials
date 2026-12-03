package exe.gurbaksh.util;

import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * File helpers shared by everything that stores data.
 */
public final class FileUtil {

    private FileUtil() {
    }

    /** The folder that holds all data files of the plugin: {@code plugins/Essentials/Data}. */
    public static File dataFolder(Plugin plugin) {
        return new File(plugin.getDataFolder(), "Data");
    }

    /**
     * Moves a data file written by an earlier version into the Data folder (only when the new file
     * does not exist yet).
     */
    public static void migrate(File oldFile, File newFile) {
        if (!oldFile.isFile() || newFile.exists()) {
            return;
        }
        try {
            Files.createDirectories(newFile.getParentFile().toPath());
            Files.move(oldFile.toPath(), newFile.toPath());
        } catch (IOException ignored) {
            // the file stays where it is and the new location starts empty
        }
    }
}
