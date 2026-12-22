/*
 * Copyright 2025 pizzaatime and XenoMustache
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

// Modified for Industrial Nexus (2026-12): ported to Minecraft 26.4.1.
package ironfurnaces.init;

import ironfurnaces.IronFurnaces;
import ironfurnaces.gui.BlockWirelessEnergyHeaterScreen;
import ironfurnaces.gui.furnaces.*;
import ironfurnaces.gui.furnaces.other.BlockAllthemodiumFurnaceScreen;
import ironfurnaces.gui.furnaces.other.BlockUnobtainiumFurnaceScreen;
import ironfurnaces.gui.furnaces.other.BlockVibraniumFurnaceScreen;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.function.Supplier;

public class ClientSetup {

    private static final DependentDeferredRegister.MenuScreen SCREENS = DependentDeferredRegister.createMenuScreens(IronFurnaces.MOD_ID);

    @SuppressWarnings("unchecked")
    private static <M extends AbstractContainerMenu, S extends Screen & MenuAccess<M>> void register(Supplier<MenuType<M>> menu, MenuScreens.ScreenConstructor<M, S> screen) {
        SCREENS.registerScreen((DeferredHolder<MenuType<?>, MenuType<M>>) (Object) menu, screen);
    }

    public static void init(final IEventBus bus) {
            register(Registration.IRON_FURNACE_CONTAINER, BlockIronFurnaceScreen::new);
            register(Registration.GOLD_FURNACE_CONTAINER, BlockGoldFurnaceScreen::new);
            register(Registration.DIAMOND_FURNACE_CONTAINER, BlockDiamondFurnaceScreen::new);
            register(Registration.EMERALD_FURNACE_CONTAINER, BlockEmeraldFurnaceScreen::new);
            register(Registration.OBSIDIAN_FURNACE_CONTAINER, BlockObsidianFurnaceScreen::new);
            register(Registration.CRYSTAL_FURNACE_CONTAINER, BlockCrystalFurnaceScreen::new);
            register(Registration.NETHERITE_FURNACE_CONTAINER, BlockNetheriteFurnaceScreen::new);
            register(Registration.COPPER_FURNACE_CONTAINER, BlockCopperFurnaceScreen::new);
            register(Registration.SILVER_FURNACE_CONTAINER, BlockSilverFurnaceScreen::new);
            register(Registration.MILLION_FURNACE_CONTAINER, BlockMillionFurnaceScreen::new);
            register(Registration.HEATER_CONTAINER, BlockWirelessEnergyHeaterScreen::new);


            register(Registration.ALLTHEMODIUM_FURNACE_CONTAINER, BlockAllthemodiumFurnaceScreen::new);
            register(Registration.VIBRANIUM_FURNACE_CONTAINER, BlockVibraniumFurnaceScreen::new);
            register(Registration.UNOBTAINIUM_FURNACE_CONTAINER, BlockUnobtainiumFurnaceScreen::new);
            SCREENS.register(bus);




    }

}