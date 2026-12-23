package industrialnexus.back;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

@FunctionalInterface
public interface ExtendedScreenHandlerType$ExtendedFactory<T extends AbstractContainerMenu, D> { T create(int id, Inventory inventory, D data); }
