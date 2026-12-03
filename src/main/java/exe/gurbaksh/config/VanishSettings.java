package exe.gurbaksh.config;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The {@code vanish} section of config.yml. Every protection can be switched off separately.
 */
public record VanishSettings(
        boolean persist,
        boolean hideJoinQuit,
        boolean hideDeath,
        boolean hideAdvancements,
        boolean hideTabComplete,
        boolean hideFromListCommand,
        boolean hideFromServerList,
        boolean blockTargetedCommands,
        Set<String> targetedCommands,
        boolean preventMobTargeting,
        boolean preventItemPickup,
        boolean preventExperiencePickup,
        boolean preventPhysicalTriggers,
        boolean preventSculkVibrations) {

    private static final List<String> DEFAULT_TARGETED = List.of(
            "msg", "tell", "w", "whisper", "pm", "m", "t", "tp", "teleport", "tphere", "tpa", "tpahere");

    static VanishSettings parse(ConfigReader reader) {
        List<String> configured = reader.has("vanish.targeted-commands")
                ? reader.strings("vanish.targeted-commands") : DEFAULT_TARGETED;
        Set<String> commands = configured.stream()
                .map(name -> name.trim().toLowerCase(Locale.ROOT))
                .map(name -> name.startsWith("/") ? name.substring(1) : name)
                .filter(name -> !name.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
        return new VanishSettings(
                reader.bool("vanish.persist-across-relogs", true),
                reader.bool("vanish.hide-join-quit-messages", true),
                reader.bool("vanish.hide-death-messages", true),
                reader.bool("vanish.hide-advancement-messages", true),
                reader.bool("vanish.hide-from-tab-complete", true),
                reader.bool("vanish.hide-from-list-command", true),
                reader.bool("vanish.hide-from-server-list", true),
                reader.bool("vanish.block-commands-targeting-vanished", true),
                commands,
                reader.bool("vanish.prevent-mob-targeting", true),
                reader.bool("vanish.prevent-item-pickup", true),
                reader.bool("vanish.prevent-experience-pickup", true),
                reader.bool("vanish.prevent-physical-triggers", true),
                reader.bool("vanish.prevent-sculk-vibrations", true));
    }
}
