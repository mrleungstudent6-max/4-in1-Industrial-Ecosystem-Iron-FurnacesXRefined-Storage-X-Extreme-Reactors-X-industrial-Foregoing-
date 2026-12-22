package industrialnexus.neo.fabric;

import industrialnexus.neo.neoforge.transfer.fluid.FluidResource;
import industrialnexus.neo.neoforge.transfer.item.ItemResource;
import java.util.function.Function;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;

/** How the resources of both sides belong together. {@code unit} is how much of Fabric one of ours is: Fabric counts fluids in 1/81000 of a bucket. */
record Kind<T extends industrialnexus.neo.neoforge.transfer.resource.Resource, V>(Function<T, V> toVariant, Function<V, T> toResource, V blank, int unit) {
    static final Kind<ItemResource, ItemVariant> ITEM = new Kind<>(r -> r.isEmpty() ? ItemVariant.blank() : ItemVariant.of(r.getItem(), r.getComponentsPatch()),
            v -> v.isBlank() ? ItemResource.EMPTY : ItemResource.of(v.getItem(), v.getComponentsPatch()), ItemVariant.blank(), 1);
    static final Kind<FluidResource, FluidVariant> FLUID = new Kind<>(r -> r.isEmpty() ? FluidVariant.blank() : FluidVariant.of(r.getFluid(), r.getComponentsPatch()),
            v -> v.isBlank() ? FluidResource.EMPTY : FluidResource.of(v.getFluid(), v.getComponentsPatch()), FluidVariant.blank(), 81);
}
