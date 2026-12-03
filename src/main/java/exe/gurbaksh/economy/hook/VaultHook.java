package exe.gurbaksh.economy.hook;

import exe.gurbaksh.economy.EconomyManager;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.ServicesManager;

/**
 * Registers the economy with Vault. Kept apart from {@link EconomyManager} so that no Vault class
 * is loaded unless Vault is installed.
 */
public final class VaultHook {

    private VaultHook() {
    }

    /** @return an action that unregisters the provider again */
    public static Runnable register(EconomyManager manager) {
        ServicesManager services = manager.plugin().getServer().getServicesManager();
        VaultProvider provider = new VaultProvider(manager);
        services.register(net.milkbowl.vault.economy.Economy.class, provider, manager.plugin(), ServicePriority.Highest);
        return () -> services.unregister(provider);
    }
}
