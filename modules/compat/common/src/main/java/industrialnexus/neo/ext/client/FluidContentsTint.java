package industrialnexus.neo.ext.client;

import com.mojang.serialization.MapCodec;
import industrialnexus.neo.neoforge.client.fluid.FluidTintSource;
import industrialnexus.neo.neoforge.fluids.FluidStack;
import industrialnexus.neo.neoforge.transfer.fluid.FluidUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Gives the second layer of a bucket the colour of the fluid in it. */
public record FluidContentsTint() implements ItemTintSource {
    public static final MapCodec<FluidContentsTint> CODEC = MapCodec.unit(new FluidContentsTint());

    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
        FluidStack fluid = FluidUtil.getFirstStackContained(stack);
        if (fluid.isEmpty()) return -1;
        FluidTintSource tint = ClientHooks.fluidTint(Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluid.getFluid().defaultFluidState()));
        return tint == null ? -1 : tint.colorAsStack(fluid);
    }

    @Override
    public MapCodec<FluidContentsTint> type() { return CODEC; }
}
