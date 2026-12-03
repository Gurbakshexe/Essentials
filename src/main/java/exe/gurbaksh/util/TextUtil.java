package exe.gurbaksh.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

/**
 * Colour code parsing. Supports legacy codes ({@code &6&l}) and hex codes ({@code &#fcba03}).
 */
public final class TextUtil {

    private static final LegacyComponentSerializer SERIALIZER = LegacyComponentSerializer.builder()
            .character('&')
            .hexColors()
            .build();

    private TextUtil() {
    }

    public static Component colorize(String text) {
        return SERIALIZER.deserialize(text == null ? "" : text);
    }

    /** Like {@link #colorize} but without the italic that item names and lore get by default. */
    public static Component item(String text) {
        return colorize(text).decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
    }
}
