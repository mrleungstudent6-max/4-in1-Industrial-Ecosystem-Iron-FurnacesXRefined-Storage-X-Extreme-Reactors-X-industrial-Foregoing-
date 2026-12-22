package industrialnexus.neo.neoforge.common.extensions;

import industrialnexus.neo.platform.Services;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public interface IMenuTypeExtension {
    static <T extends AbstractContainerMenu> MenuType<T> create(ExtendedMenuSupplier<T> factory) { return Services.PLATFORM.createMenuType(factory); }
}
