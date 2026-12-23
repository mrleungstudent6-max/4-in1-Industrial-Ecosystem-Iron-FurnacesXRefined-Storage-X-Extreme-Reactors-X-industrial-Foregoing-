# Titanium: unofficial version for Fabric and Forge 1.20.1

**This is a modified version.** It is not made, approved or supported by the authors of Titanium. Please report its problems
to Industrial Nexus, not to them. The authors also have a version of their own for Forge 1.20.1, which is a different and older one.

It is made in two steps:

1. Titanium 4.0.57 for Minecraft 1.21.1 is changed as [CHANGES-1.21.1.md](CHANGES-1.21.1.md) says, which also names the original,
   its copyright and its licence, and is compiled.
2. The compiled classes and the resources are then changed for Minecraft 1.20.1 by a program, December 2026:
   - calls to parts of Minecraft that 1.20.1 does not have, or has in another form, go to the library in `fabric/port/back` and `forge/port/back` of this repository;
   - what became Java 21 by compiling is written for Java 17;
   - recipes, tags, advancements and loot tables get the folders and the form of 1.20.1.

The licence stays the GNU LGPL 3.0 ([LICENSE.md](LICENSE.md)), which adds to the GNU GPL 3.0 ([COPYING.GPL-3.0.txt](COPYING.GPL-3.0.txt)).
The complete source is `modules/titanium`, `fabric/titanium`, `fabric/port/titanium`, `forge/titanium`, `forge/port/titanium` and the program in `fabric/port/tool`.

## Using another version

The library is a separate jar inside the Industrial Nexus jar. To use another version, for example one you built from these folders with
`./gradlew :port-titanium:remapJar` in `fabric/` or `./gradlew :port-titanium:releaseJar` in `forge/`, put it in the `mods` folder: a separately installed Titanium always replaces the bundled one.

## The jar on its own

`titanium-unofficial-*.jar`, built with `./gradlew :port-titanium:standalone` in `fabric/` or `forge/`, is this library without the rest of
Industrial Nexus. It holds the compatibility layer as a jar inside (`modules/compat`, partly from NeoForge, LGPL 2.1; its licence is in that
jar) and what that needs. Mods for it have to be written against that layer. On Forge it must not be installed together with mods that need
the Titanium of its authors (3.x).
