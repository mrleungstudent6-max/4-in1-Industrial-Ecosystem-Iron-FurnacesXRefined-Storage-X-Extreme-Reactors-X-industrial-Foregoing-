package mekanism.api.chemical;

import net.minecraft.core.Holder;
import net.neoforged.neoforge.transfer.resource.RegisteredResource;

public final class ChemicalResource implements RegisteredResource<Chemical> {
    public static final ChemicalResource EMPTY = null;

    public static ChemicalResource of(ChemicalStackTemplate template) {
        throw new AssertionError();
    }

    @Override
    public Chemical value() {
        throw new AssertionError();
    }

    @Override
    public Holder<Chemical> typeHolder() {
        throw new AssertionError();
    }

    @Override
    public boolean isEmpty() {
        throw new AssertionError();
    }
}
