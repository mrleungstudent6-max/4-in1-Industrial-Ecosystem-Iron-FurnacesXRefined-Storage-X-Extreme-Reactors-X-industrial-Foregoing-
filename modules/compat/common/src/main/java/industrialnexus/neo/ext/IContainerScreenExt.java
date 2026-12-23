package industrialnexus.neo.ext;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.jetbrains.annotations.Nullable;

/** Methods that NeoForge adds to the screens of menus. */
public interface IContainerScreenExt {
    private AbstractContainerScreen<?> self() { return (AbstractContainerScreen<?>) this; }

    default int getGuiLeft() { return self().leftPos; }

    default int getGuiTop() { return self().topPos; }

    default int getXSize() { return self().imageWidth; }

    default int getYSize() { return self().imageHeight; }

}
