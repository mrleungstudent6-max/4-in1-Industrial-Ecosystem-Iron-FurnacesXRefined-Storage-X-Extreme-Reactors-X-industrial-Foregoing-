package industrialnexus.models;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.resources.model.BakedModel;

import java.util.ArrayList;
import java.util.List;

/** Collects what one layer of an item shows; {@link #finish} hands it to the game. */
public final class ItemLayer {
    private final List<BakedQuad> quads = new ArrayList<>();
    private BakedModel properties = FixedModel.EMPTY;
    private ItemTransform transform = ItemTransform.NO_TRANSFORM;
    private RenderType type;

    void setProperties(BakedModel model) {
        properties = model;
    }

    public void setTransform(ItemTransform transform) {
        this.transform = transform;
    }

    public void setRenderType(RenderType type) {
        this.type = type;
    }

    public List<BakedQuad> prepareQuadList() {
        return quads;
    }

    public void finish(ItemStackRenderState state) {
        state.newLayer().setupBlockModel(new FixedModel(quads, properties.usesBlockLight(), properties.isGui3d(), FixedModel.always(transform), properties.getParticleIcon()), type);
    }
}
