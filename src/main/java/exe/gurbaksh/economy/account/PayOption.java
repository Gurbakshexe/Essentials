package exe.gurbaksh.economy.account;

/** The three per-player switches. */
public enum PayOption {
    /** Incoming payments are refused. */
    BLOCKED("blocked"),
    /** The "you received" line is hidden. */
    SILENT("silent"),
    /** A confirmation screen is shown before paying. */
    CONFIRM("confirm");

    private final String key;

    PayOption(String key) {
        this.key = key;
    }

    String key() {
        return key;
    }
}
