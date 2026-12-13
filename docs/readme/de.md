<div align="center">
  <p><strong>Lesen auf</strong><br>
  <a href="../../README.md">English</a> · <a href="es-MX.md">Español (México)</a> · <a href="es.md">Español (neutro)</a> · <a href="fr.md">Français</a> · <a href="it.md">Italiano</a> · <strong>Deutsch</strong> · <a href="pt-BR.md">Português (Brasil)</a><br>
  <a href="pl.md">Polski</a> · <a href="ru.md">Русский</a> · <a href="ja.md">日本語</a> · <a href="ko.md">한국어</a> · <a href="zh-Hans.md">简体中文</a> · <a href="zh-Hant.md">繁體中文</a></p>
  <img src="../imagenes/cover.png" alt="Pulso Clock">
  <p><strong>Ein Wecker für Android mit einem kurzen Gespräch am Morgen und Musik, die zu deiner Stimmung passt.</strong></p>
  <a href="https://github.com/Fliparexx/Pulso-Clock/releases/download/v2.3/Pulso-Android-v2.3.apk"><img alt="APK herunterladen" src="https://img.shields.io/badge/v2.3-D6FA9D?style=for-the-badge&amp;label=APK%20herunterladen"></a>
  <img alt="Android 10 oder höher" src="https://img.shields.io/badge/Android-10%2B-3B2D54?style=for-the-badge">
  <p><a href="#pulso-screenshots">Screenshots</a> · <a href="#pulso-app-languages">App-Sprachen</a> · <a href="#pulso-getting-started">Erste Schritte</a> · <a href="https://github.com/Fliparexx/Pulso-Clock/releases/tag/v2.3">Version 2.3</a> · <a href="../../LICENSE">MIT-Lizenz</a></p>
</div>

<a name="pulso-screenshots"></a>

## Screenshots

<table align="center">
  <tr>
    <th scope="col">Startseite</th>
    <th scope="col">Gespräch beim Aufwachen</th>
  </tr>
  <tr>
    <td><img src="../capturas/de/home.png" alt="Startseite" width="235"></td>
    <td><img src="../capturas/de/chat.png" alt="Gespräch beim Aufwachen" width="235"></td>
  </tr>
</table>

## Dein Morgen mit Pulso

- **Wecker ohne Internet.** Stell mehrere Wecker mit eigenen Namen, Wiederholungstagen und Schlummerzeiten. Gleichzeitig klingelnde Wecker kannst du einzeln bedienen. Zum Ausschalten wischst du den Regler.
- **Jeden Tag ein anderer Weckton.** Pulso kann bis zu zwölf Sekunden der Audiodatei nutzen, die es am Vortag in deiner Morgenroutine abgespielt hat. Stammt das Lied von Spotify, YouTube Music oder YouTube oder ist die Datei nicht verfügbar, nutzt Pulso einen von sieben integrierten Tönen.
- **Ein kurzes Gespräch zum Aufwachen.** Erzähl, was dir durch den Kopf geht. Gemini schätzt deine Stimmung anhand deiner Worte und deines Tonfalls ein. Pulso kann die Antwort mit der Sprachausgabe von Android vorlesen. Wähle den Stil der Antworten oder schreibe, wenn dir das lieber ist.
- **Aufmunterung vor der Musik.** Aktiviere **Mich jeden Morgen ermutigen** unter **Einstellungen** → **Musik und Nachrichten**. Pulso zeigt eine aufmunternde Nachricht an und liest sie vor, wenn **Antworten vorlesen** aktiviert ist. Auch **Mit Musik beginnen** liefert offline eine Nachricht.
- **Musik nach deinem Geschmack.** Pulso merkt sich Interpreten, Genres und Lieder, die du erwähnst oder mit **Gefällt mir** oder **Gefällt mir nicht** markierst. Unter **Einstellungen** → **Gemerkte Vorlieben** kannst du diese Einträge ansehen oder löschen.
- **Wähle deinen Player.** Nutze Spotify, YouTube Music, YouTube oder eine Audiodatei auf deinem Handy. Lokale Dateien werden direkt abgespielt. Externe Player können je nach App den Titel oder die Suchergebnisse öffnen. [Wiedergabe unter Android](https://developer.android.com/guide/components/intents-common#Music)

<a name="pulso-app-languages"></a>

## App-Sprachen

Unter **Einstellungen** → **Sprache** kannst du eine von 13 Sprachen wählen. Standardmäßig folgt Pulso der Android-Sprache und weicht bei Bedarf auf neutrales Spanisch aus. Die Auswahl gilt für die Oberfläche, Weckerbenachrichtigungen, Offline-Nachrichten und Gemini-Antworten. Zum Vorlesen verwendet Pulso die unter Android installierten Stimmen.

<a name="pulso-getting-started"></a>

## Erste Schritte

1. Lade die APK herunter und installiere sie auf **Android 10 oder höher**. [APK herunterladen](https://github.com/Fliparexx/Pulso-Clock/releases/download/v2.3/Pulso-Android-v2.3.apk)
2. Füge deinen eigenen Gemini-Schlüssel unter **Einstellungen** hinzu und tippe auf **Verbindung testen**. [Google AI Studio](https://aistudio.google.com/apikey)
3. Tippe auf **Wecker hinzufügen** und lege Uhrzeit, Wiederholungstage und Schlummerdauer fest. Android kann Berechtigungen für genaue Alarme, Benachrichtigungen und Vollbildmeldungen anfordern. Stelle den Weckton über die Weckerlautstärke deines Handys ein.
4. Tippe auf **Jetzt ausprobieren**, um ein Gespräch auszuprobieren. Wenn der Wecker klingelt, öffnest du es mit **Mit Pulso sprechen**.

## Datenschutz

Pulso verschlüsselt den Schlüssel mit Android, bevor es ihn auf dem Handy speichert. Während des Gesprächs sendet Pulso den aktuellen Sprachclip von bis zu 15 Sekunden und den Text der letzten Gesprächsbeiträge an Gemini. Pulso verwirft den Ton nach der Verarbeitung und speichert deinen Musikgeschmack auf dem Handy. **Verbindung testen** sendet nur eine Beispielnachricht. [Gemini API](https://ai.google.dev/api/generate-content)

## Aus dem Quellcode erstellen

Öffne das Projekt in Android Studio mit SDK 35, JDK 17 und Gradle 8.9. Wähle **Build APK(s)** oder führe `gradle :app:assembleDebug` aus. Der Paketname lautet `com.pulso.despertador`.

## Mitwirkende

[@Fliparexx](https://github.com/Fliparexx) hatte die Idee und leitete das Projekt.
