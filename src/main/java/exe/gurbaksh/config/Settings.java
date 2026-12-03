package exe.gurbaksh.config;

import org.bukkit.Material;
import org.bukkit.plugin.Plugin;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Typed access to config.yml. Values are read and validated once per reload.
 * Invalid values are replaced by the nearest valid value and reported in the console.
 */
public final class Settings {

    /** Commands that have a cooldown entry, with their default cooldown in seconds. */
    static final Map<String, Double> COOLDOWN_DEFAULTS = Map.ofEntries(
            Map.entry("anvil", 0D), Map.entry("grindstone", 0D), Map.entry("craft", 0D),
            Map.entry("smithingtable", 0D), Map.entry("loom", 0D), Map.entry("stonecutter", 0D),
            Map.entry("cartographytable", 0D), Map.entry("enderchest", 0D), Map.entry("invsee", 0D),
            Map.entry("repair", 5D), Map.entry("repair-all", 5D), Map.entry("itemrename", 0D), Map.entry("hat", 0D),
            Map.entry("heal", 5D), Map.entry("feed", 5D), Map.entry("clear", 0D), Map.entry("ping", 0D),
            Map.entry("vanish", 0D), Map.entry("nightvision", 0D),
            Map.entry("gamemode", 0D), Map.entry("gmc", 0D), Map.entry("gms", 0D), Map.entry("gmsp", 0D), Map.entry("gma", 0D),
            Map.entry("fly", 0D), Map.entry("flyspeed", 0D), Map.entry("walkspeed", 0D), Map.entry("back", 5D),
            Map.entry("setspawn", 0D), Map.entry("delspawn", 0D), Map.entry("spawn", 0D),
            Map.entry("setwarp", 0D), Map.entry("delwarp", 0D), Map.entry("warp", 0D),
            Map.entry("balance", 0D), Map.entry("pay", 0D),
            Map.entry("announcement", 0D), Map.entry("msg", 0D), Map.entry("msgtoggle", 0D), Map.entry("disposal", 0D),
            Map.entry("day", 0D), Map.entry("night", 0D), Map.entry("sun", 0D), Map.entry("rain", 0D));

    private static final double MAX_COOLDOWN_SECONDS = 86_400D;

    private final Plugin plugin;
    private volatile Values values;

    public Settings(Plugin plugin) {
        this.plugin = plugin;
        reload();
    }

    /** Re-reads config.yml from disk. */
    public void reload() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        this.values = parse(new ConfigReader(plugin.getConfig(), plugin.getLogger()));
    }

    // ---- cooldowns ----

    /** Cooldown of the command in milliseconds, 0 when it has none. */
    public long cooldownMillis(String key) {
        return values.cooldowns.getOrDefault(key, 0L);
    }

    // ---- grouped sections ----

    public VanishSettings vanish() {
        return values.vanish;
    }

    public TeleportSettings teleport() {
        return values.teleport;
    }

    public EconomySettings economy() {
        return values.economy;
    }

    public WelcomeSettings welcome() {
        return values.welcome;
    }

    // ---- menus ----

    public int enderChestRows() {
        return values.enderChestRows;
    }

    public Material invseeFiller() {
        return values.invseeFiller;
    }

    // ---- chat and disposal ----

    /** The chat format, empty when chat is left to the server. */
    public String chatFormat() {
        return values.chatFormat;
    }

    public int disposalRows() {
        return values.disposalRows;
    }

    public String disposalTitle() {
        return values.disposalTitle;
    }

    // ---- speed ----

    public int maxSpeedLevel() {
        return values.maxSpeedLevel;
    }

    // ---- announcement (ticks) ----

    public int announcementFadeInTicks() {
        return values.announcementFadeIn;
    }

    public int announcementStayTicks() {
        return values.announcementStay;
    }

    public int announcementFadeOutTicks() {
        return values.announcementFadeOut;
    }

    /** The sound played to everybody when an announcement is sent, null when it is switched off. */
    public SoundSpec announcementSound() {
        return values.announcementSound;
    }

    // ---- first join ----

    /** true = players who join for the very first time are teleported to the spawn set with /setspawn. */
    public boolean firstJoinSpawn() {
        return values.firstJoinSpawn;
    }

    // ---- night vision ----

    public int nightVisionAmplifier() {
        return values.nightVisionAmplifier;
    }

    public boolean nightVisionParticles() {
        return values.nightVisionParticles;
    }

    public boolean nightVisionIcon() {
        return values.nightVisionIcon;
    }

    // ---- heal / feed ----

    public boolean healExtinguishFire() {
        return values.healExtinguishFire;
    }

    public int feedFoodLevel() {
        return values.feedFoodLevel;
    }

    public float feedSaturation() {
        return values.feedSaturation;
    }

    // ---- item rename ----

    /** Longest allowed name without colour codes, 0 for no limit. */
    public int renameMaxLength() {
        return values.renameMaxLength;
    }

    public boolean renameRemoveItalic() {
        return values.renameRemoveItalic;
    }

    // ---- parsing ----

    private Values parse(ConfigReader reader) {
        Map<String, Long> cooldowns = new HashMap<>();
        for (Map.Entry<String, Double> entry : COOLDOWN_DEFAULTS.entrySet()) {
            double seconds = reader.decimal("cooldowns." + entry.getKey(), entry.getValue(), 0D, MAX_COOLDOWN_SECONDS);
            cooldowns.put(entry.getKey().toLowerCase(Locale.ROOT), (long) (seconds * 1000D));
        }

        return new Values(
                Map.copyOf(cooldowns),
                VanishSettings.parse(reader),
                TeleportSettings.parse(reader),
                EconomySettings.parse(reader),
                WelcomeSettings.parse(reader),
                reader.integer("enderchest.rows", 3, 1, 6),
                reader.integer("speed.max-level", 10, 2, 100),
                reader.integer("announcement.fade-in-ticks", 10, 0, 1200),
                reader.integer("announcement.stay-ticks", 70, 0, 12000),
                reader.integer("announcement.fade-out-ticks", 20, 0, 1200),
                reader.sound("announcement.sound", "block.note_block.pling"),
                reader.bool("first-join-spawn", true),
                reader.integer("night-vision.amplifier", 0, 0, 255),
                reader.bool("night-vision.show-particles", false),
                reader.bool("night-vision.show-icon", true),
                reader.bool("heal.extinguish-fire", true),
                reader.integer("feed.food-level", 20, 0, 20),
                (float) reader.decimal("feed.saturation", 20D, 0D, 20D),
                reader.integer("itemrename.max-length", 50, 0, 1000),
                reader.bool("itemrename.remove-italic", true),
                reader.material("invsee.filler-item", Material.GRAY_STAINED_GLASS_PANE, false),
                reader.string("chat-format", "%prefix%%player% &7\u25B6 %chat%"),
                reader.integer("disposal.rows", 3, 1, 6),
                reader.string("disposal.title", "&8Disposal"));
    }

    private record Values(
            Map<String, Long> cooldowns,
            VanishSettings vanish,
            TeleportSettings teleport,
            EconomySettings economy,
            WelcomeSettings welcome,
            int enderChestRows,
            int maxSpeedLevel,
            int announcementFadeIn,
            int announcementStay,
            int announcementFadeOut,
            SoundSpec announcementSound,
            boolean firstJoinSpawn,
            int nightVisionAmplifier,
            boolean nightVisionParticles,
            boolean nightVisionIcon,
            boolean healExtinguishFire,
            int feedFoodLevel,
            float feedSaturation,
            int renameMaxLength,
            boolean renameRemoveItalic,
            Material invseeFiller,
            String chatFormat,
            int disposalRows,
            String disposalTitle) {
    }
}
