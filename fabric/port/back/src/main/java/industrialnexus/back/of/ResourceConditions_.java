package industrialnexus.back.of;

import com.mojang.serialization.JsonOps;
import industrialnexus.back.Back;
import industrialnexus.back.ResourceCondition;
import industrialnexus.back.ResourceConditionType;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;

public final class ResourceConditions_ {
    private ResourceConditions_() {}

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void register(ResourceConditionType type) { ResourceConditions.register(type.id(), json -> ((ResourceCondition) Back.orThrow(((ResourceConditionType<ResourceCondition>) type).codec().codec().parse(JsonOps.INSTANCE, json))).test(null)); }
}
