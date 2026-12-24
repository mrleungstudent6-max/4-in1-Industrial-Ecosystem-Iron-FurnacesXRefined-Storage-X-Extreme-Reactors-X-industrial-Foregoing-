package industrialnexus.neo.forge;

import industrialnexus.neo.ext.IFluidExt;
import industrialnexus.neo.fml.ModList;
import industrialnexus.older.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidAttributes;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.Nullable;

/** Forge describes a fluid with an object of its own, which it asks the fluid for. */
public final class FluidTypes {
    private FluidTypes() {}

    public static @Nullable FluidAttributes of(Fluid fluid) {
        ResourceLocation id = BuiltInRegistries.FLUID.getKey(fluid);
        if (!id.getNamespace().equals("industrialnexus") && ModList.get().getModFileById(id.getNamespace()) == null) return null;
        var is = ((IFluidExt) fluid).nexusFluidType();
        var like = FluidAttributes.builder(new ResourceLocation("block/water_still"), new ResourceLocation("block/water_flow")).translationKey(is.getDescriptionId())
                .luminosity(Math.max(is.getLightLevel(), fluid.defaultFluidState().createLegacyBlock().getLightEmission()));
        return FMLEnvironment.dist.isClient() ? industrialnexus.neo.forge.client.Looks.forge(like, fluid) : like.build(fluid);
    }
}
