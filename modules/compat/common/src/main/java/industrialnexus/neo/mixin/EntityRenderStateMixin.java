package industrialnexus.neo.mixin;

import industrialnexus.neo.ext.IEntityRenderStateExt;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.util.context.ContextKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityRenderState.class)
public abstract class EntityRenderStateMixin implements IEntityRenderStateExt {
    @Unique
    private Map<ContextKey<?>, Object> nexus$data;

    @Override
    public Map<ContextKey<?>, Object> nexus$renderData() {
        if (nexus$data == null) nexus$data = new HashMap<>();
        return nexus$data;
    }
}
