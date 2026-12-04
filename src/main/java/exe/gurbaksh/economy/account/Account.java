package exe.gurbaksh.economy.account;

import java.util.UUID;

/** One player's balance. Thread-safe: Vault and PlaceholderAPI may call in from any thread. */
public final class Account {
    /** Largest balance an account can hold (keeps every value exact as a double too). */
    public static final long MAX_BALANCE = 9_000_000_000_000_000L;

    private final UUID uuid;
    private volatile String name;
    private long balance;
    /** Set whenever the name or balance changed since the last save, so only changed accounts are written. */
    private volatile boolean dirty;

    Account(UUID uuid, String name, long balance) {
        this.uuid = uuid;
        this.name = name == null ? "" : name;
        this.balance = clamp(balance);
    }

    private static long clamp(long value) {
        return Math.max(0, Math.min(value, MAX_BALANCE));
    }

    public UUID uuid() {
        return uuid;
    }

    public String name() {
        return name;
    }

    void rename(String newName) {
        this.name = newName;
        this.dirty = true;
    }

    void markDirty() {
        this.dirty = true;
    }

    boolean isDirty() {
        return dirty;
    }

    void clearDirty() {
        this.dirty = false;
    }

    public synchronized long balance() {
        return balance;
    }

    public synchronized void set(long amount) {
        balance = clamp(amount);
        dirty = true;
    }

    /** Adds the amount (capped at {@link #MAX_BALANCE}) and returns how much was really added. */
    public synchronized long deposit(long amount) {
        if (amount <= 0) {
            return 0;
        }
        // compare by subtraction: balance + amount could overflow a long and wrap to a negative number
        long added = Math.min(amount, MAX_BALANCE - balance);
        if (added > 0) {
            balance += added;
            dirty = true;
        }
        return added;
    }

    /** Removes the amount if the balance covers it. */
    public synchronized boolean withdraw(long amount) {
        if (amount < 0 || balance < amount) {
            return false;
        }
        balance -= amount;
        dirty = true;
        return true;
    }
}
