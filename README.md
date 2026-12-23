# Industrial Nexus

把 Refined Storage 2、Iron Furnaces、Industrial Foregoing 和 Extreme Reactors 2 放進一個 NeoForge JAR 的**非官方**整合。
每個模組都可以獨立開關，缺少依賴時只會關閉需要它的那一個。

下載（全部都是測試版，按你的 Minecraft 版本和 loader 選**一個**）：

| Minecraft | JAR | 詳情 |
|---|---|---|
| 26.4.1 | [NeoForge](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/raw/26.4.1/downloads/industrialnexus-neoforge-26.4.1-0.6.0.jar)、[Fabric](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/raw/26.4.1/downloads/industrialnexus-fabric-26.4.1-0.7.0.jar)、[Forge](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/raw/26.4.1/downloads/industrialnexus-forge-26.4.1-0.7.0.jar) | [`26.4.1` 分支](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/tree/26.4.1) |
| 26.1.2 | [NeoForge](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/raw/main/downloads/industrialnexus-neoforge-26.1.2-0.5.0.jar) | 本頁 |
| 1.21.1 | [NeoForge](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/raw/1.21.1/downloads/industrialnexus-neoforge-1.21.1-0.11.0.jar)、[Fabric](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/raw/1.21.1/downloads/industrialnexus-fabric-1.21.1-0.8.0.jar)、[Forge](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/raw/1.21.1/downloads/industrialnexus-forge-1.21.1-0.8.0.jar) | [`1.21.1` 分支](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/tree/1.21.1) |
| 1.20.1 | [Fabric](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/raw/1.20.1/downloads/industrialnexus-fabric-1.20.1-0.9.0.jar)、[Forge](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/raw/1.20.1/downloads/industrialnexus-forge-1.20.1-0.10.0.jar) | [`1.20.1` 分支](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/tree/1.20.1) |

只想要 Titanium（給開發者和其他 mod 用）？見 [Titanium 非官方版](TITANIUM.md)。

> **尚未上傳到 CurseForge。** 上傳之前，需要先取得各原作者的許可。

| 模組 | 版本 | 需要另外安裝 |
|---|---|---|
| Iron Furnaces | 4.4.2 | 無 |
| Refined Storage 2 | 3.2.1 | 無 |
| Industrial Foregoing | 3.7.5 | [Titanium](https://www.curseforge.com/minecraft/mc-mods/titanium) 4.0.18 或以上 |
| Extreme Reactors 2（**非官方重寫版**） | 以 2.4.27 為準 | 無（不需要 ZeroCore 2）。可選：[Patchouli](https://modrinth.com/mod/patchouli)（說明書）、[CC: Tweaked](https://modrinth.com/mod/cc-tweaked)（電腦端口）、Mekanism（氣體端口，見下文） |

需要 Minecraft 26.1.2 和 NeoForge 26.1.2.126 或以上。26.1.2 的 Patchouli 是 beta 版，CC: Tweaked 是 alpha 版；測試時用的是 Patchouli 26.1-94 和 CC: Tweaked 1.120.0。

## 使用

1. 把 `industrialnexus-neoforge-26.1.2-*.jar` 放進 `mods` 資料夾。
2. 想用 Industrial Foregoing 的話，把 Titanium 也放進去。
3. 想關閉某個模組，在 `config/industrialnexus-modules.properties` 把它改成 `false`，然後重新啟動。伺服器和所有玩家的設定要一致。

在遊戲輸入 `/industrialnexus` 可以看到哪些模組已啟用。關閉的原因寫在 log，搜尋 `[Industrial Nexus]`。
如果另外裝了其中一個 mod 的獨立版本，會自動改用獨立版本。

**注意：** 關閉模組（或移除 Titanium）後，現有世界裡屬於它的方塊和物品會消失。請先備份。

Titanium 要直接放在 `mods` 資料夾；如果它只是內嵌在另一個 mod 裡，會偵測不到。

## Extreme Reactors 2 非官方重寫版

原作者 ZeroNoRyouki 還沒有推出 26.1.2 版本，而且原版需要 ZeroCore 2（All Rights Reserved，不可以放進這個 JAR）。
所以這裡的程式碼是重新寫的：素材、翻譯、配方和計算公式來自 Extreme Reactors 2（MIT），原本由 ZeroCore 2 負責的部分全部自行編寫，沒有使用它的程式碼。
**這不是官方版本，有問題請不要找原作者。**

- **包含：** 反應堆、渦輪機（基礎和強化）、再處理器、流化器、儲能庫、礦物生成、JEI 配方和反應物對照表。
- **儲能庫狀態顯示器：** 裝在儲能庫外牆，直接顯示電量和每 tick 的輸入輸出。原版的這個方塊沒有完成（沒有外觀、配方和功能），所以外觀、配方和功能都是這裡自行設計的。
- **遊戲內說明書：** 裝了 Patchouli 才會出現，用一本書和一個黃鈾錠合成。繁體中文是這裡自行翻譯的，其他語言顯示英文。每部機器都有拆解圖，也可以在世界中顯示投影，跟着砌。
- **電腦端口：** 裝了 CC: Tweaked 才有作用，可以用 Lua 讀取和控制強化級反應堆、強化級渦輪機和儲能庫。用法寫在說明書的「電腦端口」頁。
- **機器砌不成：** 空手右擊任何一個部件，會說明欠缺甚麼。
- **Mekanism 端口：** 裝了 Mekanism 才能合成，把主動冷卻反應堆的蒸汽以 Mekanism 氣體形式抽出，接加壓管道使用（管道要設為抽取）。
  **Mekanism 還沒有推出 26.1.2 版。** 端口是按它原始碼庫 [`26.1` 分支](https://github.com/mekanism/Mekanism/tree/26.1)（10.8.0，未發佈）編寫和測試的。日後正式版的 API 如果不同，只有這個端口會失效，並在 log 說明，不影響其他部分。
- **介面和外觀** 與原版相似，但不完全相同。
- **修改機器時** 拆走部件再補回，內部的燃料、流體和能量會保留；整部機器拆掉就會失去。端口物品欄裡的物品會掉落。
- **換回官方版時：** 方塊和物品的 ID 相同，但機器內的燃料、能量和設定不會保留。

## 已知問題

以下都來自原本的 mod 或前置 mod：

- **洗礦產線（Industrial Foregoing）：** Washing Factory 只接受有對應粉末的礦物，需要另一個提供 `c:dusts/*` 的 mod。
- **Mycelial 發電機：** 介面右邊的背景圖示沒有顯示，不影響發電。
- **說明書的「在世界中顯示」頁（Patchouli 26.1-94 beta）：** 書頁裡的旋轉圖會被裁切，不影響世界中的投影。

## 編譯

需要 JDK 25：

```bash
./gradlew bundle
```

成品在 `build/libs/`。

## 架構

- `loader/`：在 NeoForge 掃描 mod 之前執行，決定載入哪些內嵌 JAR。沒有載入的模組，它的 class、mixin、配方和素材完全不會被碰到。
- `core/`：一定會載入的小型 mod，提供 `/industrialnexus` 指令。
- `modules/`：各 mod 的原始碼，保留原本的 mod ID。
- 模組清單和依賴寫在 `loader/src/main/resources/META-INF/nexus-modules.properties`。

## 授權

本專案自己的程式碼是 MIT。`modules/` 屬於各原作者（`modules/extremereactors/` 是重寫的程式碼加上原作的素材），詳見 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。
