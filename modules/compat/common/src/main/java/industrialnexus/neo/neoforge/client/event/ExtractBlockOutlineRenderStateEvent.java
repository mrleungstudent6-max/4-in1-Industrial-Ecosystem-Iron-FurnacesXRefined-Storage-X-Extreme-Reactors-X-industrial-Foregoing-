package industrialnexus.neo.neoforge.client.event;

import industrialnexus.neo.bus.api.Event;
import industrialnexus.neo.bus.api.ICancellableEvent;
import industrialnexus.neo.neoforge.client.CustomBlockOutlineRenderer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayList;
import java.util.List;

public final class ExtractBlockOutlineRenderStateEvent extends Event implements ICancellableEvent {
    private final ClientLevel level;
    private final BlockHitResult hit;
    private final Camera camera;
    private final boolean translucent;
    private final net.minecraft.client.renderer.state.level.LevelRenderState levelState;
    private final List<CustomBlockOutlineRenderer> renderers = new ArrayList<>();

    public ExtractBlockOutlineRenderStateEvent(ClientLevel level, BlockHitResult hit, Camera camera, boolean translucent, net.minecraft.client.renderer.state.level.LevelRenderState levelState) {
        this.translucent = translucent;
        this.levelState = levelState;
        this.level = level;
        this.hit = hit;
        this.camera = camera;
    }

    public void addCustomRenderer(CustomBlockOutlineRenderer renderer) { renderers.add(renderer); }

    public ClientLevel getLevel() { return level; }

    public BlockPos getBlockPos() { return hit.getBlockPos(); }

    public BlockState getBlockState() { return level.getBlockState(hit.getBlockPos()); }

    public BlockHitResult getHitResult() { return hit; }

    public boolean isInTranslucentPass() { return translucent; }

    public net.minecraft.client.renderer.state.level.LevelRenderState getLevelRenderState() { return levelState; }

    public Camera getCamera() { return camera; }

    public List<CustomBlockOutlineRenderer> getCustomRenderers() { return renderers; }
}
