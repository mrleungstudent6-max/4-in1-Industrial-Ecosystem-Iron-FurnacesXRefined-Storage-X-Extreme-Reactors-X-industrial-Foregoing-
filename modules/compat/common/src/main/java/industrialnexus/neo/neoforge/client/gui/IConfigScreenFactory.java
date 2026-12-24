package industrialnexus.neo.neoforge.client.gui;

import industrialnexus.neo.fml.ModContainer;
import net.minecraft.client.gui.screens.Screen;

public interface IConfigScreenFactory {
    Screen createScreen(ModContainer container, Screen modListScreen);
}
