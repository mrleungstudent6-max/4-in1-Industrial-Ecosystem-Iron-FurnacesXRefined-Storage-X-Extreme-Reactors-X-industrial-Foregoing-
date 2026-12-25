# Titanium: unofficial version for Minecraft 26.1.1

**This is a modified version.** It is not made, approved or supported by the authors of Titanium. Please report its problems
to Industrial Nexus, not to them.

- Original: https://github.com/InnovativeOnlineIndustries/Titanium, version 4.0.19, branch `26.1.2`, commit `fd03829bc54ce79653f82080c04cf288fb6a20c8`
- There is no version for Minecraft 26.1.1 from the authors, so this one was made from the one for 26.1.2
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

- 4.0.19-nexus.13: what is in the slots of a machine is no longer lost when the machine is removed.
- 4.0.19-nexus.6: the first one for Minecraft 26.1.1. The numbers before it belong to other versions of Minecraft.

## What was changed

There are no new features.

**For Minecraft 26.1.1:**

This version is for NeoForge 26.1 and 26.1.1. For 26.1.2 there is another file. Only the places where the older NeoForge has other methods
were changed.

**Corrections:**

- A container whose block the client does not have closes its screen. In the original it ends the connection to the server
  (`BasicAddonContainer`, `BasicAddonScreen`).
- A tank or inventory whose content no longer exists, because the mod it came from was removed, keeps its size and has an empty slot there.
  In the original it gets smaller, and a machine that uses it can crash the world (`FluidTankComponent`, `InventoryComponent`).
- What is in the slots of a machine falls out when the machine is removed. In the original it is lost: it looks for the block entity after the game removed it
  (`BasicBlock`, `BasicTile`).

`META-INF/neoforge.mods.toml` says that this is an unofficial version for 26.1.1.

### Changed files in `src/main`

src/main/java/com/hrznstudio/titanium/block/BasicBlock.java
src/main/java/com/hrznstudio/titanium/block/tile/BasicTile.java
src/main/java/com/hrznstudio/titanium/block/tile/ActiveTile.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/BasicScreenAddon.java
src/main/java/com/hrznstudio/titanium/client/screen/addon/ItemstackFilterScreenAddon.java
src/main/java/com/hrznstudio/titanium/component/fluid/FluidTankComponent.java
src/main/java/com/hrznstudio/titanium/component/inventory/InventoryComponent.java
src/main/resources/META-INF/neoforge.mods.toml
