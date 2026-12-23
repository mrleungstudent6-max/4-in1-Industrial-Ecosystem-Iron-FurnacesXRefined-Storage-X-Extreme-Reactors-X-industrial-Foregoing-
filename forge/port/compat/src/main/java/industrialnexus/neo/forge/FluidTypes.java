package industrialnexus.neo.forge;

import industrialnexus.neo.ext.IFluidExt;
import industrialnexus.neo.fml.ModList;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

/** Forge describes how a fluid behaves with an object of its own. The bundled fluids only do what vanilla lets their tags decide. */
public final class FluidTypes {
    private static final Map<Fluid, FluidType> TYPES = new IdentityHashMap<>();

    private FluidTypes() {}

    static void register() {
        for (Fluid fluid : BuiltInRegistries.FLUID) {
            ResourceLocation id = BuiltInRegistries.FLUID.getKey(fluid);
            if (!id.getNamespace().equals("industrialnexus") && ModList.get().getModFileById(id.getNamespace()) == null) continue;
            var is = ((IFluidExt) fluid).nexusFluidType();
            FluidType type = new FluidType(FluidType.Properties.create().descriptionId(is.getDescriptionId()).lightLevel(Math.max(is.getLightLevel(), fluid.defaultFluidState().createLegacyBlock().getLightEmission()))
                    .canSwim(false).canDrown(false).canPushEntity(false).canExtinguish(false).canHydrate(false).canConvertToSource(false).supportsBoating(false).fallDistanceModifier(1).motionScale(0)) {
                @Override
                public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions> output) { output.accept(industrialnexus.neo.forge.client.Looks.forge(fluid)); }
            };
            ForgeRegistries.FLUID_TYPES.get().register(id, type);
            TYPES.put(fluid, type);
        }
    }

    public static @Nullable FluidType of(Fluid fluid) { return TYPES.get(fluid); }
}
