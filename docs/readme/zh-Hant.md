<div align="center">
  <p><strong>閱讀語言</strong><br>
  <a href="../../README.md">English</a> · <a href="es-MX.md">Español (México)</a> · <a href="es.md">Español (neutro)</a> · <a href="fr.md">Français</a> · <a href="it.md">Italiano</a> · <a href="de.md">Deutsch</a> · <a href="pt-BR.md">Português (Brasil)</a><br>
  <a href="pl.md">Polski</a> · <a href="ru.md">Русский</a> · <a href="ja.md">日本語</a> · <a href="ko.md">한국어</a> · <a href="zh-Hans.md">简体中文</a> · <strong>繁體中文</strong></p>
  <img src="../imagenes/cover.png" alt="Pulso Clock">
  <p><strong>一款 Android 鬧鐘，醒來時陪你聊幾句，再依心情推薦音樂。</strong></p>
  <a href="https://github.com/Fliparexx/Pulso-Clock/releases/download/v2.3/Pulso-Android-v2.3.apk"><img alt="下載 APK" src="https://img.shields.io/badge/v2.3-D6FA9D?style=for-the-badge&amp;label=%E4%B8%8B%E8%BC%89%20APK"></a>
  <img alt="Android 10 或更新版本" src="https://img.shields.io/badge/Android-10%2B-3B2D54?style=for-the-badge">
  <p><a href="#pulso-screenshots">應用程式截圖</a> · <a href="#pulso-app-languages">應用程式語言</a> · <a href="#pulso-getting-started">開始使用</a> · <a href="https://github.com/Fliparexx/Pulso-Clock/releases/tag/v2.3">版本 2.3</a> · <a href="../../LICENSE">MIT 授權條款</a></p>
</div>

<a name="pulso-screenshots"></a>

## 應用程式截圖

<table align="center">
  <tr>
    <th scope="col">主畫面</th>
    <th scope="col">晨間聊天</th>
  </tr>
  <tr>
    <td><img src="../capturas/zh-Hant/home.png" alt="主畫面" width="235"></td>
    <td><img src="../capturas/zh-Hant/chat.png" alt="晨間聊天" width="235"></td>
  </tr>
</table>

## 用 Pulso 開啟早晨

- **離線鬧鐘.** 可設定多個鬧鐘，分別指定名稱、重複日期和稍後提醒間隔。若鬧鐘同時響起，可以逐一處理。滑動滑桿就能關閉鬧鐘。
- **每天不同的鈴聲.** Pulso 可以從昨天晨間流程播放過的音訊檔案取出最多 12 秒，當作鬧鐘鈴聲。如果檔案無法使用，或歌曲來自 Spotify、YouTube Music 或 YouTube，Pulso 會使用七種內建鈴聲之一。
- **醒來聊幾句.** 說說你在想什麼。Gemini 依你的用詞和語氣推測心情，Pulso 可以用 Android 的語音合成朗讀回覆。你可以選擇回覆風格，也可以改用文字輸入。
- **聽音樂前的一點鼓勵.** 到 **設定** → **音樂與訊息** 開啟 **每天早上給我鼓勵**。Pulso 會顯示鼓勵訊息，開啟 **朗讀回覆** 後也會朗讀。離線時，**從音樂開始** 也會提供一則訊息。
- **符合你喜好的音樂.** Pulso 會記住你提到或用 **喜歡**、**不喜歡** 標記的藝人、曲風和歌曲。你可以在 **設定** → **已記住的喜好** 查看或清除紀錄。
- **選擇喜歡的播放器.** 可使用 Spotify、YouTube Music、YouTube，或手機裡的音訊檔案。本機檔案可直接播放，外部播放器則依其支援的功能開啟曲目或搜尋結果。 [在 Android 上播放](https://developer.android.com/guide/components/intents-common#Music)

<a name="pulso-app-languages"></a>

## 應用程式語言

到 **設定** → **語言** 選擇 13 種語言之一。Pulso 預設跟隨 Android 的語言設定，必要時使用中性西班牙文。所選語言會用於介面、鬧鐘通知、離線訊息和 Gemini 回覆。朗讀會使用 Android 上安裝的語音。

<a name="pulso-getting-started"></a>

## 開始使用

1. 下載 APK 並安裝在執行 **Android 10 或更新版本** 的裝置上。 [下載 APK](https://github.com/Fliparexx/Pulso-Clock/releases/download/v2.3/Pulso-Android-v2.3.apk)
2. 在 **設定** 新增自己的 Gemini 金鑰，再輕觸 **測試連線**。 [Google AI Studio](https://aistudio.google.com/apikey)
3. 輕觸 **新增鬧鐘**，設定時間、重複日期和稍後提醒間隔。Android 可能要求允許精確鬧鐘、通知和全螢幕提醒。鈴聲大小可用手機的鬧鐘音量調整。
4. 輕觸 **立即試用** 體驗晨間聊天。鬧鐘響起時，輕觸 **與 Pulso 聊聊** 即可開始聊天。

## 隱私權

Pulso 透過 Android 加密金鑰後，再儲存在手機上。聊天時，應用程式會將目前最長 15 秒的語音片段和最近幾輪對話的文字傳給 Gemini。處理完成後，Pulso 會捨棄音訊，並將音樂偏好儲存在手機上。**測試連線** 只會傳送一則範例訊息。 [Gemini API](https://ai.google.dev/api/generate-content)

## 從原始程式碼建置

使用 SDK 35、JDK 17 和 Gradle 8.9，在 Android Studio 開啟專案。選擇 **Build APK(s)** 或執行 `gradle :app:assembleDebug`。套件名稱為 `com.pulso.despertador`。

## 致謝

[@Fliparexx](https://github.com/Fliparexx) 提出構想並主導專案。
