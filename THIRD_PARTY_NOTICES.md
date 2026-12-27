# Third-party notices

Industrial Nexus is an **unofficial** bundle. It is not made, endorsed or supported by the authors below.
Please report problems with this bundle here, not to them.

## Bundled projects

| Project | Version | Source | Copyright | License |
|---|---|---|---|---|
| Refined Storage 2 | 3.2.1 (`fd249f18`) | https://github.com/refinedmods/refinedstorage2 | © 2020 - 2026 Refined Mods | [MIT](modules/refinedstorage/LICENSE.md) |
| Iron Furnaces | 4.4.2 (`73d9a3fb`) | https://github.com/Qelifern/IronFurnacesNeoForge | © 2025 pizzaatime, XenoMustache, Astryxion | [Apache 2.0](modules/ironfurnaces/LICENSE.txt), [NOTICE](modules/ironfurnaces/NOTICE.txt) |
| Industrial Foregoing | 3.7.5 (`2545fddb`) | https://github.com/InnovativeOnlineIndustries/Industrial-Foregoing | © 2017 - 2021 Buuz135 | [MIT](modules/industrialforegoing/LICENSE) |
| Extreme Reactors 2, **assets, data and game values only** | 2.4.27 (branch `1.21`) | https://github.com/ZeroNoRyouki/ExtremeReactors2 | © ZeroNoRyouki; based on Big Reactors © Erogenous Beef | MIT, as declared in its mod metadata; [license](modules/extremereactors/LICENSE.txt), [notice](modules/extremereactors/NOTICE.txt) |
| Titanium, **modified** | 4.0.19 (`fd03829b`), changed for Minecraft 1.21.2 and 1.21.3, Fabric and Forge | https://github.com/InnovativeOnlineIndustries/Titanium | © Horizon Studio (TheCodedOne, Buuz135) | [LGPL 3.0](modules/titanium/LICENSE.md), which adds to the [GPL 3.0](modules/titanium/COPYING.GPL-3.0.txt) |
| NeoForge, **parts of it**, in the Fabric and Forge versions | 21.11.48 (two files: 26.1.2.126) | https://github.com/neoforged/NeoForge | © Forge Development LLC, NeoForged and contributors | [LGPL 2.1 only](modules/compat/neoforge/LICENSE-LGPL-2.1.txt), [notice](modules/compat/neoforge/NOTICE.md) |
| NeoForge, **parts of it**, in the NeoForge version (`modules/transfer`) | 21.11.48 | https://github.com/neoforged/NeoForge | © NeoForged and contributors | [LGPL 2.1 only](modules/transfer/LICENSE-LGPL-2.1.txt), [notice](modules/transfer/NOTICE.md) |
| MixinExtras, only in the Forge version | 0.5.5 | https://github.com/LlamaLad7/MixinExtras | © LlamaLad7 | MIT; its license is in `META-INF` of the compatibility layer |
| Night Config, unmodified, only in the Fabric version | 3.9.0 | https://github.com/TheElectronWill/night-config | © TheElectronWill | LGPL 3.0 (same text as for Titanium) |
| Cloth Config, unmodified, only in the Fabric version | 16.0.143 | https://github.com/shedaniel/cloth-config | © shedaniel | LGPL 3.0; its jar holds its own license, and Basic Math, which it needs |
| Team Reborn Energy, unmodified, only in the Fabric version | 4.1.0 | https://github.com/TechReborn/Energy | © Team Reborn | MIT; its jar holds the license |
| abego TreeLayout (inside Refined Storage 2) | | https://github.com/abego/treelayout | © 2011 abego Software GmbH | BSD 3-Clause, full text below |

Each bundled mod jar contains its own license files as well.

## What was changed

- **Titanium:** the library is a separate, replaceable jar inside this one. What was changed, which files, and how to replace it is
  written in [CHANGES-1.21.3.md](modules/titanium/CHANGES-1.21.3.md). Its complete source is in `modules/titanium/`.

- **Minecraft 1.21.2 and 1.21.3 (December 2026):** none of the four mods and not Titanium has a version for it from its authors that we know of. The sources for
  26.1.2 were changed to what this older game has: how screens, fluids and models are drawn, how recipes and saved data are written, and names of classes. Every
  file changed for this says so.

- **Where the changes are (December 2026):** `modules/*/src/main` is what the NeoForge version is built from. Files in
  `modules/*/src/multiloader` replace files with the same path there in the Fabric and Forge versions.

- **The Fabric and Forge versions (December 2026):** all four are built from the changed sources in `modules/`. While
  building, their references to `net.neoforged` are renamed to `industrialnexus.neo`, a layer in `modules/compat/` that does on Fabric and
  Forge what they expect of NeoForge. That layer is a separate, replaceable jar inside the combined one. Its directory `neoforge/`, and those files of
  `forge/` that say so, come from NeoForge and stay under the LGPL 2.1; the rest was written for this project. The build scripts in
  `fabric/` and `forge/` show every other replacement. The Fabric version of Refined Storage 2 also uses Refined Storage's own Fabric sources.

- **NeoForge version (December 2026):** the NeoForge for these versions of Minecraft has no `net.neoforged.neoforge.transfer` yet. While building, that name
  and the one of its capabilities are renamed to `industrialnexus.transfer`, the mod in `modules/transfer/`, which holds these classes of a later NeoForge
  and connects them with the item, fluid and energy handlers of the older one. It is a separate, replaceable jar inside the combined one.

- **`modules/storage` and `modules/models`** were written for this project. They stand for classes of the later game that the sources of the four mods use
  (how blocks save their data, and how block and item models are made; the whole system of item models of the later game is written anew there), and are part of `transfer.jar` (NeoForge) or the layer (Fabric and Forge).

- **MixinExtras:** it was only given another package name (`industrialnexus.mixinextras`), as its authors ask of those who include it.

- **Refined Storage 2:** the `silk_touch_upgrade` recipe asked for a book with Silk Touch level 0, so a real Silk Touch
  book was refused. It now asks for level 1. When a block is dyed, its contents are carried over by this mod, because the older game removes them (`BlockColorMap`). Apart from Minecraft 1.21.2 and 1.21.3, nothing else was changed. The Forge version leaves out the debug overlay for networks (`NetworkDebugRenderer`), which has
  no counterpart there. Its tests and build scripts are not included.
- **Iron Furnaces:** removed the `@OnlyIn` annotations, which only caused a warning at startup. The menus also work when the client does not have the block (`ClientTile`, new), which used to end the connection. `IronFurnaces` names the classes of its events. Every changed file says so.
- **Industrial Foregoing:**
  - `ExplosionHelper`, `ProcessExplosion` and `ShortPos2` are **not included**. Upstream marks them as adapted from
    Draconic Evolution and BrandonsCore, which are not under an open source license. `ProcessExplosion` was written
    from scratch to replace them, and `ExplosionTickHandler` was adjusted to it. The Infinity Nuke therefore digs a
    differently shaped crater than the original.
  - `MycelialDataManager`: a generator that no player placed has no owner. Its entry without an owner made saving the world fail, so there is none now.
  - `InfinityBackpackTile`: does nothing while it holds no backpack. A backpack block placed without its item, for
    example with `/setblock`, used to crash the server and then the world on every load.
  - The screens of the conveyor and the transporter close when the client does not have the block or the upgrade, instead of ending the connection.
    `TitaniumMenuMixin` and `TitaniumScreenMixin` (new) do the same for the machines when the Titanium of its authors is used.
  - In the Fabric and Forge versions, listeners name the classes of their events, client code was moved out of classes that a server loads, and the JEI pages take their
    fluids through `JeiFluids`, which each loader has its own version of.
  - `assets/cat.jpg` is not included. Nothing uses it and its origin is unknown.
- **Extreme Reactors 2:** this is an **unofficial rewrite**, not a port of the original jar. ZeroNoRyouki did not write,
  approve or support it. Textures, models, translations, recipes, loot tables, tags, world generation data and formulas
  come from the original and were converted to 1.21.2 and 1.21.3. All Java code is new. Everything the original takes from ZeroCore 2
  was written from scratch.

## Not bundled

- **ZeroCore 2** (all rights reserved): none of its code or assets are included, and it is neither needed nor compiled against.

## Open questions

- The NOTICE of Iron Furnaces says that it may include software or assets from Actually Additions, Extra Utilities 2,
  McJty, CoFH and others, without saying which files. This has to be cleared up with its authors before a release.
- Extreme Reactors 2 declares MIT in its mod metadata, but its repository has no license file. Its author should confirm
  this, and be told about the rewrite, before a release.

## abego TreeLayout

```
BSD 3-Clause License

Copyright (c) 2011, abego Software GmbH, Germany (http://www.abego.org)
All rights reserved.

Redistribution and use in source and binary forms, with or without
modification, are permitted provided that the following conditions are met:

* Redistributions of source code must retain the above copyright notice, this
  list of conditions and the following disclaimer.

* Redistributions in binary form must reproduce the above copyright notice,
  this list of conditions and the following disclaimer in the documentation
  and/or other materials provided with the distribution.

* Neither the name of the copyright holder nor the names of its
  contributors may be used to endorse or promote products derived from
  this software without specific prior written permission.

THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE
FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.

```
