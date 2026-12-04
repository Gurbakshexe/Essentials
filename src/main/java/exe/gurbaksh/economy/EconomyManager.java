package exe.gurbaksh.economy;


import exe.gurbaksh.config.Messages;
import exe.gurbaksh.config.Settings;
import exe.gurbaksh.economy.account.Account;
import exe.gurbaksh.economy.account.AccountStore;
import exe.gurbaksh.economy.account.PayPreferences;
import exe.gurbaksh.economy.hook.PlaceholderHook;
import exe.gurbaksh.economy.hook.VaultHook;
import exe.gurbaksh.storage.Database;
import exe.gurbaksh.util.FileUtil;
import exe.gurbaksh.util.PlayerNames;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.Optional;

/**
 * Owns everything of the economy: accounts, pay switches, payments, the periodic save and the
 * Vault / PlaceholderAPI hooks (both optional).
 */
public final class EconomyManager {

    private final Plugin plugin;
    private final Settings settings;
    private final AccountStore accounts;
    private final PayPreferences preferences;
    private final PaymentService payments;

    private ScheduledTask saveTask;
    private int scheduledInterval = -1;
    private Runnable vaultUnhook = () -> { };
    private Runnable placeholderUnhook = () -> { };

    public EconomyManager(Plugin plugin, Settings settings, Messages messages, Database database) {
        this.plugin = plugin;
        this.settings = settings;

        File dataDir = FileUtil.dataFolder(plugin);
        for (String name : new String[]{"players.yml", "pay-options.yml"}) {
            FileUtil.migrate(new File(plugin.getDataFolder(), "economy/" + name), new File(dataDir, name));
        }
        importLegacyData(dataDir);
        this.accounts = new AccountStore(database, new File(dataDir, "players.yml"), plugin.getLogger());
        this.accounts.setStartBalance(settings.economy().startBalance());
        this.accounts.load();
        this.preferences = new PayPreferences(database, new File(dataDir, "pay-options.yml"), plugin.getLogger());
        this.preferences.load();
        this.payments = new PaymentService(plugin, settings, messages, accounts, preferences);
    }

    public Plugin plugin() {
        return plugin;
    }

    public AccountStore accounts() {
        return accounts;
    }

    public PayPreferences preferences() {
        return preferences;
    }

    public PaymentService payments() {
        return payments;
    }

    /** Hooks into Vault and PlaceholderAPI when they are installed and starts the periodic save. */
    public void start() {
        if (Bukkit.getPluginManager().getPlugin("Vault") != null) {
            try {
                vaultUnhook = VaultHook.register(this);
                plugin.getLogger().info("Registered as the Vault economy provider.");
            } catch (LinkageError | RuntimeException exception) {
                plugin.getLogger().log(Level.WARNING, "Vault is installed but the economy could not be registered with it.", exception);
            }
        }
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            try {
                placeholderUnhook = PlaceholderHook.register(this);
            } catch (LinkageError | RuntimeException exception) {
                plugin.getLogger().log(Level.WARNING, "PlaceholderAPI is installed but the %economy_*% placeholders could not be registered.", exception);
            }
        }
        scheduleSave();
    }

    /** Applies changed settings (start balance, save interval). Called by /essentials reload. */
    public void reload() {
        accounts.setStartBalance(settings.economy().startBalance());
        scheduleSave();
    }

    /** Stops the hooks and the save task and writes everything to disk. */
    public void shutdown() {
        if (saveTask != null) {
            saveTask.cancel();
            saveTask = null;
        }
        placeholderUnhook.run();
        vaultUnhook.run();
        accounts.save();
        preferences.save();
    }

    /** Finds a stored account by name, falling back to a player who is online right now. */
    public Account findAccount(String name) {
        return accounts.findByName(name)
                .or(() -> Optional.ofNullable(PlayerNames.withBedrockPrefix(name)).flatMap(accounts::findByName))
                .orElseGet(() -> {
            Player online = PlayerNames.findOnline(name);
            return online == null ? null : accounts.getOrCreate(online.getUniqueId(), online.getName());
        });
    }

    private void scheduleSave() {
        int interval = settings.economy().saveIntervalSeconds();
        if (saveTask != null && interval == scheduledInterval) {
            return;
        }
        if (saveTask != null) {
            saveTask.cancel();
        }
        scheduledInterval = interval;
        // the write happens off the main thread and is skipped when nothing changed
        saveTask = plugin.getServer().getAsyncScheduler().runAtFixedRate(plugin, task -> {
            accounts.saveIfDirty();
            preferences.saveIfDirty();
        }, interval, interval, TimeUnit.SECONDS);
    }

    /** Copies the data of the old stand-alone Economy plugin the first time, so balances carry over. */
    private void importLegacyData(File dataDir) {
        File target = new File(dataDir, "players.yml");
        File parent = plugin.getDataFolder().getParentFile();
        if (target.exists() || parent == null) {
            return;
        }
        File legacyDir = new File(parent, "Economy/data");
        try {
            boolean imported = false;
            for (String name : new String[]{"players.yml", "pay-options.yml"}) {
                File source = new File(legacyDir, name);
                File destination = new File(dataDir, name);
                if (source.isFile() && !destination.exists()) {
                    Files.createDirectories(dataDir.toPath());
                    Files.copy(source.toPath(), destination.toPath());
                    imported = true;
                }
            }
            if (imported) {
                plugin.getLogger().info("Imported the balances of the old Economy plugin (plugins/Economy/data).");
            }
        } catch (IOException exception) {
            plugin.getLogger().log(Level.WARNING, "Could not import the data of the old Economy plugin.", exception);
        }
    }
}
