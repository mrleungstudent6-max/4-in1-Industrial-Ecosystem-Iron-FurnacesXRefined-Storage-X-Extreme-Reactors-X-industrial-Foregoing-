# Titanium: unofficial version for Fabric and Forge 1.21.1

**This is a modified version.** It is not made, approved or supported by the authors of Titanium. Please report its problems
to Industrial Nexus, not to them.

- Original: https://github.com/InnovativeOnlineIndustries/Titanium, version 4.0.57, branch `1.21`, commit `f1f4dfe`
- Copyright of the original: Horizon Studio (TheCodedOne, Buuz135 and contributors)
- Modified by Industrial Nexus, December 2026
- License: unchanged, GNU LGPL 3.0 ([LICENSE.md](LICENSE.md)), which adds to the GNU GPL 3.0 ([COPYING.GPL-3.0.txt](COPYING.GPL-3.0.txt))
- Source of this version: this folder, and the build scripts `fabric/titanium` and `forge/titanium` in this repository, which show what is
  replaced while it is built (the names `net.neoforged` become `industrialnexus.neo`)

## Using another version

The library is a separate jar inside the Industrial Nexus jar. To use another version, for example one you built from this folder with
`./gradlew :titanium:build` in `fabric/` or `forge/`, put it in the `mods` folder: a separately installed Titanium always replaces the bundled one.

## Versions

- 4.0.57-nexus.5: also accepts Minecraft 1.19 and 1.19.1; the library itself is the same.
- 4.0.57-nexus.3: for Minecraft 1.19.2; the library itself is the same.
- 4.0.57-nexus.2: the correction below.
- 4.0.57-nexus.1: the first one.

## What was changed

There are no new features.

**All loaders:** a container whose block the client does not have closes its screen. In the original it ends the connection to the server.
Changed files: `src/main/java/com/hrznstudio/titanium/container/BasicAddonContainer.java` and
`src/main/java/com/hrznstudio/titanium/client/screen/container/BasicAddonScreen.java`.

- `IScreenAddon` no longer extends the client class `GuiEventListener`, so that a server on Fabric or Forge can load the machines that name it.
  `BasicScreenAddon` has the methods for the mouse and the keyboard instead.
- Listeners name the class of their event, which the event bus of the layer needs.
- Client code was moved out of classes that a server loads.
- The test blocks (only present while developing), the generators of data and the support for Almost Unified are not built.

### Changed files

src/main/java/com/hrznstudio/titanium/Titanium.java
src/main/java/com/hrznstudio/titanium/TitaniumClient.java
src/main/java/com/hrznstudio/titanium/_impl/creative/CreativeFEGeneratorBlock.java
src/main/java/com/hrznstudio/titanium/api/client/IScreenAddon.java
src/main/java/com/hrznstudio/titanium/block/BasicBlock.java
src/main/java/com/hrznstudio/titanium/block_network/NetworkManager.java
src/main/java/com/hrznstudio/titanium/client/screen/ScreenAddonScreen.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/BasicScreenAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/FacingHandlerScreenAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/container/BasicContainerScreen.java
src/main/java/com/hrznstudio/titanium/fluid/TitaniumFluid.java
src/main/java/com/hrznstudio/titanium/module/DeferredRegistryHelper.java
src/main/java/com/hrznstudio/titanium/module/ModuleController.java
src/main/java/com/hrznstudio/titanium/network/NetworkHandler.java
src/main/java/com/hrznstudio/titanium/reward/storage/RewardWorldStorage.java
src/main/java/com/hrznstudio/titanium/util/GenericRecipeCache.java
src/main/java/com/hrznstudio/titanium/util/TagUtil.java
