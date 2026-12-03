package exe.gurbaksh.util;

import org.bukkit.inventory.ItemStack;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;

/**
 * Converts item arrays to bytes and back, so they can be stored on a player.
 * Items are written with Paper's own serializer, which also upgrades old items on load.
 */
public final class ItemCodec {

    private static final int MAX_ITEMS = 256;

    private ItemCodec() {
    }

    public static byte[] encode(ItemStack[] items) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(bytes)) {
            out.writeInt(items.length);
            for (ItemStack item : items) {
                if (item == null || item.getType().isAir()) {
                    out.writeInt(0);
                    continue;
                }
                byte[] data = item.serializeAsBytes();
                out.writeInt(data.length);
                out.write(data);
            }
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
        return bytes.toByteArray();
    }

    /** Decodes the items. Slots that cannot be read are left empty. */
    public static ItemStack[] decode(byte[] data) {
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(data))) {
            int length = in.readInt();
            if (length < 0 || length > MAX_ITEMS) {
                return new ItemStack[0];
            }
            ItemStack[] items = new ItemStack[length];
            for (int slot = 0; slot < length; slot++) {
                int size = in.readInt();
                if (size <= 0) {
                    continue;
                }
                byte[] chunk = new byte[size];
                in.readFully(chunk);
                try {
                    items[slot] = ItemStack.deserializeBytes(chunk);
                } catch (RuntimeException exception) {
                    items[slot] = null;
                }
            }
            return items;
        } catch (IOException exception) {
            return new ItemStack[0];
        }
    }
}
