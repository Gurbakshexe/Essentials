package exe.gurbaksh.config;

/**
 * Every message of the plugin and where it lives in messages.yml.
 */
public enum Message {

    // general
    NO_PERMISSION("general.no-permission"),
    PLAYERS_ONLY("general.players-only"),
    PLAYER_NOT_FOUND("general.player-not-found"),
    USAGE("general.usage"),
    COOLDOWN("general.cooldown"),
    MUST_HOLD_ITEM("general.must-hold-item"),
    MENU_FAILED("general.menu-failed"),
    RELOAD_SUCCESS("general.reload-success"),
    RELOAD_FAILED("general.reload-failed"),

    // repair
    REPAIRED_ITEM("repair.item"),
    REPAIRED_ALL("repair.all"),
    REPAIRED_ALL_OTHER("repair.all-other"),
    NOTHING_TO_REPAIR_OTHER("repair.nothing-to-repair-other"),
    CANNOT_REPAIR_ITEM("repair.cannot-repair"),
    NOTHING_TO_REPAIR("repair.nothing-to-repair"),

    // heal / feed / clear
    HEALED("heal.self"),
    HEALED_OTHER("heal.other"),
    FED("feed.self"),
    FED_OTHER("feed.other"),
    CLEARED("clear.self"),
    CLEARED_OTHER("clear.other"),

    // back
    TELEPORTED("back.teleported"),
    TELEPORT_FAILED("back.failed"),
    NO_DEATH_LOCATION("back.no-death-location"),

    // vanish
    VANISHED("vanish.enabled"),
    VISIBLE("vanish.disabled"),

    VANISH_LIST("vanish.list"),

    // game modes
    GAMEMODE_CREATIVE("gamemode.creative"),
    GAMEMODE_SURVIVAL("gamemode.survival"),
    GAMEMODE_SPECTATOR("gamemode.spectator"),
    GAMEMODE_ADVENTURE("gamemode.adventure"),
    GAMEMODE_ALREADY_CREATIVE("gamemode.already-creative"),
    GAMEMODE_ALREADY_SURVIVAL("gamemode.already-survival"),
    GAMEMODE_ALREADY_SPECTATOR("gamemode.already-spectator"),
    GAMEMODE_ALREADY_ADVENTURE("gamemode.already-adventure"),
    GAMEMODE_CHANGED_OTHER("gamemode.changed-other"),
    GAMEMODE_ALREADY_OTHER("gamemode.already-other"),
    GAMEMODE_INVALID("gamemode.invalid-mode"),

    // time and weather
    TIME_DAY("time.day"),
    TIME_NIGHT("time.night"),
    WEATHER_SUN("weather.sun"),
    WEATHER_RAIN("weather.rain"),

    // spawn
    SPAWN_SET("spawn.set"),
    SPAWN_DELETED("spawn.deleted"),
    SPAWN_NOT_SET("spawn.not-set"),
    SPAWN_TELEPORTING("spawn.teleporting"),
    SPAWN_TELEPORTED("spawn.teleported"),

    // warps
    WARP_SET("warp.set"),
    WARP_DELETED("warp.deleted"),
    WARP_NOT_FOUND("warp.not-found"),
    WARP_INVALID_NAME("warp.invalid-name"),
    WARP_LIST("warp.list"),
    WARP_NONE("warp.none"),
    WARP_TELEPORTING("warp.teleporting"),
    WARP_TELEPORTED("warp.teleported"),

    // teleport countdown
    TELEPORT_CANCELLED_MOVED("teleport.cancelled-moved"),
    TELEPORT_CANCELLED_DAMAGE("teleport.cancelled-damage"),
    TELEPORT_ALREADY_PENDING("teleport.already-pending"),
    TELEPORT_WORLD_MISSING("teleport.world-missing"),

    // fly / speed
    FLY_ENABLED("fly.enabled"),
    FLY_DISABLED("fly.disabled"),
    FLY_ENABLED_OTHER("fly.enabled-other"),
    FLY_DISABLED_OTHER("fly.disabled-other"),
    FLY_SPEED_SET("speed.fly"),
    WALK_SPEED_SET("speed.walk"),

    // ping
    PING("ping.self"),
    PING_OTHER("ping.other"),

    // hat
    HAT_PLACED("hat.placed"),
    HAT_CURSED("hat.cursed"),

    // private messages
    MSG_SENT("msg.sent"),
    MSG_RECEIVED("msg.received"),
    MSG_SPY("msg.spy"),
    MSG_DISABLED("msg.disabled"),
    MSG_SELF("msg.self"),
    MSG_TOGGLE_ON("msg.toggle-on"),
    MSG_TOGGLE_OFF("msg.toggle-off"),

    // item rename
    ITEM_RENAMED("itemrename.renamed"),
    ITEM_RENAME_TOO_LONG("itemrename.too-long"),

    // night vision
    NIGHT_VISION_ENABLED("nightvision.enabled"),
    NIGHT_VISION_DISABLED("nightvision.disabled"),

    // welcome (replaces the vanilla join message)
    WELCOME("welcome.message"),
    WELCOME_FIRST_JOIN("welcome.first-join"),

    // menus and titles
    INVSEE_TITLE("invsee.title"),
    INVSEE_SELF("invsee.self"),
    INVSEE_BUSY("invsee.busy"),
    ENDERCHEST_TITLE("enderchest.title"),
    ANNOUNCEMENT_TITLE("announcement.title"),

    // economy (these use the economy prefix)
    ECO_BALANCE_SELF("economy.balance-self", true),
    ECO_BALANCE_OTHER("economy.balance-other", true),
    ECO_PAY_SENT("economy.pay-sent", true),
    ECO_PAY_RECEIVED("economy.pay-received", true),
    ECO_PAY_BLOCKED("economy.pay-blocked", true),
    ECO_PAY_CANCELLED("economy.pay-cancelled", true),
    ECO_PAYMENTS_ON("economy.payments-on", true),
    ECO_PAYMENTS_OFF("economy.payments-off", true),
    ECO_PAYALERTS_ON("economy.payalerts-on", true),
    ECO_PAYALERTS_OFF("economy.payalerts-off", true),
    ECO_PAYCONFIRM_ON("economy.payconfirm-on", true),
    ECO_PAYCONFIRM_OFF("economy.payconfirm-off", true),
    ECO_PAY_INSUFFICIENT("economy.pay-insufficient", true),
    ECO_PAY_TOO_SMALL("economy.pay-too-small", true),
    ECO_PAY_SELF("economy.pay-self", true),
    ECO_PAY_DISABLED("economy.pay-disabled", true),
    ECO_PAY_USAGE("economy.pay-usage", true),
    ECO_UNKNOWN_PLAYER("economy.unknown-player", true),
    ECO_CONSOLE_NEEDS_PLAYER("economy.console-needs-player", true),
    ECO_INVALID_AMOUNT("economy.invalid-amount", true),
    ECO_USAGE("economy.eco-usage", true),
    ECO_TAKE_INSUFFICIENT("economy.eco-take-insufficient", true),
    ECO_RESULT("economy.eco-result", true);

    private final String path;
    private final boolean economy;

    Message(String path) {
        this(path, false);
    }

    Message(String path, boolean economy) {
        this.path = path;
        this.economy = economy;
    }

    /** True for economy messages, which use the economy prefix instead of the general one. */
    public boolean isEconomy() {
        return economy;
    }

    /** The key in messages.yml, for example {@code heal.self}. */
    public String path() {
        return path;
    }
}
