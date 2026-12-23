package industrialnexus.back.of;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;

public final class AttributeModifier_ {
    /** The game knows the two that it shows in green by these. */
    private static final class Known extends Item {
        private Known() { super(new Properties()); }

        private static UUID id(String path) { return path.equals("base_attack_damage") ? BASE_ATTACK_DAMAGE_UUID : path.equals("base_attack_speed") ? BASE_ATTACK_SPEED_UUID : null; }
    }

    private AttributeModifier_() {}

    public static AttributeModifier make(ResourceLocation id, double amount, AttributeModifier.Operation operation) {
        UUID known = Known.id(id.getPath());
        return new AttributeModifier(known != null ? known : UUID.nameUUIDFromBytes(id.toString().getBytes(StandardCharsets.UTF_8)), id.toString(), amount, operation);
    }
}
