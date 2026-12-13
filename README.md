<div align="center">
  <p><strong>Read in</strong><br>
  <strong>English</strong> · <a href="docs/readme/es-MX.md">Español (México)</a> · <a href="docs/readme/es.md">Español (neutro)</a> · <a href="docs/readme/fr.md">Français</a> · <a href="docs/readme/it.md">Italiano</a> · <a href="docs/readme/de.md">Deutsch</a> · <a href="docs/readme/pt-BR.md">Português (Brasil)</a><br>
  <a href="docs/readme/pl.md">Polski</a> · <a href="docs/readme/ru.md">Русский</a> · <a href="docs/readme/ja.md">日本語</a> · <a href="docs/readme/ko.md">한국어</a> · <a href="docs/readme/zh-Hans.md">简体中文</a> · <a href="docs/readme/zh-Hant.md">繁體中文</a></p>
  <img src="docs/imagenes/cover.png" alt="Pulso Clock">
  <p><strong>An Android alarm clock that pairs a short morning chat with music for your mood.</strong></p>
  <a href="https://github.com/Fliparexx/Pulso-Clock/releases/download/v2.3/Pulso-Android-v2.3.apk"><img alt="Download APK" src="https://img.shields.io/badge/v2.3-D6FA9D?style=for-the-badge&amp;label=Download%20APK"></a>
  <img alt="Android 10 or later" src="https://img.shields.io/badge/Android-10%2B-3B2D54?style=for-the-badge">
  <p><a href="#pulso-screenshots">Screenshots</a> · <a href="#pulso-app-languages">App languages</a> · <a href="#pulso-getting-started">Getting started</a> · <a href="https://github.com/Fliparexx/Pulso-Clock/releases/tag/v2.3">Release 2.3</a> · <a href="LICENSE">MIT License</a></p>
</div>

<a name="pulso-screenshots"></a>

## Screenshots

<table align="center">
  <tr>
    <th scope="col">Home</th>
    <th scope="col">Wake-up chat</th>
  </tr>
  <tr>
    <td><img src="docs/capturas/en/home.png" alt="Home" width="235"></td>
    <td><img src="docs/capturas/en/chat.png" alt="Wake-up chat" width="235"></td>
  </tr>
</table>

## Your morning with Pulso

- **Offline alarms.** Set multiple alarms, each with its own name, repeat days, and snooze duration. Handle overlapping alarms one at a time. Slide to stop the alarm.
- **A different sound every day.** Pulso can use up to 12 seconds of the local audio file it played during yesterday’s morning routine. It uses one of seven built-in sounds when the file is unavailable or the song came from Spotify, YouTube Music, or YouTube.
- **A short morning chat.** Share what’s on your mind. Gemini estimates your mood from your words and tone. Pulso can read its response aloud with Android’s text-to-speech. Choose a message style or type when you prefer.
- **Encouragement before music.** Turn on **Give me daily encouragement** under **Preferences** → **Music and messages**. Pulso shows an encouraging message and reads it aloud when **Read responses aloud** is on. **Start with music** also offers a message offline.
- **Music that fits your taste.** Pulso remembers the artists, genres, and songs you talk about or mark with **Like** or **Dislike**. Review or clear what it learned under **Preferences** → **Learned preferences**.
- **Choose your player.** Use Spotify, YouTube Music, YouTube, or an audio file on your phone. Local files play directly. External services can open the track or its search results, depending on the player. [Android playback](https://developer.android.com/guide/components/intents-common#Music)

<a name="pulso-app-languages"></a>

## App languages

Open **Preferences** → **Language** to choose any of the 13 supported languages. Pulso follows Android’s language by default and falls back to neutral Spanish when needed. The choice applies to the interface, alarm notifications, offline messages, and Gemini replies. Read-aloud uses the voices installed on Android.

<a name="pulso-getting-started"></a>

## Getting started

1. Download and install the APK on **Android 10 or later**. [Download APK](https://github.com/Fliparexx/Pulso-Clock/releases/download/v2.3/Pulso-Android-v2.3.apk)
2. Add your own Gemini API key in **Preferences**, then tap **Test connection**. [Google AI Studio](https://aistudio.google.com/apikey)
3. Tap **Add alarm** and set the time, repeat days, and snooze duration. Android may request permission for exact alarms, notifications, and full-screen alerts. Set the ringtone level with the phone’s alarm volume.
4. Tap **Try now** to try a morning chat. When the alarm rings, tap **Talk to Pulso** to start the chat.

## Privacy

Pulso uses Android to encrypt the key before saving it on the phone. During a chat, it sends the current voice clip of up to 15 seconds and the text of recent turns to Gemini. Pulso discards the audio after processing and saves your music preferences on the phone. **Test connection** sends only a sample message to check the connection. [Gemini API](https://ai.google.dev/api/generate-content)

## Building from source

Open the project in Android Studio with SDK 35, JDK 17, and Gradle 8.9. Choose **Build APK(s)** or run `gradle :app:assembleDebug`. The package name is `com.pulso.despertador`.

## Credits

[@Fliparexx](https://github.com/Fliparexx) proposed the idea and led the project.
