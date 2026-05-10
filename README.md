# WetMonitor-hub (WetHub) Android App

[![Android](https://img.shields.io/badge/Platform-Android-brightgreen.svg)](https://developer.android.com)
[![License](https://img.shields.io/badge/License-Proprietary-red.svg)](http://www.sinopulsar.com)

**WetMonitor-hub** (又稱 **WetHub**) 是一款 Android 網關應用程式，作為 **華星科技 (SinoPulsar)** 智慧感測系統的核心中繼站。它負責掃描周邊的低功耗藍牙 (BLE) 感測器，收集生理數據並將其傳輸至後端伺服器。

## 🌟 主要功能 (Key Features)

- **自動藍牙掃描**：持續掃描附近的 BLE 設備，並即時解析感測器發出的廣播封包。
- **數據解析中心**：
  - 解析體溫數據 (Health Thermometer 格式)。
  - 解析濕度與吐奶偵測數據。
  - 監控感測器電量與收訊強度 (RSSI)。
- **網關中繼功能**：
  - 支援設定遠端伺服器 IP。
  - 將多個感測器的數據彙整後進行雲端上傳。
- **設備列表管理**：即時顯示所有在線感測器的狀態、MAC 地址與數據摘要。
- **自動化連線**：具備自動開啟藍牙與要求定位權限的引導流程，確保掃描功能正常。

## 🛠 技術細節 (Technical Details)

- **藍牙技術**：使用 Android BLE (Bluetooth Low Energy) API 進行數據採集。
- **數據格式**：識別特定的封包標頭（如 `9687`）來過濾並確認華星科技的專屬感測器。
- **後端整合**：預設連接至指定的監測伺服器 IP，支援動態修改。

## 🚀 使用說明 (Usage)

1. **環境準備**：確保手機支援 BLE 功能並已開啟。
2. **啟動 App**：開啟 WetHub，App 會自動要求「定位權限」與「開啟藍牙」（掃描 BLE 必備）。
3. **設定伺服器**：首次啟動時需輸入伺服器 IP 位址（預設為公司內部的測試伺服器）。
4. **自動運作**：App 進入主畫面後會自動開始掃描。當感測器（如 Nursemaid Tag）靠近時，數據會自動出現在清單中並準備上傳。

## ⚠️ 開發者備註 (Developer Notes)

本專案已透過 `.gitignore` 排除以下檔案以維護安全：
- `*.apk`, `*.zip` (編譯產物)
- `*.jks` (簽署金鑰)
- `local.properties` (環境路徑)

---
**開發商**: 華星科技股份有限公司 (SinoPulsar Technology Inc.)  
**官網**: [http://www.sinopulsar.com](http://www.sinopulsar.com)
