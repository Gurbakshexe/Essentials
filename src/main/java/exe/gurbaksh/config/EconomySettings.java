package exe.gurbaksh.config;

import exe.gurbaksh.economy.Amounts;
import org.bukkit.Material;

/**
 * The {@code economy} section of config.yml. The texts of the economy (messages, menu titles
 * and item names) are in messages.yml.
 */
public record EconomySettings(long startBalance, int saveIntervalSeconds,
                              boolean payEnabled, long payMinimum, ConfirmMenuSettings menu) {

    static EconomySettings parse(ConfigReader reader) {
        return new EconomySettings(
                Amounts.floor(reader.decimal("economy.start-balance", 0D, 0D, Amounts.MAX)),
                reader.integer("economy.save-interval-seconds", 300, 30, 86_400),
                reader.bool("economy.pay.enabled", true),
                Math.max(1L, Amounts.floor(reader.decimal("economy.pay.minimum", 1D, 1D, Amounts.MAX))),
                ConfirmMenuSettings.parse(reader));
    }

    /**
     * The pay confirmation screen ({@code economy.pay.confirm-menu}).
     *
     * @param filler item for the unused slots, null for none
     */
    public record ConfirmMenuSettings(boolean enabled, int rows, int cancelSlot, int subjectSlot, int confirmSlot,
                                      long guardMillis, Material filler, Material cancel,
                                      Material subject, Material confirm) {

        private static final String PATH = "economy.pay.confirm-menu";

        static ConfirmMenuSettings parse(ConfigReader reader) {
            int rows = reader.integer(PATH + ".rows", 3, 1, 6);
            int size = rows * 9;
            int cancelSlot = slot(reader, PATH + ".cancel-slot", 11, size);
            int subjectSlot = slot(reader, PATH + ".subject-slot", 13, size);
            int confirmSlot = slot(reader, PATH + ".confirm-slot", 15, size);
            Material filler = reader.material(PATH + ".items.filler", Material.AIR, true);
            return new ConfirmMenuSettings(
                    reader.bool(PATH + ".enabled", true),
                    rows, cancelSlot, subjectSlot, confirmSlot,
                    reader.longValue(PATH + ".guard-millis", 300L, 0L, 5_000L),
                    filler.isAir() ? null : filler,
                    reader.material(PATH + ".items.cancel", Material.RED_STAINED_GLASS_PANE, false),
                    reader.material(PATH + ".items.subject", Material.PAPER, false),
                    reader.material(PATH + ".items.confirm", Material.LIME_STAINED_GLASS_PANE, false));
        }

        private static int slot(ConfigReader reader, String path, int def, int size) {
            int value = reader.integer(path, def, 0, 53);
            return value < size ? value : Math.min(def, size - 1);
        }
    }
}
