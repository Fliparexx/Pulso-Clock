<div align="center">
  <p><strong>表示言語</strong><br>
  <a href="../../README.md">English</a> · <a href="es-MX.md">Español (México)</a> · <a href="es.md">Español (neutro)</a> · <a href="fr.md">Français</a> · <a href="it.md">Italiano</a> · <a href="de.md">Deutsch</a> · <a href="pt-BR.md">Português (Brasil)</a><br>
  <a href="pl.md">Polski</a> · <a href="ru.md">Русский</a> · <strong>日本語</strong> · <a href="ko.md">한국어</a> · <a href="zh-Hans.md">简体中文</a> · <a href="zh-Hant.md">繁體中文</a></p>
  <img src="../imagenes/cover.png" alt="Pulso Clock">
  <p><strong>起きたときの気分に合わせて、短い会話と音楽で朝を始められる Android 向け目覚ましアプリです。</strong></p>
  <a href="https://github.com/Fliparexx/Pulso-Clock/releases/download/v2.3/Pulso-Android-v2.3.apk"><img alt="APK をダウンロード" src="https://img.shields.io/badge/v2.3-D6FA9D?style=for-the-badge&amp;label=APK%20%E3%82%92%E3%83%80%E3%82%A6%E3%83%B3%E3%83%AD%E3%83%BC%E3%83%89"></a>
  <img alt="Android 10 以降" src="https://img.shields.io/badge/Android-10%2B-3B2D54?style=for-the-badge">
  <p><a href="#pulso-screenshots">スクリーンショット</a> · <a href="#pulso-app-languages">アプリの言語</a> · <a href="#pulso-getting-started">使い始める</a> · <a href="https://github.com/Fliparexx/Pulso-Clock/releases/tag/v2.3">リリース 2.3</a> · <a href="../../LICENSE">MIT ライセンス</a></p>
</div>

<a name="pulso-screenshots"></a>

## スクリーンショット

<table align="center">
  <tr>
    <th scope="col">ホーム</th>
    <th scope="col">朝の会話</th>
  </tr>
  <tr>
    <td><img src="../capturas/ja/home.png" alt="ホーム" width="235"></td>
    <td><img src="../capturas/ja/chat.png" alt="朝の会話" width="235"></td>
  </tr>
</table>

## Pulso で始める朝

- **オフラインで鳴るアラーム.** 名前、繰り返す曜日、スヌーズの間隔を指定して、複数のアラームを設定できます。同時に鳴ったアラームは一つずつ操作できます。スライダーを動かすとアラームが止まります。
- **毎日変わるアラーム音.** 前日の朝のルーティンで再生した音声ファイルから、最大12秒間をアラームに使えます。音声ファイルが使えない場合や Spotify、YouTube Music、YouTube の曲を開いた場合は、内蔵の7つのアラーム音の一つが鳴ります。
- **起きたら短い会話.** 今、気になっていることを話してみましょう。Gemini が言葉や話し方から気分を推定します。Pulso は Android の音声合成で返事を読み上げられます。メッセージの話し方を選んだり、文字で入力したりできます。
- **音楽の前に励ましのメッセージ.** **設定** → **音楽とメッセージ** で **毎朝ひとこと励ましてもらう** をオンにします。Pulso が励ましのメッセージを表示し、**返答を読み上げる** をオンにすると読み上げます。**音楽から始める** でも、オフラインでメッセージを表示できます。
- **好みに合った音楽.** 会話で伝えたアーティスト、ジャンル、曲や、**好き** または **好みではない** で評価した曲を Pulso が記憶します。**設定** → **記憶した好み** で確認や削除ができます。
- **好きなプレーヤーを選択.** Spotify、YouTube Music、YouTube、端末上の音声ファイルを使えます。端末上のファイルは直接再生されます。外部プレーヤーでは、プレーヤーに応じて曲や検索結果が開きます。 [Android での再生](https://developer.android.com/guide/components/intents-common#Music)

<a name="pulso-app-languages"></a>

## アプリの言語

**設定** → **言語** から13の言語を選べます。既定では Android の言語に従い、対応していないときは中立的なスペイン語を使います。選択した言語は画面表示、アラーム通知、オフラインのメッセージ、Gemini の回答に適用されます。読み上げには Android にインストールされた音声を使います。

<a name="pulso-getting-started"></a>

## 使い始める

1. APK をダウンロードし、**Android 10 以降** の端末にインストールします。 [APK をダウンロード](https://github.com/Fliparexx/Pulso-Clock/releases/download/v2.3/Pulso-Android-v2.3.apk)
2. **設定** で自分の Gemini キーを追加し、**接続をテスト** をタップします。 [Google AI Studio](https://aistudio.google.com/apikey)
3. **アラームを追加** をタップして、時刻、繰り返す曜日、スヌーズの間隔を設定します。Android が正確なアラーム、通知、全画面アラートの権限を求めることがあります。鳴る音の大きさは端末のアラーム音量で調整します。
4. **今すぐ試す** をタップすると朝の会話を体験できます。アラームが鳴ったときは **Pulsoと話す** から会話を始められます。

## プライバシー

Pulso は Android の機能を使ってキーを暗号化してから端末に保存します。会話中は、現在の最大15秒間の音声と直近のやり取りのテキストを Gemini に送ります。処理後は音声を破棄し、音楽の好みを端末に保存します。**接続をテスト** では確認用のメッセージだけを送信します。 [Gemini API](https://ai.google.dev/api/generate-content)

## ソースコードからビルド

SDK 35、JDK 17、Gradle 8.9 を使い、Android Studio でプロジェクトを開きます。**Build APK(s)** を選ぶか、`gradle :app:assembleDebug` を実行します。パッケージ名は `com.pulso.despertador` です。

## クレジット

[@Fliparexx](https://github.com/Fliparexx) がアイデアを提案し、プロジェクトを主導しました。
