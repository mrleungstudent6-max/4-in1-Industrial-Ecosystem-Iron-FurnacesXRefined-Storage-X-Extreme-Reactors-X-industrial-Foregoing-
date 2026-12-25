# Titanium: unofficial port to Minecraft 26.4.1

**This is a modified version.** It is not made, approved or supported by the authors of Titanium. Please report its problems
to Industrial Nexus, not to them.

- Original: https://github.com/InnovativeOnlineIndustries/Titanium, version 4.0.19, commit `fd03829bc54ce79653f82080c04cf288fb6a20c8`
- Copyright of the original: Horizon Studio (TheCodedOne, Buuz135 and contributors)
- Modified by Industrial Nexus, December 2026
- License: unchanged, GNU LGPL 3.0 ([LICENSE.md](LICENSE.md)), which adds to the GNU GPL 3.0 ([COPYING.GPL-3.0.txt](COPYING.GPL-3.0.txt))
- Source of this version: this folder. The Fabric and Forge versions use the files in `src/multiloader` in place of those with the same path
  in `src/main`, and what the build scripts `fabric/titanium` and `forge/titanium` replace (the names `net.neoforged` become `industrialnexus.neo`)

## Using another version

The library is a separate jar inside the Industrial Nexus jar. To use another version, for example one you built from this folder with
`./gradlew :modules:titanium:standalone` (NeoForge) or `./gradlew :titanium:standalone` in `fabric/` or `forge/`, put it in the `mods` folder: a separately installed Titanium always replaces the bundled one. Industrial
Foregoing accepts version 4.0.19-nexus.1 and above.

## The jar on its own

`titanium-unofficial-*.jar` is this library without the rest of Industrial Nexus. The ones for Fabric and Forge hold the compatibility
layer as a jar inside (`modules/compat`, partly from NeoForge, LGPL 2.1; its licence is in that jar). On Fabric that one holds Night Config
(LGPL 3.0) and Team Reborn Energy (MIT), both unmodified. Mods for them have to be written against that layer; mods made for Titanium on
NeoForge do not run there.

## Versions

- 4.0.19-nexus.13: what is in the slots of a machine is no longer lost when the machine is removed.
- 4.0.19-nexus.5: a tank or inventory whose content no longer exists, because the mod it came from was removed, keeps its size and has an
  empty slot there. In the original it gets smaller, and a machine that uses it can crash the world (`FluidTankComponent`, `InventoryComponent`).
  It also accepts Minecraft 26.4.
- 4.0.19-nexus.3: a container whose block the client does not have closes its screen, instead of ending the connection
  (`BasicAddonContainer`, `BasicAddonScreen`).
- 4.0.19-nexus.2: the two generators of data and `ModuleController.addDataProvider` are back. Nothing changes in the game.
- 4.0.19-nexus.1: the first one, in Industrial Nexus 0.6.0 and 0.7.0. Its source is in commit `6e21e9e2` of this repository.

## What was changed

Apart from the correction in nexus.3, everything below follows changes of Minecraft and NeoForge between 26.1.2 and 26.4.1. There are no new features.

- Screens, renderers and other client content are registered through registries.
- Container screens draw their slots as widgets.
- Mouse buttons: Minecraft now counts them from 1 (SDL). `ScreenMouse` (new) converts them, so screen addons still get 0 for left and 1 for right.
- Fluids no longer have a separate flowing fluid.
- `TitaniumLootTableProvider` is a bootstrap of the registry of loot tables, no longer a data provider, as Minecraft has it now. Its
  constructor only takes the blocks.
- `BlockItemModelGeneratorProvider` writes its files through the cache of the game. Before, the game deleted them again when it had finished.
  It can also be made with a `PackOutput`; on Fabric and Forge only with that.
- On Fabric and Forge, `ModuleController.addDataProvider` does not exist.
- The display name and the description of the mod say that this is an unofficial port.

### Changed files

src/main/java/com/hrznstudio/titanium/block/BasicBlock.java
src/main/java/com/hrznstudio/titanium/Titanium.java
src/main/java/com/hrznstudio/titanium/TitaniumClient.java
src/main/java/com/hrznstudio/titanium/_impl/test/tile/AssetTestTile.java
src/main/java/com/hrznstudio/titanium/_impl/test/tile/MachineTestTile.java
src/main/java/com/hrznstudio/titanium/annotation/config/ConfigFile.java
src/main/java/com/hrznstudio/titanium/api/INBTHandler.java
src/main/java/com/hrznstudio/titanium/api/client/IScreenAddon.java
src/main/java/com/hrznstudio/titanium/api/filter/FilterSlot.java
src/main/java/com/hrznstudio/titanium/block/redstone/RedstoneManager.java
src/main/java/com/hrznstudio/titanium/block/tile/ActiveTile.java
src/main/java/com/hrznstudio/titanium/block/tile/BasicTile.java
src/main/java/com/hrznstudio/titanium/block/tile/IScreenInfoProvider.java
src/main/java/com/hrznstudio/titanium/block_network/NetworkManager.java
src/main/java/com/hrznstudio/titanium/client/fluid/TitaniumFluidModelRegistrar.java
src/main/java/com/hrznstudio/titanium/client/screen/ScreenAddonScreen.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/BasicButtonAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/BasicScreenAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/DragPanelScreenAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/FacingHandlerScreenAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/ItemstackFilterScreenAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/TankScreenAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/TextFieldScreenAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/TextScreenAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/WidgetScreenAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/container/BasicAddonScreen.java
src/main/java/com/hrznstudio/titanium/client/screen/container/BasicContainerScreen.java
src/main/java/com/hrznstudio/titanium/command/RewardCommand.java
src/main/java/com/hrznstudio/titanium/command/RewardGrantCommand.java
src/main/java/com/hrznstudio/titanium/component/bundle/LockableInventoryBundle.java
src/main/java/com/hrznstudio/titanium/component/bundle/TankInteractionBundle.java
src/main/java/com/hrznstudio/titanium/component/energy/EnergyStorageComponent.java
src/main/java/com/hrznstudio/titanium/component/fluid/FluidTankComponent.java
src/main/java/com/hrznstudio/titanium/component/fluid/SidedFluidTankComponent.java
src/main/java/com/hrznstudio/titanium/component/inventory/InventoryComponent.java
src/main/java/com/hrznstudio/titanium/component/inventory/SidedInventoryComponent.java
src/main/java/com/hrznstudio/titanium/component/progress/ProgressBarComponent.java
src/main/java/com/hrznstudio/titanium/config/AnnotationConfigManager.java
src/main/java/com/hrznstudio/titanium/container/BasicAddonContainer.java
src/main/java/com/hrznstudio/titanium/container/addon/UpdatableSlotItemHandler.java
src/main/java/com/hrznstudio/titanium/container/impl/DisableableItemHandlerSlot.java
src/main/java/com/hrznstudio/titanium/container/impl/DisableableSlot.java
src/main/java/com/hrznstudio/titanium/datagenerator/loot/TitaniumLootTableProvider.java
src/main/java/com/hrznstudio/titanium/datagenerator/loot/block/BasicBlockLootTables.java
src/main/java/com/hrznstudio/titanium/datagenerator/model/BlockItemModelGeneratorProvider.java
src/main/java/com/hrznstudio/titanium/filter/ItemStackFilter.java
src/main/java/com/hrznstudio/titanium/fluid/ClientFluidTypeExtensions.java
src/main/java/com/hrznstudio/titanium/fluid/TitaniumFluid.java
src/main/java/com/hrznstudio/titanium/fluid/TitaniumFluidInstance.java
src/main/java/com/hrznstudio/titanium/fluid/TitaniumFluidRenderProperties.java
src/main/java/com/hrznstudio/titanium/item/BasicItem.java
src/main/java/com/hrznstudio/titanium/json/JsonLoader.java
src/multiloader/java/com/hrznstudio/titanium/datagenerator/model/BlockItemModelGeneratorProvider.java
src/multiloader/java/com/hrznstudio/titanium/module/ModuleController.java
src/main/java/com/hrznstudio/titanium/nbthandler/INBTSerializable.java
src/main/java/com/hrznstudio/titanium/nbthandler/NBTManager.java
src/main/java/com/hrznstudio/titanium/nbthandler/data/BlockPosNBTHandler.java
src/main/java/com/hrznstudio/titanium/nbthandler/data/BooleanNBTHandler.java
src/main/java/com/hrznstudio/titanium/nbthandler/data/DoubleNBTHandler.java
src/main/java/com/hrznstudio/titanium/nbthandler/data/EnumNBTHandler.java
src/main/java/com/hrznstudio/titanium/nbthandler/data/FloatNBTHandler.java
src/main/java/com/hrznstudio/titanium/nbthandler/data/IntegerNBTHandler.java
src/main/java/com/hrznstudio/titanium/nbthandler/data/ItemStackHandlerNBTHandler.java
src/main/java/com/hrznstudio/titanium/nbthandler/data/ItemStackNBTHandler.java
src/main/java/com/hrznstudio/titanium/nbthandler/data/LongNBTHandler.java
src/main/java/com/hrznstudio/titanium/nbthandler/data/NBTSerializableNBTHandler.java
src/main/java/com/hrznstudio/titanium/nbthandler/data/ShortNBTHandler.java
src/main/java/com/hrznstudio/titanium/nbthandler/data/StringNBTHandler.java
src/main/java/com/hrznstudio/titanium/nbthandler/data/TankNBTHandler.java
src/main/java/com/hrznstudio/titanium/nbthandler/data/UUIDNBTHandler.java
src/main/java/com/hrznstudio/titanium/network/NetworkHandler.java
src/main/java/com/hrznstudio/titanium/recipe/generator/TitaniumShapedRecipeBuilder.java
src/main/java/com/hrznstudio/titanium/recipe/generator/TitaniumShapelessRecipeBuilder.java
src/main/java/com/hrznstudio/titanium/reward/storage/ClientRewardStorage.java
src/main/java/com/hrznstudio/titanium/reward/storage/EnabledRewards.java
src/main/java/com/hrznstudio/titanium/reward/storage/RewardWorldStorage.java
src/main/java/com/hrznstudio/titanium/util/AssetUtil.java
src/main/java/com/hrznstudio/titanium/util/ItemStackSerialization.java
src/main/java/com/hrznstudio/titanium/util/StringUtil.java
src/main/java/com/hrznstudio/titanium/util/ValueIOSerialization.java
src/main/resources/META-INF/neoforge.mods.toml
