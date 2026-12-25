// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.10.
package com.refinedmods.refinedstorage.fabric.modmenu;

import com.refinedmods.refinedstorage.fabric.ConfigImpl;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.autoconfig.AutoConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ModMenuApiImpl implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> AutoConfig.getConfigScreen(ConfigImpl.class, parent).get();
    }
}
