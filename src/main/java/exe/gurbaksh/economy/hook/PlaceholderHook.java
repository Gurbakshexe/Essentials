package exe.gurbaksh.economy.hook;

import exe.gurbaksh.economy.EconomyManager;

/**
 * Registers the placeholders with PlaceholderAPI. Kept apart from {@link EconomyManager} so that no
 * PlaceholderAPI class is loaded unless it is installed.
 */
public final class PlaceholderHook {

    private PlaceholderHook() {
    }

    /** @return an action that unregisters the placeholders again */
    public static Runnable register(EconomyManager manager) {
        EconomyExpansion expansion = new EconomyExpansion(manager);
        expansion.register();
        return expansion::unregister;
    }
}
