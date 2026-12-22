# Industrial Nexus

把 Refined Storage 2、Iron Furnaces、Industrial Foregoing 和 Extreme Reactors 2 放進一個 NeoForge JAR 的**非官方**整合。
每個模組都可以獨立開關，缺少依賴時只會關閉需要它的那一個。

**Minecraft 26.4.1 下載：** [0.6.0 JAR](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/raw/26.4.1/downloads/industrialnexus-neoforge-26.4.1-0.6.0.jar)（測試版）

玩 26.1.2 的話，請看 [`main` 分支](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/tree/main)。

> **尚未上傳到 CurseForge。** 上傳之前，需要先取得各原作者的許可。

| 模組 | 版本 | 需要另外安裝 |
|---|---|---|
| Iron Furnaces | 4.4.2 | 無 |
| Refined Storage 2 | 3.2.1 | 無 |
| Industrial Foregoing | 3.7.5 | 無（已包含非官方移植的 Titanium） |
| Extreme Reactors 2（**非官方重寫版**） | 以 2.4.27 為準 | 無（不需要 ZeroCore 2） |

需要 Minecraft 26.4.1 和 NeoForge 26.4.1.5-beta 或以上。**NeoForge 26.4.1 仍是 beta 版。**

這幾個 mod 都還沒有官方的 26.4.1 版，這裡全部是自行移植的。**有問題請在這裡回報，不要找原作者。**

可選：[JEI](https://modrinth.com/mod/jei)（26.4.1 版的 JEI 還需要 [MezzConfig](https://modrinth.com/mod/mezzconfig)）。

### 26.4.1 暫時沒有的功能

以下 mod 還沒有 26.4.1 版，所以相關功能在這個版本用不到：

- **Patchouli：** Extreme Reactors 2 和 Industrial Foregoing 的遊戲內說明書。
- **CC: Tweaked：** 電腦端口（方塊仍在，但沒有作用）。
- **Mekanism：** 氣體端口。
- **EMI、FTB Chunks：** 相關的配方顯示和領地支援。

Refined Storage 2 供開發者使用的網絡除錯畫面已移除。

## 使用

1. 把 `industrialnexus-neoforge-26.4.1-*.jar` 放進 `mods` 資料夾，不用另外安裝 Titanium。
2. 想關閉某個模組，在 `config/industrialnexus-modules.properties` 把它改成 `false`，然後重新啟動。伺服器和所有玩家的設定要一致。

在遊戲輸入 `/industrialnexus` 可以看到哪些模組已啟用。關閉的原因寫在 log，搜尋 `[Industrial Nexus]`。
如果另外裝了其中一個 mod 的獨立版本，會自動改用獨立版本。

**注意：** 關閉模組後，現有世界裡屬於它的方塊和物品會消失。請先備份。
**從 26.1.2 升級舊世界：** 只測試過 Extreme Reactors 2 的機器（升級後正常運作），其他三個模組沒有測試。升級前一定要備份。

## Titanium

Industrial Foregoing 需要前置 mod Titanium，而它還沒有 26.4.1 版。Titanium 的授權是 LGPL-3.0，容許修改和再發佈，所以這裡附上一個非官方的移植版。
它是獨立的 JAR，放在這個 JAR 裡面；原始碼和修改清單在 [`modules/titanium`](modules/titanium/CHANGES-26.4.1.md)。

- 如果你自己在 `mods` 資料夾放了 Titanium，會改用你的版本（需要 4.0.19-nexus.1 或以上）。
- 關閉 Industrial Foregoing 後，附帶的 Titanium 也不會載入。

## Extreme Reactors 2 非官方重寫版

原作者 ZeroNoRyouki 還沒有推出 26.4.1 版本，而且原版需要 ZeroCore 2（All Rights Reserved，不可以放進這個 JAR）。
所以這裡的程式碼是重新寫的：素材、翻譯、配方和計算公式來自 Extreme Reactors 2（MIT），原本由 ZeroCore 2 負責的部分全部自行編寫，沒有使用它的程式碼。
**這不是官方版本，有問題請不要找原作者。**

- **包含：** 反應堆、渦輪機（基礎和強化）、再處理器、流化器、儲能庫、礦物生成、JEI 配方和反應物對照表。
- **儲能庫狀態顯示器：** 裝在儲能庫外牆，直接顯示電量和每 tick 的輸入輸出。原版的這個方塊沒有完成（沒有外觀、配方和功能），所以外觀、配方和功能都是這裡自行設計的。
- **遊戲內說明書、電腦端口、Mekanism 端口：** 要等 Patchouli、CC: Tweaked 和 Mekanism 推出 26.4.1 版，見上文。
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

需要 JDK 25：

```bash
./gradlew bundle
```

成品在 `build/libs/`。

## 架構

- `loader/`：在 NeoForge 掃描 mod 之前執行，決定載入哪些內嵌 JAR。沒有載入的模組，它的 class、mixin、配方和素材完全不會被碰到。
- `core/`：一定會載入的小型 mod，提供 `/industrialnexus` 指令。
- `modules/`：各 mod（和 Titanium）的原始碼，保留原本的 mod ID。
- 模組清單和依賴寫在 `loader/src/main/resources/META-INF/nexus-modules.properties`。

## 授權

本專案自己的程式碼是 MIT。`modules/` 屬於各原作者（`modules/extremereactors/` 是重寫的程式碼加上原作的素材），詳見 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。
