# Titanium: unofficial version for Minecraft 26.1.2

**This is a modified version.** It is not made, approved or supported by the authors of Titanium. Please report its problems
to Industrial Nexus, not to them.

- Original: https://github.com/InnovativeOnlineIndustries/Titanium, version 4.0.19, branch `26.1.2`, commit `fd03829bc54ce79653f82080c04cf288fb6a20c8`
- Copyright of the original: Horizon Studio (TheCodedOne, Buuz135 and contributors)
- Modified by Industrial Nexus, December 2026
- License: unchanged, GNU LGPL 3.0 ([LICENSE.md](LICENSE.md)), which adds to the GNU GPL 3.0 ([COPYING.GPL-3.0.txt](COPYING.GPL-3.0.txt))
- Source of the NeoForge version: `src/main` in this folder
- Source of the Fabric and Forge versions: the same, with the files in `src/multiloader` in place of those with the same path, and the build scripts `fabric/titanium` and `forge/titanium` in this repository, which show what is
  replaced while it is built (the names `net.neoforged` become `industrialnexus.neo`)

## Using another version

The library is a separate jar inside the Industrial Nexus jar. To use another version, for example one you built from this folder with
`./gradlew :modules:titanium:standalone` (NeoForge) or `./gradlew :titanium:standalone` in `fabric/` or `forge/`, put it in the `mods`
folder: a separately installed Titanium always replaces the bundled one. On NeoForge that can also be the one of its authors.

## The jar on its own

`titanium-unofficial-*.jar` is this library without the rest of Industrial Nexus. The ones for Fabric and Forge hold the compatibility
layer as a jar inside (`modules/compat`, partly from NeoForge, LGPL 2.1; its licence is in that jar). On Fabric that one holds Night Config
(LGPL 3.0) and Team Reborn Energy (MIT), both unmodified. Mods for them have to be written against that layer; mods made for Titanium on NeoForge
do not run there.

## Versions

- 4.0.19-nexus.13: what is in the slots of a machine is no longer lost when the machine is removed.
- 4.0.19-nexus.5: a tank or inventory whose content no longer exists, because the mod it came from was removed, keeps its size and has an
  empty slot there. In the original it gets smaller, and a machine that uses it can crash the world (`FluidTankComponent`, `InventoryComponent`).
  The files for Fabric and Forge also accept Minecraft 26.1 and 26.1.1.
- 4.0.19-nexus.1: the first one.

## What was changed

There are no new features.

**All loaders:** a container whose block the client does not have closes its screen. In the original it ends the connection to the server.
Changed files: `src/main/java/com/hrznstudio/titanium/container/BasicAddonContainer.java` and
`src/main/java/com/hrznstudio/titanium/block/BasicBlock.java`.
`src/main/java/com/hrznstudio/titanium/block/tile/BasicTile.java`.
`src/main/java/com/hrznstudio/titanium/client/screen/container/BasicAddonScreen.java`.

The size of a tank or inventory with content that no longer exists stays the same (nexus.5):
`src/main/java/com/hrznstudio/titanium/component/fluid/FluidTankComponent.java` and
`src/main/java/com/hrznstudio/titanium/component/inventory/InventoryComponent.java`.

**NeoForge:** nothing else but `META-INF/neoforge.mods.toml`, which says that this is an unofficial build.

**Fabric and Forge:**

- Listeners name the class of their event, which the event bus of the layer needs.
- Client code was moved out of classes that a server loads.
- `ModuleController.addDataProvider` does not exist, and the test blocks (only present while developing) are not built.
- `TitaniumLootTableProvider` and `BlockItemModelGeneratorProvider` are made with a `PackOutput`.

### Changed files for Fabric and Forge

src/multiloader/java/com/hrznstudio/titanium/Titanium.java
src/multiloader/java/com/hrznstudio/titanium/TitaniumClient.java
src/multiloader/java/com/hrznstudio/titanium/block_network/NetworkManager.java
src/multiloader/java/com/hrznstudio/titanium/datagenerator/loot/TitaniumLootTableProvider.java
src/multiloader/java/com/hrznstudio/titanium/datagenerator/loot/block/BasicBlockLootTables.java
src/multiloader/java/com/hrznstudio/titanium/datagenerator/model/BlockItemModelGeneratorProvider.java
src/multiloader/java/com/hrznstudio/titanium/module/ModuleController.java
src/multiloader/java/com/hrznstudio/titanium/network/NetworkHandler.java
src/multiloader/java/com/hrznstudio/titanium/reward/storage/RewardWorldStorage.java
