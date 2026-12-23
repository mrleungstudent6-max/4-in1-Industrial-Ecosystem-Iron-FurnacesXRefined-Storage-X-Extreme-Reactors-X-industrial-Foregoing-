package industrialnexus.back.of;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class Attributes_ {
    public static final Holder ATTACK_DAMAGE = BuiltInRegistries.ATTRIBUTE.wrapAsHolder(Attributes.ATTACK_DAMAGE);
    public static final Holder ATTACK_SPEED = BuiltInRegistries.ATTRIBUTE.wrapAsHolder(Attributes.ATTACK_SPEED);

    private Attributes_() {}
}
