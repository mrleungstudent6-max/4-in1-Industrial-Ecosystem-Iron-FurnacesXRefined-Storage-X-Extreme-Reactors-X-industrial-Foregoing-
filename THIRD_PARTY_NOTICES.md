# Third-party notices

Industrial Nexus is an **unofficial** bundle. It is not made, endorsed or supported by the authors below.
Please report problems with this bundle here, not to them.

## Bundled projects

| Project | Version | Source | Copyright | License |
|---|---|---|---|---|
| Refined Storage 2 | 2.0.10 (`0546c18`) | https://github.com/refinedmods/refinedstorage2 | © 2020 - 2026 Refined Mods | [MIT](modules/refinedstorage/LICENSE.md) |
| Iron Furnaces | 4.3.2 (`41fde02`) | https://github.com/Qelifern/IronFurnacesNeoForge | © 2025 pizzaatime, XenoMustache, Astryxion | [Apache 2.0](modules/ironfurnaces/LICENSE.txt), [NOTICE](modules/ironfurnaces/NOTICE.txt) |
| Industrial Foregoing | 3.6.40 (`3a9c0a5`) | https://github.com/InnovativeOnlineIndustries/Industrial-Foregoing | © 2017 - 2021 Buuz135 | [MIT](modules/industrialforegoing/LICENSE) |
| Extreme Reactors 2, **assets, data and game values only** | 2.4.27 (branch `1.21`) | https://github.com/ZeroNoRyouki/ExtremeReactors2 | © ZeroNoRyouki; based on Big Reactors © Erogenous Beef | MIT, as declared in its mod metadata; [license](modules/extremereactors/LICENSE.txt), [notice](modules/extremereactors/NOTICE.txt) |
| Titanium, **modified** | 4.0.57 (`f1f4dfe`), changed for Fabric and Forge 1.18.2 | https://github.com/InnovativeOnlineIndustries/Titanium | © Horizon Studio (TheCodedOne, Buuz135) | [LGPL 3.0](modules/titanium/LICENSE.md), which adds to the [GPL 3.0](modules/titanium/COPYING.GPL-3.0.txt) |
| NeoForge, **parts of it** | 21.1.268 | https://github.com/neoforged/NeoForge | © Forge Development LLC, NeoForged and contributors | [LGPL 2.1 only](modules/compat/neoforge/LICENSE-LGPL-2.1.txt), [notice](modules/compat/neoforge/NOTICE.md) |
| Night Config, unmodified, only for Fabric | 3.8.3 | https://github.com/TheElectronWill/night-config | © TheElectronWill | LGPL 3.0 (same text as for Titanium) |
| Cloth Config, unmodified, only for Fabric | 6.5.102 | https://github.com/shedaniel/cloth-config | © shedaniel | LGPL 3.0; its jar holds its own license, and Basic Math, which it needs |
| Team Reborn Energy, unmodified, only for Fabric | 2.2.0 | https://github.com/TechReborn/Energy | © Team Reborn | MIT; its jar holds the license |
| Fabric API, **its lists of common tags only**, modified | 0.116.19 | https://github.com/FabricMC/fabric | © FabricMC | [Apache 2.0](fabric/port/back/LICENSE-fabric-api.txt), [notice](fabric/port/back/NOTICE.md) |
| abego TreeLayout (inside Refined Storage 2) | | https://github.com/abego/treelayout | © 2011 abego Software GmbH | BSD 3-Clause, full text below |

Each bundled mod jar contains its own license files as well.

## What was changed

- **All modules (December 2026):** they are the versions for Minecraft 1.21.1. While building, two things happen to them:
  - Their references to `net.neoforged` are renamed to `industrialnexus.neo`, a layer in `modules/compat/` that does on Fabric and Forge what they
    expect of NeoForge. That layer is a separate, replaceable jar inside the combined one. Its directory `neoforge/` comes from NeoForge and
    stays under the LGPL 2.1; the rest was written for this project.
  - The compiled classes and the resources are changed for Minecraft 1.20.1 by the program in `fabric/port/tool`. What 1.20.1 lacks is in the library in
    `fabric/port/back` and `forge/port/back`. Both were written for this project and contain no code of Minecraft. A few classes have a form of their own for
    1.20.1, in `fabric/port/<module>` and `forge/port/<module>`.
  - The same program then changes the result for Minecraft 1.19.2. What 1.19.2 lacks is in `base` and `back` in `fabric/older` and `forge/older`, also
    written for this project. Classes with a form of their own for 1.19.2 are in `fabric/older/<module>` and `forge/older/<module>`.
  - At last it changes that for Minecraft 1.18.2, in the same way. What 1.18.2 lacks and the classes with a form of their own are in `fabric/oldest` and
    `forge/oldest`, also written for this project.

- **Titanium:** the library is a separate, replaceable jar inside this one. What was changed, and how to replace it, is
  written in [CHANGES-1.18.2.md](modules/titanium/CHANGES-1.18.2.md), [CHANGES-1.19.2.md](modules/titanium/CHANGES-1.19.2.md), [CHANGES-1.20.1.md](modules/titanium/CHANGES-1.20.1.md) and [CHANGES-1.21.1.md](modules/titanium/CHANGES-1.21.1.md).

- **Refined Storage 2:** the smithing table patterns work without a template, which 1.18.2 does not have; the changed files say so at their top.
  Its sources for Fabric are included. A few classes have another form for 1.20.1, 1.19.2 and 1.18.2 (`port/refinedstorage`, `older/refinedstorage`, `oldest/refinedstorage`). Its tests and build scripts are not included.
- **Iron Furnaces:** `IronFurnaces` names the classes of its events, and `ItemRainbowCoal` reads its damage from the stack.
  The menus also work when the client does not have the block (`ClientTile`, new), which used to end the connection. Nothing else was changed.
- **Industrial Foregoing:**
  - `ExplosionHelper`, `ProcessExplosion` and `ShortPos2` are **not included**. Upstream marks them as adapted from
    Draconic Evolution and BrandonsCore, which are not under an open source license. `ProcessExplosion` was written
    from scratch to replace them, and `ExplosionTickHandler` was adjusted to it. The Infinity Nuke therefore digs a
    differently shaped crater than the original.
  - Listeners name the classes of their events, client code was moved out of classes that a server loads, and the JEI pages take their
    fluids through `JeiFluids`, which each loader has its own version of.
  - `InfinityBackpackTile`: does nothing while it holds no backpack. A backpack block placed without its item, for
    example with `/setblock`, used to crash the server and then the world on every load.
  - The screens of the conveyor and the transporter close when the client does not have the block or the upgrade, instead of ending the connection.
  - `assets/cat.jpg` is not included. Nothing uses it and its origin is unknown.
- **Extreme Reactors 2:** this is an **unofficial rewrite**, not a port of the original jar. ZeroNoRyouki did not write,
  approve or support it. Textures, models, translations, recipes, loot tables, tags, world generation data and formulas
  come from the original and were adjusted. All Java code is new. Everything the original takes from ZeroCore 2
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
