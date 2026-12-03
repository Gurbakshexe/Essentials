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

    public synchronized void deposit(long amount) {
        if (amount > 0) {
            balance = clamp(balance + amount);
            dirty = true;
        }
    }

    /** Removes the amount if the balance covers it. */
    /** Takes up to the amount in one step, never going below zero. */
    public synchronized void withdrawUpTo(long amount) {
        if (amount > 0) {
            set(Math.max(0, balance() - amount));
        }
    }

    public synchronized boolean withdraw(long amount) {
        if (amount < 0 || balance < amount) {
            return false;
        }
        balance -= amount;
        dirty = true;
        return true;
    }
}
