# Titanium: unofficial version for Minecraft 1.21.5

**This is a modified version.** It is not made, approved or supported by the authors of Titanium. Please report its problems
to Industrial Nexus, not to them.

- Original: https://github.com/InnovativeOnlineIndustries/Titanium, version 4.0.19, branch `26.1.2`, commit `fd03829bc54ce79653f82080c04cf288fb6a20c8`
- There is no version for Minecraft 1.21.5 from the authors, so this one was made from the one for 26.1.2
- Copyright of the original: Horizon Studio (TheCodedOne, Buuz135 and contributors)
- Modified by Industrial Nexus, December 2026
- License: unchanged, GNU LGPL 3.0 ([LICENSE.md](LICENSE.md)), which adds to the GNU GPL 3.0 ([COPYING.GPL-3.0.txt](COPYING.GPL-3.0.txt))
- Source of the NeoForge version: `src/main` in this folder
- Source of the Fabric and Forge versions: the same, with the files in `src/multiloader` in place of those with the same path, and the build scripts `fabric/titanium` and `forge/titanium` in this repository, which show what is
  replaced while it is built (the names `net.neoforged` become `industrialnexus.neo`)

## Using another version

The library is a separate jar inside the Industrial Nexus jar. To use another version, for example one you built from this folder with
`./gradlew :modules:titanium:standalone` (NeoForge) or `./gradlew :titanium:standalone` in `fabric/` or `forge/`, put it in the `mods`
folder: a separately installed Titanium always replaces the bundled one.

## The jar on its own

`titanium-unofficial-*.jar` is this library without the rest of Industrial Nexus. The ones for Fabric and Forge hold the compatibility
layer as a jar inside (`modules/compat`, partly from NeoForge, LGPL 2.1; its licence is in that jar). On Fabric that one holds Night Config
(LGPL 3.0) and Team Reborn Energy (MIT), both unmodified. Mods for them have to be written against that layer; mods made for Titanium on NeoForge
do not run there.

## Versions

- 4.0.19-nexus.11: the first one for Minecraft 1.21.5. The numbers before it belong to other versions of Minecraft.

## What was changed

There are no new features.

**For Minecraft 1.21.5:**

This version was made from the one for 1.21.11, which is a port of the one for 26.1.2 back to the older game.
In this version, among others:

- `Identifier` is still named `ResourceLocation`, and several classes are in other packages.
- Screens draw with `GuiGraphics` and the `render...` methods, and get mouse and key events as numbers.
- Block entities are drawn at once and not collected first. The classes in `com.hrznstudio.titanium.past` stand for those of the later game.
- Blocks read and write their data as `CompoundTag`. `modules/storage`, written for this project, stands for the `ValueInput` and `ValueOutput` of the later game.
- `modules/models`, also written for this project, stands for the block and item models of the later game.
  Both are part of `transfer.jar` on NeoForge and of `compat.jar` on Fabric and Forge.
- NeoForge has no `net.neoforged.neoforge.transfer` yet. The build replaces that name by `industrialnexus.transfer`, a module of its own
  (`modules/transfer`, partly from the later NeoForge, LGPL 2.1), which also connects to the item, fluid and energy handlers of other mods.
  `titanium-unofficial-neoforge-*.jar` holds it as a jar inside.

**Corrections:**

- A container whose block the client does not have closes its screen. In the original it ends the connection to the server
  (`BasicAddonContainer`, `BasicAddonScreen`).
- A tank or inventory whose content no longer exists, because the mod it came from was removed, keeps its size and has an empty slot there.
  In the original it gets smaller, and a machine that uses it can crash the world (`FluidTankComponent`, `InventoryComponent`).
- What is in the slots of a machine falls out when the machine is removed. In the original it is lost: it looks for the block entity after the game removed it
  (`BasicBlock`, `BasicTile`).

`META-INF/neoforge.mods.toml` says that this is an unofficial version for 1.21.5.

**Fabric and Forge:**

- Listeners name the class of their event, which the event bus of the layer needs.
- Client code was moved out of classes that a server loads.
- `ModuleController.addDataProvider` does not exist, and the test blocks (only present while developing) are not built.
- `TitaniumLootTableProvider` and `BlockItemModelGeneratorProvider` are made with a `PackOutput`.

### Files for Fabric and Forge

src/multiloader/java/com/hrznstudio/titanium/Titanium.java
src/multiloader/java/com/hrznstudio/titanium/TitaniumClient.java
src/multiloader/java/com/hrznstudio/titanium/block_network/NetworkManager.java
src/multiloader/java/com/hrznstudio/titanium/datagenerator/loot/TitaniumLootTableProvider.java
src/multiloader/java/com/hrznstudio/titanium/datagenerator/loot/block/BasicBlockLootTables.java
src/multiloader/java/com/hrznstudio/titanium/datagenerator/model/BlockItemModelGeneratorProvider.java
src/multiloader/java/com/hrznstudio/titanium/module/ModuleController.java
src/multiloader/java/com/hrznstudio/titanium/network/NetworkHandler.java
src/multiloader/java/com/hrznstudio/titanium/reward/storage/RewardWorldStorage.java

### Changed files in `src/main`

src/main/java/com/hrznstudio/titanium/Titanium.java
src/main/java/com/hrznstudio/titanium/TitaniumClient.java
src/main/java/com/hrznstudio/titanium/_impl/test/assetsystem/TestAssetProvider.java
src/main/java/com/hrznstudio/titanium/_impl/test/recipe/TestSerializableRecipe.java
src/main/java/com/hrznstudio/titanium/api/client/DefaultDrawable.java
src/main/java/com/hrznstudio/titanium/api/client/IAsset.java
src/main/java/com/hrznstudio/titanium/api/client/IDrawable.java
src/main/java/com/hrznstudio/titanium/api/client/IScreenAddon.java
src/main/java/com/hrznstudio/titanium/block/BasicBlock.java
src/main/java/com/hrznstudio/titanium/block/tile/ActiveTile.java
src/main/java/com/hrznstudio/titanium/block/tile/BasicTile.java
src/main/java/com/hrznstudio/titanium/block_network/Network.java
src/main/java/com/hrznstudio/titanium/block_network/NetworkManager.java
src/main/java/com/hrznstudio/titanium/block_network/NetworkRegistry.java
src/main/java/com/hrznstudio/titanium/block_network/element/NetworkElement.java
src/main/java/com/hrznstudio/titanium/block_network/element/NetworkElementRegistry.java
src/main/java/com/hrznstudio/titanium/block_network/graph/NetworkGraphScanner.java
src/main/java/com/hrznstudio/titanium/capability/CapabilityItemStackHolder.java
src/main/java/com/hrznstudio/titanium/client/screen/ScreenAddonScreen.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/ArrowButtonScreenAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/AssetScreenAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/BasicButtonAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/BasicScreenAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/EnergyBarScreenAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/FacingHandlerScreenAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/ItemstackFilterScreenAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/LockableOverlayAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/ProgressBarScreenAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/SlotsScreenAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/StateButtonAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/TankScreenAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/TextFieldScreenAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/TextScreenAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/WidgetScreenAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/color/ColorPickerAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/color/HuePickerAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/color/ShadePickerAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/asset/DefaultAssetProvider.java
src/main/java/com/hrznstudio/titanium/client/screen/asset/IAssetProvider.java
src/main/java/com/hrznstudio/titanium/client/screen/container/BasicAddonScreen.java
src/main/java/com/hrznstudio/titanium/client/screen/container/BasicContainerScreen.java
src/main/java/com/hrznstudio/titanium/command/RewardCommand.java
src/main/java/com/hrznstudio/titanium/command/RewardGrantCommand.java
src/main/java/com/hrznstudio/titanium/component/fluid/FluidTankComponent.java
src/main/java/com/hrznstudio/titanium/component/inventory/InventoryComponent.java
src/main/java/com/hrznstudio/titanium/component/progress/ProgressBarComponent.java
src/main/java/com/hrznstudio/titanium/container/BasicAddonContainer.java
src/main/java/com/hrznstudio/titanium/datagenerator/loot/TitaniumLootTableProvider.java
src/main/java/com/hrznstudio/titanium/datagenerator/model/BlockItemModelGeneratorProvider.java
src/main/java/com/hrznstudio/titanium/fluid/ClientFluidTypeExtensions.java
src/main/java/com/hrznstudio/titanium/fluid/TitaniumFluidInstance.java
src/main/java/com/hrznstudio/titanium/fluid/TitaniumFluidRenderProperties.java
src/main/java/com/hrznstudio/titanium/item/BasicItem.java
src/main/java/com/hrznstudio/titanium/jei/TitaniumJEIPlugin.java
src/main/java/com/hrznstudio/titanium/json/IJsonProvider.java
src/main/java/com/hrznstudio/titanium/json/JsonLoader.java
src/main/java/com/hrznstudio/titanium/json/jsondirector/IJsonDirector.java
src/main/java/com/hrznstudio/titanium/json/jsondirector/MapJsonDirector.java
src/main/java/com/hrznstudio/titanium/json/jsonprovider/GenericSerializerJsonProvider.java
src/main/java/com/hrznstudio/titanium/module/ModuleController.java
src/main/java/com/hrznstudio/titanium/network/CompoundSerializableDataHandler.java
src/main/java/com/hrznstudio/titanium/network/NetworkHandler.java
src/main/java/com/hrznstudio/titanium/past/BlockEntityRenderState.java
src/main/java/com/hrznstudio/titanium/past/BlockEntityRenderer.java
src/main/java/com/hrznstudio/titanium/past/CameraRenderState.java
src/main/java/com/hrznstudio/titanium/past/CrumblingOverlay.java
src/main/java/com/hrznstudio/titanium/past/MovingBlockRenderState.java
src/main/java/com/hrznstudio/titanium/past/SubmitNodeCollector.java
src/main/java/com/hrznstudio/titanium/recipe/condition/ContentExistsCondition.java
src/main/java/com/hrznstudio/titanium/recipe/generator/TitaniumShapedRecipeBuilder.java
src/main/java/com/hrznstudio/titanium/recipe/generator/TitaniumShapelessRecipeBuilder.java
src/main/java/com/hrznstudio/titanium/recipe/serializer/CodecRecipeSerializer.java
src/main/java/com/hrznstudio/titanium/recipe/serializer/GenericSerializer.java
src/main/java/com/hrznstudio/titanium/recipe/serializer/JSONSerializableDataHandler.java
src/main/java/com/hrznstudio/titanium/recipe/serializer/SimpleRecipeSerializer.java
src/main/java/com/hrznstudio/titanium/reward/Reward.java
src/main/java/com/hrznstudio/titanium/reward/RewardGiver.java
src/main/java/com/hrznstudio/titanium/reward/RewardManager.java
src/main/java/com/hrznstudio/titanium/reward/storage/EnabledRewards.java
src/main/java/com/hrznstudio/titanium/reward/storage/RewardWorldStorage.java
src/main/java/com/hrznstudio/titanium/tab/TitaniumTab.java
src/main/java/com/hrznstudio/titanium/util/AssetUtil.java
src/main/java/com/hrznstudio/titanium/util/TagUtil.java
src/main/java/com/hrznstudio/titanium/util/TeleportationUtils.java
src/main/resources/META-INF/neoforge.mods.toml
