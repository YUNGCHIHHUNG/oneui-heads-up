# One UI Heads-Up

One UI-inspired dark OLED heads-up notification & quick reminder Android app (Kotlin / Material 3).

靈感來自 Samsung One UI 視覺語彙的深色 OLED 抬頭懸浮提醒與快速提醒 Android 應用程式，專為單手操作體驗設計。

---

## 專案簡介 / Overview

**繁體中文**  
`oneui-heads-up` 是一款採用 Kotlin 與 Material 3 打造的輕量級 Android 快速提醒應用程式。介面以純黑 OLED（`#000000`）為基底，搭配 26dp 圓角深灰卡片（`#17171A`）與 One UI 藍（`#3E91FF`）強調色，提供清晰、省電且適合單手操控的提醒建立與通知測試體驗。

**English**  
`oneui-heads-up` is a lightweight Android quick-reminder application built with Kotlin and Material 3. Designed around Samsung One UI visual principles and one-handed ergonomics, it pairs a pure black OLED surface (`#000000`) with 26dp rounded dark cards (`#17171A`) and One UI Blue (`#3E91FF`) accents for crisp, battery-friendly reminder management.

---

## 核心功能 / Core Features

- **高優先級抬頭通知 / High-Priority Heads-Up Notifications**: 使用 `IMPORTANCE_HIGH` 通知頻道，確保重要提醒以懸浮橫幅方式即時顯示。
- **一鍵測試抬頭通知 / One-Tap Test Notification**: 內建快速測試按鈕，可即時觸發並預覽抬頭通知效果。
- **通知列直接操作 / Direct Shade Actions**: 支援在通知列直接點擊「延後 5 分鐘（Snooze 5 min）」或「完成（Done）」，無需開啟應用程式。
- **提醒分類標籤 / Reminder Category Tags**: 可為每筆提醒設定分類標籤，方便快速辨識與篩選。
- **Android 13+ 權限管理 / Permission Management**: 完整處理 Android 13（API 33+）`POST_NOTIFICATIONS` 執行期權限請求與狀態引導。
- **本機持久化儲存 / Local Persistence**: 所有提醒資料皆透過 JSON 格式保存於裝置本機，重啟後仍可保留。

---

## 專案結構 / Project Structure

```text
oneui-heads-up/
├── app/
│   └── src/
│       └── main/
│           ├── java/com/brian378212/oneuiheadsup/
│           │   ├── MainActivity.kt
│           │   ├── HeadsUpReminder.kt
│           │   ├── HeadsUpNotificationHelper.kt
│           │   └── HeadsUpActionReceiver.kt
│           └── res/
├── docs/
│   └── ARCHITECTURE.md
├── .github/
│   └── workflows/
├── gradle/
│   └── wrapper/
│       └── gradle-wrapper.properties
├── .gitignore
├── build.gradle.kts
├── gradle.properties
├── settings.gradle.kts
└── README.md
```

---

## 建置與執行 / Build & Run

### 需求環境 / Prerequisites
- **JDK**: 17
- **Android SDK**: API 34 (compileSdk / targetSdk 34)
- **Gradle**: 8.7 (via Gradle Wrapper)

### 建置指令 / Build Command

```bash
./gradlew assembleDebug
```

Debug APK 輸出位置 / Output APK path:
`app/build/outputs/apk/debug/app-debug.apk`

---

## GitHub Actions CI

專案於 `.github/workflows/` 規劃自動化持續整合（CI）流程，於每次推送或 Pull Request 至 `main` 分支時自動執行：
1. 設定 JDK 17 與 Android SDK 34 環境
2. 快取 Gradle 依賴項
3. 執行 `./gradlew assembleDebug` 驗證建置並上傳 Debug APK Artifact

*Automated CI workflows under `.github/workflows/` run on pushes and pull requests to `main`, configuring JDK 17 and Android SDK 34, caching Gradle dependencies, running `./gradlew assembleDebug`, and uploading the debug APK artifact.*
