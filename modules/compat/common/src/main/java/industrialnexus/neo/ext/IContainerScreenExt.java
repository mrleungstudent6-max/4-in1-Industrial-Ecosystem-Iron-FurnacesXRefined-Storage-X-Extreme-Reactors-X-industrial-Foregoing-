package industrialnexus.neo.ext;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.jspecify.annotations.Nullable;

/** Methods that NeoForge adds to the screens of menus. */
public interface IContainerScreenExt {
    private AbstractContainerScreen<?> self() { return (AbstractContainerScreen<?>) this; }

    default int getLeftPos() { return self().leftPos; }

    default int getTopPos() { return self().topPos; }

    default int getImageWidth() { return self().imageWidth; }

    default int getImageHeight() { return self().imageHeight; }


    default int getGuiLeft() { return ((net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>) this).leftPos; }

    default int getGuiTop() { return ((net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>) this).topPos; }
}
