# Industrial Nexus

把 Refined Storage 2、Iron Furnaces、Industrial Foregoing 和 Extreme Reactors 2 放進一個 JAR 的**非官方**整合。
每個模組都可以獨立開關，缺少依賴時只會關閉需要它的那一個。

**Minecraft 1.21.1 下載**（測試版，按你用的 loader 選**一個**）：

| Loader | 下載 | 需要 |
|---|---|---|
| NeoForge | [0.11.1](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/raw/1.21.1/downloads/industrialnexus-neoforge-1.21.1-0.11.1.jar) | NeoForge 21.1.209 或以上 |
| Fabric | [0.8.2](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/raw/1.21.1/downloads/industrialnexus-fabric-1.21.1-0.8.2.jar) | Fabric Loader 0.20.0 或以上，加上 [Fabric API](https://modrinth.com/mod/fabric-api) 0.116.0 或以上 |
| Forge | [0.8.2](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/raw/1.21.1/downloads/industrialnexus-forge-1.21.1-0.8.2.jar) | Forge 1.21.1-52.0.40 或以上 |

**用 NeoForge 1.21.1？** 這些 mod 都有官方的 NeoForge 1.21.1 版。兩者可以同時放在 `mods`：裝了官方版的模組會自動改用官方版。已有官方版世界的話，請繼續用官方版。

其他 Minecraft 版本：[26.4.1](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/tree/26.4.1)、[26.1.2](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/tree/main)、[1.21.11](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/tree/1.21.11)、[1.20.1](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/tree/1.20.1)、[1.19.2](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/tree/1.19.2)、[1.18.2](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/tree/1.18.2)。

> **尚未上傳到 CurseForge。** 上傳之前，需要先取得各原作者的許可。

| 模組 | 版本 | 需要另外安裝 |
|---|---|---|
| Iron Furnaces | 4.3.2 | 無 |
| Refined Storage 2 | 2.0.10 | 無 |
| Industrial Foregoing | 3.6.40 | 無（已包含 Titanium 4.0.57；Fabric 和 Forge 用的是非官方修改版） |
| Extreme Reactors 2（**非官方重寫版**） | 以 2.4.27 為準 | 無（不需要 ZeroCore 2） |

除了 Refined Storage 2 有官方 Fabric 版，其他都沒有官方的 Fabric 或 Forge 1.21.1 版。**有問題請在這裡回報，不要找原作者。**

可選：[JEI](https://modrinth.com/mod/jei)（三個 loader 都可以用；NeoForge 版的新 JEI 需要 NeoForge 21.1.238 或以上；新版 JEI 還需要 [MezzConfig](https://modrinth.com/mod/mezzconfig)）。

### NeoForge 版

這四個 mod 原本就是為 NeoForge 寫的，所以這個版本最完整，不需要相容層。以下 mod 全部可選，裝了才有相關功能：

| Mod | 用途 |
|---|---|
| Patchouli | 遊戲內說明書（Extreme Reactors 2 和 Industrial Foregoing） |
| CC: Tweaked | 反應堆的電腦端口 |
| Mekanism | 反應堆蒸汽經 Mekanism 端口輸出成氣體（管道要設為抽取） |
| Curios | 把 Infinity Backpack 放在背部格 |
| Jade | 顯示方塊資料 |
| EMI | 查配方（可以同時安裝；只確認過能啟動，沒有逐頁檢查） |
| FTB Chunks | 領地支援（沒有測試） |

需要 Titanium 的其他 mod（例如 Functional Storage 1.5.7）可以直接用這裡附帶的 Titanium，不用另外安裝。

### Fabric 和 Forge 版的分別

這兩個版本靠一個相容層運作，以下地方和 NeoForge 版不同：

- **只有 Fabric 有：** Patchouli 遊戲內說明書（Extreme Reactors 2 和 Industrial Foregoing）、CC: Tweaked 電腦端口、Jade 支援、Refined Storage 2 的設定畫面。那些 mod 沒有 Forge 1.21.1 版。
- **兩個版本都沒有：** Curios、EMI、FTB Chunks 和 Mekanism 支援、Extreme Reactors 2 的遊戲內設定畫面（請直接改 `config` 裡的檔案）、浸在模組流體裡時的畫面效果。
- **Forge 與其他 mod：** 帶有額外資料的流體（例如藥水）不能送到其他 mod 的容器。Forge 1.21.1 本身也不支援其他 mod 直接讀取物品（例如桶）裡的流體。
- **轉換 loader：** 沒有測試過把同一個世界由一個 loader 搬到另一個。請先備份。

## 使用

1. 把 `industrialnexus-<loader>-1.21.1-*.jar` 放進 `mods` 資料夾，不用另外安裝 Titanium。
2. 想關閉某個模組，在 `config/industrialnexus-modules.properties` 把它改成 `false`，然後重新啟動。伺服器和所有玩家的設定要一致。

在遊戲輸入 `/industrialnexus` 可以看到哪些模組已啟用。關閉的原因寫在 log，搜尋 `[Industrial Nexus]`。
如果另外裝了其中一個 mod 的獨立版本，會自動改用獨立版本。

**注意：** 關閉模組後，現有世界裡屬於它的方塊和物品會消失。請先備份。

## Titanium

Industrial Foregoing 需要前置 mod Titanium。Titanium 的授權是 LGPL-3.0，容許修改和再發佈，所以這裡直接附上：NeoForge 版用原作者的原始碼編譯，只修正了一個斷線問題，並改了 mod 名稱和說明；Fabric 和 Forge 沒有官方版，用的是非官方修改版。
它是獨立的 JAR，放在這個 JAR 裡面；原始碼和修改清單在 [`modules/titanium`](modules/titanium/CHANGES-1.21.1.md)。

- 如果你自己在 `mods` 資料夾放了 Titanium，會改用你的版本（NeoForge 官方 4.0.57 可以用，但沒有上述修正）。
- **單獨安裝：** Titanium 也有獨立的 JAR，不裝這個 4 合 1 也可以用，見 [Titanium 非官方版](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/blob/main/TITANIUM.md)。
- 關閉 Industrial Foregoing 後，附帶的 Titanium 也不會載入。

## Extreme Reactors 2 非官方重寫版

原版需要 ZeroCore 2（All Rights Reserved，不可以放進這個 JAR），官方也只有 NeoForge 1.21.1 版。
所以這裡的程式碼是重新寫的：素材、翻譯、配方和計算公式來自 Extreme Reactors 2（MIT），原本由 ZeroCore 2 負責的部分全部自行編寫，沒有使用它的程式碼。
**這不是官方版本，有問題請不要找原作者。**

- **包含：** 反應堆、渦輪機（基礎和強化）、再處理器、流化器、儲能庫、礦物生成、JEI 配方和反應物對照表。
- **儲能庫狀態顯示器：** 裝在儲能庫外牆，直接顯示電量和每 tick 的輸入輸出。原版的這個方塊沒有完成（沒有外觀、配方和功能），所以外觀、配方和功能都是這裡自行設計的。
- **遊戲內說明書和電腦端口：** NeoForge 和 Fabric 版才有，要另外安裝 Patchouli 和 CC: Tweaked。
- **Mekanism 端口：** 只有 NeoForge 版。
- **機器砌不成：** 空手右擊任何一個部件，會說明欠缺甚麼。
- **介面和外觀** 與原版相似，但不完全相同。
- **修改機器時** 拆走部件再補回，內部的燃料、流體和能量會保留；整部機器拆掉就會失去。端口物品欄裡的物品會掉落。
- **換回官方版時：** 方塊和物品的 ID 相同，但機器內的燃料、能量和設定不會保留。

## 已知問題

以下都來自原本的 mod 或前置 mod：

- **洗礦產線（Industrial Foregoing）：** Washing Factory 只接受有對應粉末的礦物，需要另一個提供 `c:dusts/*` 的 mod。
- **Mycelial 發電機：** 介面右邊的背景圖示沒有顯示，不影響發電。
- **Iron Furnaces 的 Unobtainium 和 Vibranium 升級（只影響 NeoForge）：** 沒有安裝 AllTheModium 時，兩個升級的配方會互相衝突，合成只會得到其中一個。官方版也是這樣。
- **傳輸器（Industrial Foregoing）：** 介面標題顯示為 `block.industrialforegoing.transporter`，原版也是這樣。

## 編譯

需要 JDK 25 和 JDK 21（Gradle 會自己找），Forge 版還需要 JDK 8。

NeoForge：

```bash
./gradlew assemble
```

Fabric：

```bash
cd fabric && ./gradlew :core:bundle
```

Forge：

```bash
cd forge && ./gradlew :core:build
```

成品（包括獨立的 Titanium）在各自的 `build/libs/`。

## 架構

- `modules/`：各 mod（和 Titanium）的原始碼，保留原本的 mod ID。`src/main` 是 NeoForge 版，盡量保持和原作一樣；`src/multiloader` 是 Fabric 和 Forge 改用的檔案。
- `core/`：NeoForge 版的核心 mod。
- `modules/compat/`：相容層，讓為 NeoForge 寫的程式碼在 Fabric 和 Forge 上面運作。
- `fabric/`、`forge/`：這兩個版本的編譯設定和啟動部分。啟動部分決定載入哪些內嵌 JAR；沒有載入的模組，它的 class、mixin、配方和素材完全不會被碰到。
- `loader/`：在 NeoForge 和 Forge 掃描 mod 之前，決定載入哪些內嵌 JAR；也放了模組清單。
- 模組清單和依賴寫在 `loader/src/main/resources/META-INF/nexus-modules.properties`。

## 授權

本專案自己的程式碼是 MIT。`modules/` 屬於各原作者（`modules/extremereactors/` 是重寫的程式碼加上原作的素材），詳見 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。
