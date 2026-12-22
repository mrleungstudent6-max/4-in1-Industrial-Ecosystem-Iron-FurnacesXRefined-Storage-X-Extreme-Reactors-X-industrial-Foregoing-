# Industrial Nexus

把 Refined Storage 2、Iron Furnaces 和 Industrial Foregoing 放進一個 NeoForge JAR 的**非官方**整合。
每個模組都可以獨立開關，缺少依賴時只會關閉需要它的那一個。

**下載：** [0.1.2 JAR](https://github.com/mrleungstudent6-max/4-in1-Industrial-Ecosystem-Iron-FurnacesXRefined-Storage-X-Extreme-Reactors-X-industrial-Foregoing-/raw/main/downloads/industrialnexus-neoforge-26.1.2-0.1.2.jar)（測試版）

> **尚未上傳到 CurseForge。** 上傳之前，需要先取得各原作者的許可。

| 模組 | 版本 | 需要另外安裝 |
|---|---|---|
| Iron Furnaces | 4.4.2 | 無 |
| Refined Storage 2 | 3.2.1 | 無 |
| Industrial Foregoing | 3.7.5 | [Titanium](https://www.curseforge.com/minecraft/mc-mods/titanium) 4.0.18 或以上 |
| Extreme Reactors 2 | 未包含 | 原作者還沒有推出 26.1.2 版本 |

需要 Minecraft 26.1.2 和 NeoForge 26.1.2.126 或以上。

## 使用

1. 把 `industrialnexus-neoforge-26.1.2-*.jar` 放進 `mods` 資料夾。
2. 想用 Industrial Foregoing 的話，把 Titanium 也放進去。
3. 想關閉某個模組，在 `config/industrialnexus-modules.properties` 把它改成 `false`，然後重新啟動。伺服器和所有玩家的設定要一致。

在遊戲輸入 `/industrialnexus` 可以看到哪些模組已啟用。關閉的原因寫在 log，搜尋 `[Industrial Nexus]`。
如果另外裝了其中一個 mod 的獨立版本，會自動改用獨立版本。

**注意：** 關閉模組（或移除 Titanium）後，現有世界裡屬於它的方塊和物品會消失。請先備份。

Titanium 要直接放在 `mods` 資料夾；如果它只是內嵌在另一個 mod 裡，會偵測不到。

## 已知問題

以下都來自原本的 mod：

- **洗礦產線（Industrial Foregoing）：** Washing Factory 只接受有對應粉末的礦物，需要另一個提供 `c:dusts/*` 的 mod。
- **Mycelial 發電機：** 介面右邊的背景圖示沒有顯示，不影響發電。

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

本專案自己的程式碼是 MIT。`modules/` 屬於各原作者，詳見 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。
