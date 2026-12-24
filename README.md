# Industrial Nexus

把 Refined Storage 2、Iron Furnaces、Industrial Foregoing 和 Extreme Reactors 2 放進一個 JAR 的**非官方**整合。
每個模組都可以獨立開關，缺少依賴時只會關閉需要它的那一個。

**Minecraft 1.18.2 下載**（測試版）：

| Loader | 下載 | 需要 |
|---|---|---|
| Forge | [0.12.0](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/raw/1.18.2/downloads/industrialnexus-forge-1.18.2-0.12.0.jar) | Forge 40.2.0 或以上（建議 40.3.12），Java 17 |
| Fabric | [0.12.0](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/raw/1.18.2/downloads/industrialnexus-fabric-1.18.2-0.12.0.jar) | Fabric Loader 0.20.0 或以上，加上 [Fabric API](https://modrinth.com/mod/fabric-api) 0.77.0 或以上，Java 17 |

**用 Forge 1.18.2？** 這些 mod 的作者自己也有 Forge 1.18.2 版（內容較舊），兩者不可以同時運作：裝了官方版的模組會自動改用官方版。
已有官方版世界的話，請繼續用官方版。

其他 Minecraft 版本：[26.4.1](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/tree/26.4.1)、[26.1.2](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/tree/main)、[1.21.11](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/tree/1.21.11)、[1.21.1](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/tree/1.21.1)、[1.20.1](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/tree/1.20.1)、[1.19.2](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/tree/1.19.2)。

> **尚未上傳到 CurseForge。** 上傳之前，需要先取得各原作者的許可。

| 模組 | 版本 | 需要另外安裝 |
|---|---|---|
| Iron Furnaces | 4.3.2 | 無 |
| Refined Storage 2 | 2.0.10 | 無 |
| Industrial Foregoing | 3.6.40 | 無（已包含非官方修改的 Titanium 4.0.57） |
| Extreme Reactors 2（**非官方重寫版**） | 以 2.4.27 為準 | 無（不需要 ZeroCore 2） |

這些都是 **1.21.1 版的內容**，改到可以在 1.18.2 運作。**有問題請在這裡回報，不要找原作者。**

可選：

| Mod | 用途 | Forge | Fabric |
|---|---|---|---|
| [JEI](https://modrinth.com/mod/jei)（新版還需要 [MezzConfig](https://modrinth.com/mod/mezzconfig)） | 查配方 | ✔ | ✔ |
| Patchouli | 說明書 | ✔ | ✔ |
| CC: Tweaked | 反應堆的電腦端口 | ✔ | ✔ |
| Jade | 顯示方塊資料 | ✔ | ✔ |
| Mekanism | 反應堆蒸汽經 Mekanism 端口輸出成氣體 | ✔ | 沒有這個 mod 的 Fabric 版 |
| Curios | 把 Infinity Backpack 放在背部格 | ✔ | 沒有 |
| Mod Menu | Refined Storage 2 的設定畫面 | 沒有 | ✔ |

### 和其他版本的分別

- **Forge 的標籤：** 其他 Forge mod 用的 `forge:` 標籤和這裡的 `c:` 標籤已互相接通，例如 `forge:ingots/steel` 的物品可以用在這裡的配方。
- **不是各 mod 舊有的 1.18.2 版：** Refined Storage 2 和舊的 Refined Storage 1 是兩個不同的 mod。用過其他 1.18.2 版的世界不要直接換成這個 JAR。
- **沒有：** EMI 和 FTB Chunks 支援、Extreme Reactors 2 的遊戲內設定畫面（請直接改 `config` 裡的檔案）、浸在模組流體裡時的畫面效果。
- **1.20 和 1.21 才有的東西：** 用到這些版本新增的方塊、物品或附魔的配方和資料不存在於 1.18.2，例如櫻花木、竹和銅燈；1.19 才有的東西也一樣，例如紅樹木、泥巴和幽匿。
- **鍛造台樣板：** 1.18.2 升級獄髓裝備不需要鍛造模板，所以 Refined Storage 2 的鍛造樣板只有「裝備」和「材料」兩格。
- **升級世界：** 沒有測試過把 1.18.2 的世界升級到較新版本，請當作不能升級。

## 使用

1. 把你的 loader 的 `industrialnexus-*-1.18.2-*.jar` 放進 `mods` 資料夾，不用另外安裝 Titanium。
2. 想關閉某個模組，在 `config/industrialnexus-modules.properties` 把它改成 `false`，然後重新啟動。伺服器和所有玩家的設定要一致。

在遊戲輸入 `/industrialnexus` 可以看到哪些模組已啟用。關閉的原因寫在 log，搜尋 `[Industrial Nexus]`。
如果另外裝了其中一個 mod 的獨立版本，會自動改用獨立版本。

**注意：** 關閉模組後，現有世界裡屬於它的方塊和物品會消失。請先備份。

## Titanium

Industrial Foregoing 3.6.40 需要前置 mod Titanium 4，而它沒有 1.18.2 版，也沒有 Fabric 版。Titanium 的授權是 LGPL-3.0，容許修改和再發佈，所以這裡附上一個非官方的修改版。
它是獨立的 JAR，放在這個 JAR 裡面；原始碼和修改清單在 [`modules/titanium`](modules/titanium/CHANGES-1.18.2.md)。

- 如果你自己在 `mods` 資料夾放了 Titanium，會改用你的版本。Forge 1.18.2 的官方 Titanium（3.x）太舊，所以這時會關閉這裡的 Industrial Foregoing，其他模組照常運作。
- 關閉 Industrial Foregoing 後，附帶的 Titanium 也不會載入。
- **單獨安裝：** Titanium 也有獨立的 JAR，不裝這個 4 合 1 也可以用，見 [Titanium 非官方版](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/blob/main/TITANIUM.md)。

## Extreme Reactors 2 非官方重寫版

原版需要 ZeroCore 2（All Rights Reserved，不可以放進這個 JAR）。
所以這裡的程式碼是重新寫的：素材、翻譯、配方和計算公式來自 Extreme Reactors 2（MIT），原本由 ZeroCore 2 負責的部分全部自行編寫，沒有使用它的程式碼。
**這不是官方版本，有問題請不要找原作者。**

- **包含：** 反應堆、渦輪機（基礎和強化）、再處理器、流化器、儲能庫、礦物生成、JEI 配方和反應物對照表。
- **儲能庫狀態顯示器：** 裝在儲能庫外牆，直接顯示電量和每 tick 的輸入輸出。原版的這個方塊沒有完成（沒有外觀、配方和功能），所以外觀、配方和功能都是這裡自行設計的。
- **遊戲內說明書和電腦端口：** 要另外安裝 Patchouli 和 CC: Tweaked。
- **機器砌不成：** 空手右擊任何一個部件，會說明欠缺甚麼。
- **介面和外觀** 與原版相似，但不完全相同。
- **修改機器時** 拆走部件再補回，內部的燃料、流體和能量會保留；整部機器拆掉就會失去。端口物品欄裡的物品會掉落。
- **換回官方版時：** 方塊和物品的 ID 相同，但機器內的燃料、能量和設定不會保留。

## 已知問題

以下都來自原本的 mod 或前置 mod：

- **洗礦產線（Industrial Foregoing）：** Washing Factory 只接受有對應粉末的礦物，需要另一個提供 `c:dusts/*` 的 mod。
- **Mycelial 發電機：** 介面右邊的背景圖示沒有顯示，不影響發電。
- **傳輸器（Industrial Foregoing）：** 介面標題顯示為 `block.industrialforegoing.transporter`，原版也是這樣。

## 編譯

需要 JDK 25、JDK 21 和 JDK 17（Gradle 會自己找）：

```bash
cd fabric && ./gradlew :core:bundle
```

```bash
cd forge && ./gradlew :core:assemble
```

成品在 `fabric/build/libs/` 和 `forge/build/libs/`。

## 架構

- `modules/`：各 mod（和 Titanium）的 1.21.1 原始碼，保留原本的 mod ID。
- `modules/compat/`：相容層，讓為 NeoForge 寫的程式碼在 Fabric 和 Forge 上面運作。
- `fabric/<模組>`、`forge/<模組>`：先把模組編譯成 1.21.1 的 class。
- `fabric/port/tool`：再把這些 class 和資料改成 1.20.1 的寫法，然後用同一個程式改成 1.19.2 的寫法，最後改成 1.18.2 的寫法，兩個 loader 共用；`rules.txt`、`rules-1.19.2.txt` 和 `rules-1.18.2.txt` 是對照表，Forge 另有 `forge/port/rules.txt`、`forge/older/rules.txt` 和 `forge/oldest/rules.txt`。
- `fabric/port/back`、`forge/port/back`：1.20.1 沒有的東西（例如物品的 data components），全部自行編寫。
- `fabric/older/base`、`fabric/older/back`、`forge/older/base`、`forge/older/back`：1.19.2 沒有的東西（例如 `GuiGraphics`），全部自行編寫。
- `fabric/oldest/*`、`forge/oldest/*`：1.18.2 沒有的東西，全部自行編寫。
- `fabric/core`、`forge/core`、`loader/`：啟動部分和模組清單，決定載入哪些內嵌 JAR。沒有載入的模組，它的 class、mixin、配方和素材完全不會被碰到。

## 授權

本專案自己的程式碼是 MIT。`modules/` 屬於各原作者（`modules/extremereactors/` 是重寫的程式碼加上原作的素材），詳見 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。
