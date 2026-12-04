package exe.gurbaksh.util;

import org.bukkit.Location;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.InventoryView;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Opens virtual workstation menus (anvil, crafting table, ...) for a player without
 * requiring the block to exist.
 *
 * <p>Paper replaced the old {@code HumanEntity#openAnvil(...)}-style methods with the
 * {@code MenuType} API in 1.21.4, and the old methods are on their way out. Everything is
 * therefore called reflectively: the modern API is tried first, then the legacy methods.
 * This keeps a single jar working from 1.21.1 upwards. Reflection lookups are cached.</p>
 */
public final class MenuOpener {

    public enum Menu {
        ANVIL("ANVIL", "openAnvil"),
        CRAFTING("CRAFTING", "openWorkbench"),
        GRINDSTONE("GRINDSTONE", "openGrindstone"),
        SMITHING_TABLE("SMITHING", "openSmithingTable"),
        LOOM("LOOM", "openLoom"),
        STONECUTTER("STONECUTTER", "openStonecutter"),
        CARTOGRAPHY_TABLE("CARTOGRAPHY_TABLE", "openCartographyTable");

        private final String menuTypeField;
        private final String legacyMethod;

        Menu(String menuTypeField, String legacyMethod) {
            this.menuTypeField = menuTypeField;
            this.legacyMethod = legacyMethod;
        }
    }

    private static final Map<String, Method> METHODS = new ConcurrentHashMap<>();

    /** Set once we know the server has no MenuType API, so old servers skip the failing lookup. */
    private static volatile boolean menuTypeApiMissing;

    private MenuOpener() {
    }

    /**
     * Opens the menu for the player. Must be called on the player's thread.
     *
     * @return true if the menu was opened
     */
    public static boolean open(Player player, Menu menu) {
        Location location = player.getLocation();
        if (!menuTypeApiMissing && openWithMenuType(player, menu, location)) {
            return true;
        }
        return openWithLegacyMethod(player, menu, location);
    }

    private static boolean openWithMenuType(Player player, Menu menu, Location location) {
        try {
            Class<?> menuTypeClass;
            try {
                menuTypeClass = Class.forName("org.bukkit.inventory.MenuType");
            } catch (ClassNotFoundException exception) {
                menuTypeApiMissing = true;
                return false;
            }
            Object menuType = menuTypeClass.getField(menu.menuTypeField).get(null);

            Object builder = invoke(menuType, "builder", new Class<?>[0]);
            builder = invoke(builder, "checkReachable", new Class<?>[]{boolean.class}, false);
            builder = invoke(builder, "location", new Class<?>[]{Location.class}, location);
            Object view = invoke(builder, "build", new Class<?>[]{HumanEntity.class}, player);
            if (view == null) {
                return false;
            }

            // openInventory(InventoryView) returns void, so completing without an exception means success
            invoke(player, HumanEntity.class, "openInventory", new Class<?>[]{InventoryView.class}, view);
            return true;
        } catch (NoSuchMethodException | NoSuchFieldException exception) {
            // MenuType exists but has no builder (1.21.1 to 1.21.3): use the legacy methods from now on
            menuTypeApiMissing = true;
            return false;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
            return false;
        }
    }

    private static boolean openWithLegacyMethod(Player player, Menu menu, Location location) {
        try {
            // force = true opens the menu even though there is no block at the location
            Object view = invoke(player, HumanEntity.class, menu.legacyMethod,
                    new Class<?>[]{Location.class, boolean.class}, location, true);
            return view != null;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError exception) {
            return false;
        }
    }

    private static Object invoke(Object target, String name, Class<?>[] parameterTypes, Object... arguments)
            throws ReflectiveOperationException {
        return invoke(target, target.getClass(), name, parameterTypes, arguments);
    }

    private static Object invoke(Object target, Class<?> owner, String name, Class<?>[] parameterTypes,
                                 Object... arguments) throws ReflectiveOperationException {
        return method(owner, name, parameterTypes).invoke(target, arguments);
    }

    private static Method method(Class<?> owner, String name, Class<?>[] parameterTypes)
            throws NoSuchMethodException {
        String key = owner.getName() + '#' + name + java.util.Arrays.toString(parameterTypes);
        Method cached = METHODS.get(key);
        if (cached != null) {
            return cached;
        }
        Method method = owner.getMethod(name, parameterTypes);
        // the implementation classes are not public, so access must be forced
        method.setAccessible(true);
        METHODS.put(key, method);
        return method;
    }
}
