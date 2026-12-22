package com.buuz135.industrial.item.infinity.item;

import com.buuz135.industrial.IndustrialForegoing;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import javax.annotation.Nullable;

/**
 * Keeps Apotheosis' radial mining affix from expanding again around blocks the Infinity Drill breaks as part of its area.
 * <p>
 * The drill switches the player's radial mining mode (the {@code apotheosis:radial_mining_mode} player attachment, an
 * enum) to DISABLED for its operation and restores it afterwards. It's looked up by name so no compile-time dependency
 * on Apotheosis is needed. Older Apotheosis releases (8.2.x and earlier) stored the mode differently and aren't
 * supported; with those a warning is logged and radial mining isn't suppressed.
 */
final class ApotheosisRadialCompat {

    private static final Identifier RADIAL_MINING_MODE = Identifier.fromNamespaceAndPath("apotheosis", "radial_mining_mode");
    private static final String DISABLED = "DISABLED";
    private static final Runnable NO_OP = () -> {};

    /**
     * Looked up once when this class is initialised, which happens on the first drill area operation, long after
     * registries are frozen. Null when Apotheosis isn't installed, its radial mining mode isn't recognised, or
     * the DISABLED constant couldn't be resolved.
     * </br>
     * Server thread only.
     */
    private static @Nullable AttachmentType<Object> type = detectType();
    /**
     * The attachment's DISABLED constant.
     * </br>
     * Resolved from the first player value seen, because NeoForge doesn't
     * expose an attachment's default value. After that the lookup never runs again.
     * </br>
     * Server thread only.
     */
    private static @Nullable Object disabled;

    @SuppressWarnings("unchecked")
    private static @Nullable AttachmentType<Object> detectType() {
        if (!ModList.get().isLoaded("apotheosis")) return null;
        AttachmentType<?> attachmentType = NeoForgeRegistries.ATTACHMENT_TYPES.getValue(RADIAL_MINING_MODE);
        if (attachmentType == null) {
            warnUnsupported("the attachment isn't registered");
            return null;
        }
        // Safe: values are only ever read from and written back to this same attachment.
        return (AttachmentType<Object>) attachmentType;
    }

    /**
     * Disables Apotheosis radial mining for the player.
     *
     * @return an action that will restore the previous mining mode; will be a no-op if Apotheosis isn't installed
     * or its radial mining mode doesn't look as expected
     */
    public static Runnable suppressRadialMining(Player player) {
        // Local copy: the restore action must keep working even if the field is cleared later.
        AttachmentType<Object> type = ApotheosisRadialCompat.type;
        if (type == null) return NO_OP;
        boolean hadData = player.hasData(type);
        Object previous = player.getData(type);
        if (disabled == null && (disabled = resolveDisabled(previous)) == null) {
            ApotheosisRadialCompat.type = null; // Unsupported, already warned; makes every later call a no-op
            return NO_OP;
        }
        player.setData(type, disabled);
        return () -> {
            if (hadData) {
                player.setData(type, previous);
            } else {
                player.removeData(type); // getData attached the default; don't leave it behind
            }
        };
    }

    /** @return the DISABLED constant of the mode's enum, or null (with a warning) if it has none */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static @Nullable Object resolveDisabled(Object value) {
        if (value instanceof Enum<?> mode) {
            try {
                return Enum.valueOf((Class) mode.getDeclaringClass(), DISABLED);
            } catch (IllegalArgumentException ignored) {
                // Falls through to the warning
            }
        }
        warnUnsupported("it holds " + value);
        return null;
    }

    // Without a warning a future Apotheosis change would silently bring back radial mining around every drill block.
    private static void warnUnsupported(String detail) {
        IndustrialForegoing.LOGGER.warn("Unrecognised Apotheosis radial mining mode {} ({}); the Infinity Drill can't suppress radial mining around its area", RADIAL_MINING_MODE, detail);
    }

    private ApotheosisRadialCompat() {
    }
}
