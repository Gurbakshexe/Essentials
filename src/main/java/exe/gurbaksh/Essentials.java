package exe.gurbaksh;

import exe.gurbaksh.command.admin.AnnouncementCommand;
import exe.gurbaksh.command.admin.EssentialsCommand;
import exe.gurbaksh.command.admin.InvseeCommand;
import exe.gurbaksh.command.base.CommandContext;
import exe.gurbaksh.command.economy.BalanceCommand;
import exe.gurbaksh.command.economy.EcoCommand;
import exe.gurbaksh.command.economy.PayCommand;
import exe.gurbaksh.command.economy.PayToggleCommand;
import exe.gurbaksh.command.world.TimeCommand;
import exe.gurbaksh.command.world.WeatherCommand;
import exe.gurbaksh.command.item.HatCommand;
import exe.gurbaksh.command.item.ItemRenameCommand;
import exe.gurbaksh.command.item.RepairCommand;
import exe.gurbaksh.command.menu.MenuCommand;
import exe.gurbaksh.command.movement.BackCommand;
import exe.gurbaksh.command.movement.FlyCommand;
import exe.gurbaksh.command.movement.FlySpeedCommand;
import exe.gurbaksh.command.movement.WalkSpeedCommand;
import exe.gurbaksh.command.player.ClearCommand;
import exe.gurbaksh.command.player.DisposalCommand;
import exe.gurbaksh.command.player.EnderChestCommand;
import exe.gurbaksh.command.player.MessageCommand;
import exe.gurbaksh.command.player.MessageToggleCommand;
import exe.gurbaksh.command.player.FeedCommand;
import exe.gurbaksh.command.player.GameModeCommand;
import exe.gurbaksh.command.player.GameModeSwitchCommand;
import exe.gurbaksh.command.player.HealCommand;
import exe.gurbaksh.command.player.NightVisionCommand;
import exe.gurbaksh.command.player.PingCommand;
import exe.gurbaksh.command.player.VanishCommand;
import exe.gurbaksh.command.teleport.DelSpawnCommand;
import exe.gurbaksh.command.teleport.DelWarpCommand;
import exe.gurbaksh.command.teleport.SetSpawnCommand;
import exe.gurbaksh.command.teleport.SetWarpCommand;
import exe.gurbaksh.command.teleport.SpawnCommand;
import exe.gurbaksh.command.teleport.WarpCommand;
import exe.gurbaksh.config.Message;
import exe.gurbaksh.config.Messages;
import exe.gurbaksh.config.Settings;
import exe.gurbaksh.economy.EconomyManager;
import exe.gurbaksh.economy.account.PayOption;
import exe.gurbaksh.economy.gui.PayConfirmListener;
import exe.gurbaksh.listener.ChatFormatListener;
import exe.gurbaksh.listener.CooldownListener;
import exe.gurbaksh.listener.DisposalListener;
import exe.gurbaksh.listener.MessageListener;
import exe.gurbaksh.listener.DeathListener;
import exe.gurbaksh.listener.EconomyListener;
import exe.gurbaksh.listener.EnderChestListener;
import exe.gurbaksh.listener.FirstJoinListener;
import exe.gurbaksh.listener.FlyListener;
import exe.gurbaksh.listener.InvseeListener;
import exe.gurbaksh.listener.NightVisionListener;
import exe.gurbaksh.listener.TeleportListener;
import exe.gurbaksh.listener.VanishCommandListener;
import exe.gurbaksh.listener.VanishListener;
import exe.gurbaksh.listener.VanishPickupListener;
import exe.gurbaksh.listener.VanishPingListener;
import exe.gurbaksh.listener.VanishProtectionListener;
import exe.gurbaksh.listener.VanishTabListener;
import exe.gurbaksh.listener.WelcomeListener;
import exe.gurbaksh.manager.CooldownManager;
import exe.gurbaksh.manager.DeathLocationManager;
import exe.gurbaksh.manager.EnderChestManager;
import exe.gurbaksh.manager.FlyManager;
import exe.gurbaksh.manager.InvseeManager;
import exe.gurbaksh.manager.MessageManager;
import exe.gurbaksh.manager.NightVisionManager;
import exe.gurbaksh.manager.SpawnManager;
import exe.gurbaksh.manager.TeleportService;
import exe.gurbaksh.manager.VanishManager;
import exe.gurbaksh.manager.WarpManager;
import exe.gurbaksh.storage.Database;
import exe.gurbaksh.util.MenuOpener;
import exe.gurbaksh.util.Permissions;
import exe.gurbaksh.util.PlayerNames;
import exe.gurbaksh.util.Tasks;
import org.bukkit.GameMode;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabExecutor;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.function.Supplier;

/**
 * Essentials - a small utility plugin for Paper and Folia.
 *
 * <p>Layout: {@code config} (config.yml and messages.yml), {@code manager} (state and logic),
 * {@code listener} (events), {@code command} (grouped by topic) and {@code util}.</p>
 */
public final class Essentials extends JavaPlugin {

    private Settings settings;
    private Messages messages;
    private CooldownManager cooldowns;
    private DeathLocationManager deathLocations;
    private VanishManager vanishManager;
    private NightVisionManager nightVisionManager;
    private FlyManager flyManager;
    private EnderChestManager enderChestManager;
    private InvseeManager invseeManager;
    private MessageManager messageManager;
    private SpawnManager spawnManager;
    private WarpManager warpManager;
    private TeleportService teleportService;
    private EconomyManager economyManager;
    private Database database;
    private CommandContext context;

    @Override
    public void onEnable() {
        // Detect Folia now, so the class lookup does not happen on the first player join.
        Tasks.isFolia();
        this.settings = new Settings(this);
        PlayerNames.setBedrockPrefix(getConfig().getString("bedrock-prefix", "."));
        this.messages = new Messages(this);
        this.database = new Database(this);
        try {
            database.open();
        } catch (Exception exception) {
            getLogger().log(java.util.logging.Level.SEVERE, "Could not open Data/data.db - disabling Essentials.", exception);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        this.cooldowns = new CooldownManager(settings, messages);
        this.deathLocations = new DeathLocationManager();
        this.vanishManager = new VanishManager(this, settings);
        this.nightVisionManager = new NightVisionManager(this, settings);
        this.flyManager = new FlyManager(this);
        this.enderChestManager = new EnderChestManager(this, settings, messages);
        this.invseeManager = new InvseeManager(this, settings, messages);
        this.messageManager = new MessageManager(this);
        this.spawnManager = new SpawnManager(this, database);
        this.warpManager = new WarpManager(this, database);
        this.teleportService = new TeleportService(this, settings, messages, cooldowns);
        this.economyManager = new EconomyManager(this, settings, messages, database);
        this.context = new CommandContext(this, settings, messages, cooldowns);

        registerListeners();
        registerCommands();

        economyManager.start();
        vanishManager.restoreOnlinePlayers();
        for (org.bukkit.entity.Player online : getServer().getOnlinePlayers()) {
            exe.gurbaksh.util.Tasks.runOnEntity(this, online, () -> messageManager.handleJoin(online));
        }
    }

    @Override
    public void onDisable() {
        if (teleportService != null) {
            teleportService.shutdown();
        }
        if (economyManager != null) {
            economyManager.shutdown();
        }
        if (enderChestManager != null) {
            enderChestManager.shutdown();
        }
        if (invseeManager != null) {
            invseeManager.shutdown();
        }
        if (database != null) {
            database.close();
        }
        if (cooldowns != null) {
            cooldowns.clear();
        }
        if (deathLocations != null) {
            deathLocations.clear();
        }
    }

    /** Re-reads config.yml and messages.yml and applies the changes (/essentials reload, the only reload command). */
    public void reloadAll() {
        settings.reload();
        PlayerNames.setBedrockPrefix(getConfig().getString("bedrock-prefix", "."));
        messages.reload();
        nightVisionManager.refreshOnline();
        vanishManager.refreshAll();
        economyManager.reload();
    }

    private void registerListeners() {
        // Every listener is registered on its own: an event class that some server version no longer
        // has switches that one feature off (with a warning) instead of stopping the whole plugin.
        registerOptional(() -> new DeathListener(deathLocations), "/back death location");
        registerOptional(() -> new CooldownListener(cooldowns), "cooldown cleanup");
        registerOptional(() -> new VanishListener(vanishManager, settings), "vanish join/quit/death messages");
        registerOptional(() -> new VanishProtectionListener(vanishManager, settings), "vanish world protection");
        registerOptional(() -> new VanishPickupListener(vanishManager, settings), "vanish arrow and experience pickup");
        registerOptional(() -> new FirstJoinListener(settings, spawnManager), "first-join spawn");
        registerOptional(() -> new WelcomeListener(this, settings, messages, vanishManager), "welcome message");
        registerOptional(() -> new VanishCommandListener(vanishManager, settings, messages), "vanish command hiding");
        registerOptional(() -> new VanishTabListener(vanishManager, settings), "vanish tab-complete hiding");
        registerOptional(() -> new VanishPingListener(vanishManager, settings), "vanish server-list hiding");
        registerOptional(() -> new TeleportListener(teleportService, settings), "teleport countdown cancelling");
        registerOptional(() -> new EconomyListener(economyManager), "economy accounts");
        registerOptional(() -> new PayConfirmListener(), "pay confirmation menu");
        registerOptional(() -> new NightVisionListener(nightVisionManager), "night vision");
        registerOptional(() -> new FlyListener(flyManager), "fly persistence");
        registerOptional(() -> new EnderChestListener(enderChestManager), "ender chest menu");
        registerOptional(() -> new InvseeListener(invseeManager), "/invsee menu");
        registerOptional(() -> new ChatFormatListener(settings), "chat format");
        registerOptional(() -> new MessageListener(messageManager), "/messagetoggle");
        registerOptional(() -> new DisposalListener(), "/disposal menu");
    }

    private void registerCommands() {
        // menus
        registerCommand("anvil", new MenuCommand(context, "anvil", MenuOpener.Menu.ANVIL, Permissions.ANVIL));
        registerCommand("grindstone", new MenuCommand(context, "grindstone", MenuOpener.Menu.GRINDSTONE, Permissions.GRINDSTONE));
        registerCommand("craft", new MenuCommand(context, "craft", MenuOpener.Menu.CRAFTING, Permissions.CRAFT));
        registerCommand("smithingtable", new MenuCommand(context, "smithingtable", MenuOpener.Menu.SMITHING_TABLE, Permissions.SMITHING_TABLE));
        registerCommand("loom", new MenuCommand(context, "loom", MenuOpener.Menu.LOOM, Permissions.LOOM));
        registerCommand("stonecutter", new MenuCommand(context, "stonecutter", MenuOpener.Menu.STONECUTTER, Permissions.STONECUTTER));
        registerCommand("cartographytable", new MenuCommand(context, "cartographytable", MenuOpener.Menu.CARTOGRAPHY_TABLE, Permissions.CARTOGRAPHY_TABLE));
        registerCommand("enderchest", new EnderChestCommand(context, enderChestManager));
        registerCommand("invsee", new InvseeCommand(context, invseeManager));

        registerCommand("message", new MessageCommand(context, messageManager));
        registerCommand("messagetoggle", new MessageToggleCommand(context, messageManager));
        registerCommand("disposal", new DisposalCommand(context));

        // items
        registerCommand("repair", new RepairCommand(context));
        registerCommand("itemrename", new ItemRenameCommand(context));
        registerCommand("hat", new HatCommand(context));

        // player state
        registerCommand("heal", new HealCommand(context));
        registerCommand("feed", new FeedCommand(context));
        registerCommand("clear", new ClearCommand(context));
        registerCommand("ping", new PingCommand(context));
        registerCommand("vanish", new VanishCommand(context, vanishManager));
        registerCommand("nightvision", new NightVisionCommand(context, nightVisionManager));
        registerCommand("gamemode", new GameModeSwitchCommand(context));
        registerCommand("gmc", new GameModeCommand(context, "gmc", GameMode.CREATIVE,
                Permissions.GAMEMODE_CREATIVE, Message.GAMEMODE_CREATIVE, Message.GAMEMODE_ALREADY_CREATIVE));
        registerCommand("gms", new GameModeCommand(context, "gms", GameMode.SURVIVAL,
                Permissions.GAMEMODE_SURVIVAL, Message.GAMEMODE_SURVIVAL, Message.GAMEMODE_ALREADY_SURVIVAL));
        registerCommand("gmsp", new GameModeCommand(context, "gmsp", GameMode.SPECTATOR,
                Permissions.GAMEMODE_SPECTATOR, Message.GAMEMODE_SPECTATOR, Message.GAMEMODE_ALREADY_SPECTATOR));
        registerCommand("gma", new GameModeCommand(context, "gma", GameMode.ADVENTURE,
                Permissions.GAMEMODE_ADVENTURE, Message.GAMEMODE_ADVENTURE, Message.GAMEMODE_ALREADY_ADVENTURE));

        // time and weather
        registerCommand("day", new TimeCommand(context, "day", Permissions.DAY, 1000L, Message.TIME_DAY));
        registerCommand("night", new TimeCommand(context, "night", Permissions.NIGHT, 13000L, Message.TIME_NIGHT));
        registerCommand("sun", new WeatherCommand(context, "sun", Permissions.SUN, false, Message.WEATHER_SUN));
        registerCommand("rain", new WeatherCommand(context, "rain", Permissions.RAIN, true, Message.WEATHER_RAIN));

        // movement
        registerCommand("fly", new FlyCommand(context, flyManager));
        registerCommand("flyspeed", new FlySpeedCommand(context));
        registerCommand("walkspeed", new WalkSpeedCommand(context));
        registerCommand("back", new BackCommand(context, deathLocations));

        // spawn and warps
        registerCommand("setspawn", new SetSpawnCommand(context, spawnManager));
        registerCommand("delspawn", new DelSpawnCommand(context, spawnManager));
        registerCommand("spawn", new SpawnCommand(context, spawnManager, teleportService));
        registerCommand("setwarp", new SetWarpCommand(context, warpManager));
        registerCommand("delwarp", new DelWarpCommand(context, warpManager));
        registerCommand("warp", new WarpCommand(context, warpManager, teleportService));

        // economy
        registerCommand("balance", new BalanceCommand(context, economyManager));
        registerCommand("pay", new PayCommand(context, economyManager));
        registerCommand("eco", new EcoCommand(context, economyManager));
        registerCommand("payments", new PayToggleCommand(context, economyManager, PayOption.BLOCKED,
                Permissions.PAYMENTS, Message.ECO_PAYMENTS_ON, Message.ECO_PAYMENTS_OFF));
        registerCommand("payalerts", new PayToggleCommand(context, economyManager, PayOption.SILENT,
                Permissions.PAY_ALERTS, Message.ECO_PAYALERTS_ON, Message.ECO_PAYALERTS_OFF));
        registerCommand("payconfirm", new PayToggleCommand(context, economyManager, PayOption.CONFIRM,
                Permissions.PAY_CONFIRM, Message.ECO_PAYCONFIRM_ON, Message.ECO_PAYCONFIRM_OFF));

        // admin
        registerCommand("announcement", new AnnouncementCommand(context));
        registerCommand("essentials", new EssentialsCommand(context, this::reloadAll));
    }

    /** Registers a listener; a failure (for example an event that does not exist on this server version) only disables that feature. */
    private void registerOptional(Supplier<Listener> listener, String feature) {
        try {
            getServer().getPluginManager().registerEvents(listener.get(), this);
        } catch (LinkageError | RuntimeException exception) {
            getLogger().warning("This server does not support " + feature + " (" + exception + "), the feature is disabled.");
        }
    }

    private void registerCommand(String name, TabExecutor executor) {
        PluginCommand command = getCommand(name);
        if (command == null) {
            getLogger().severe("Command '" + name + "' is missing from plugin.yml and was not registered.");
            return;
        }
        command.setExecutor(executor);
        command.setTabCompleter(executor);
    }
}
