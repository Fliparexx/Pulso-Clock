<div align="center">
  <p><strong>阅读语言</strong><br>
  <a href="../../README.md">English</a> · <a href="es-MX.md">Español (México)</a> · <a href="es.md">Español (neutro)</a> · <a href="fr.md">Français</a> · <a href="it.md">Italiano</a> · <a href="de.md">Deutsch</a> · <a href="pt-BR.md">Português (Brasil)</a><br>
  <a href="pl.md">Polski</a> · <a href="ru.md">Русский</a> · <a href="ja.md">日本語</a> · <a href="ko.md">한국어</a> · <strong>简体中文</strong> · <a href="zh-Hant.md">繁體中文</a></p>
  <img src="../imagenes/cover.png" alt="Pulso Clock">
  <p><strong>一款 Android 闹钟，醒来时陪你聊几句，再根据你的心情推荐音乐。</strong></p>
  <a href="https://github.com/Fliparexx/Pulso-Clock/releases/download/v2.3/Pulso-Android-v2.3.apk"><img alt="下载 APK" src="https://img.shields.io/badge/v2.3-D6FA9D?style=for-the-badge&amp;label=%E4%B8%8B%E8%BD%BD%20APK"></a>
  <img alt="Android 10 或更高版本" src="https://img.shields.io/badge/Android-10%2B-3B2D54?style=for-the-badge">
  <p><a href="#pulso-screenshots">应用截图</a> · <a href="#pulso-app-languages">应用语言</a> · <a href="#pulso-getting-started">开始使用</a> · <a href="https://github.com/Fliparexx/Pulso-Clock/releases/tag/v2.3">版本 2.3</a> · <a href="../../LICENSE">MIT 许可证</a></p>
</div>

<a name="pulso-screenshots"></a>

## 应用截图

<table align="center">
  <tr>
    <th scope="col">首页</th>
    <th scope="col">晨间聊天</th>
  </tr>
  <tr>
    <td><img src="../capturas/zh-Hans/home.png" alt="首页" width="235"></td>
    <td><img src="../capturas/zh-Hans/chat.png" alt="晨间聊天" width="235"></td>
  </tr>
</table>

## 用 Pulso 开启早晨

- **离线闹钟.** 可以设置多个闹钟，分别指定名称、重复日期和稍后提醒间隔。如果多个闹钟同时响起，可以逐个处理。滑动滑块即可关闭闹钟。
- **每天不同的铃声.** Pulso 可以把昨天晨间流程中播放过的音频文件截取最多 12 秒，用作闹钟铃声。如果文件不可用，或歌曲来自 Spotify、YouTube Music 或 YouTube，Pulso 会使用 7 种内置铃声之一。
- **醒来聊几句.** 说说你在想什么。Gemini 根据你的用词和语气推测心情，Pulso 可以借助 Android 的语音合成朗读回复。你可以选择回复风格，也可以改用文字输入。
- **听歌前的一点鼓励.** 在 **设置** → **音乐与消息** 中开启 **每天早上给我鼓励**。Pulso 会显示鼓励语，开启 **朗读回复** 后还会朗读。离线时，**从音乐开始** 也会提供一条消息。
- **符合你喜好的音乐.** Pulso 会记住你提过或用 **喜欢**、**不喜欢** 标记的音乐人、风格和歌曲。你可以在 **设置** → **已了解的喜好** 中查看或清除记录。
- **选择喜欢的播放器.** 可使用 Spotify、YouTube Music、YouTube，或手机上的音频文件。本地文件可以直接播放，外部播放器会根据其支持的功能打开歌曲或搜索结果。 [在 Android 上播放](https://developer.android.com/guide/components/intents-common#Music)

<a name="pulso-app-languages"></a>

## 应用语言

在 **设置** → **语言** 中可以选择 13 种语言。Pulso 默认跟随 Android 的语言设置，必要时使用中性西班牙语。所选语言用于界面、闹钟通知、离线消息和 Gemini 回复。朗读使用 Android 上安装的语音。

<a name="pulso-getting-started"></a>

## 开始使用

1. 下载 APK 并安装到运行 **Android 10 或更高版本** 的设备。 [下载 APK](https://github.com/Fliparexx/Pulso-Clock/releases/download/v2.3/Pulso-Android-v2.3.apk)
2. 在 **设置** 中添加你自己的 Gemini 密钥，然后点按 **测试连接**。 [Google AI Studio](https://aistudio.google.com/apikey)
3. 点按 **添加闹钟**，设置时间、重复日期和稍后提醒间隔。Android 可能会请求精确闹钟、通知和全屏提醒权限。铃声大小可以用手机的闹钟音量来调节。
4. 点按 **立即试用** 体验晨间聊天。闹钟响起时，点按 **和 Pulso 聊聊** 即可开始聊天。

## 隐私

Pulso 借助 Android 加密密钥后再保存在手机上。聊天时，应用会向 Gemini 发送当前最长 15 秒的语音片段和最近几轮对话的文字。处理后，Pulso 会丢弃音频，并把音乐喜好保存在手机上。**测试连接** 只会发送一条示例消息。 [Gemini API](https://ai.google.dev/api/generate-content)

## 从源代码构建

使用 SDK 35、JDK 17 和 Gradle 8.9，在 Android Studio 中打开项目。选择 **Build APK(s)** 或运行 `gradle :app:assembleDebug`。软件包名称为 `com.pulso.despertador`。

## 致谢

[@Fliparexx](https://github.com/Fliparexx) 提出了创意并主导了项目。
