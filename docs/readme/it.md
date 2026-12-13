<div align="center">
  <p><strong>Leggi in</strong><br>
  <a href="../../README.md">English</a> · <a href="es-MX.md">Español (México)</a> · <a href="es.md">Español (neutro)</a> · <a href="fr.md">Français</a> · <strong>Italiano</strong> · <a href="de.md">Deutsch</a> · <a href="pt-BR.md">Português (Brasil)</a><br>
  <a href="pl.md">Polski</a> · <a href="ru.md">Русский</a> · <a href="ja.md">日本語</a> · <a href="ko.md">한국어</a> · <a href="zh-Hans.md">简体中文</a> · <a href="zh-Hant.md">繁體中文</a></p>
  <img src="../imagenes/cover.png" alt="Pulso Clock">
  <p><strong>Una sveglia per Android con una breve conversazione e musica adatta a come ti senti al risveglio.</strong></p>
  <a href="https://github.com/Fliparexx/Pulso-Clock/releases/download/v2.3/Pulso-Android-v2.3.apk"><img alt="Scarica l’APK" src="https://img.shields.io/badge/v2.3-D6FA9D?style=for-the-badge&amp;label=Scarica%20l%E2%80%99APK"></a>
  <img alt="Android 10 o versioni successive" src="https://img.shields.io/badge/Android-10%2B-3B2D54?style=for-the-badge">
  <p><a href="#pulso-screenshots">Schermate</a> · <a href="#pulso-app-languages">Lingue dell’app</a> · <a href="#pulso-getting-started">Come iniziare</a> · <a href="https://github.com/Fliparexx/Pulso-Clock/releases/tag/v2.3">Versione 2.3</a> · <a href="../../LICENSE">Licenza MIT</a></p>
</div>

<a name="pulso-screenshots"></a>

## Schermate

<table align="center">
  <tr>
    <th scope="col">Home</th>
    <th scope="col">Conversazione al risveglio</th>
  </tr>
  <tr>
    <td><img src="../capturas/it/home.png" alt="Home" width="235"></td>
    <td><img src="../capturas/it/chat.png" alt="Conversazione al risveglio" width="235"></td>
  </tr>
</table>

## Le tue mattine con Pulso

- **Sveglie offline.** Programma più sveglie, ognuna con il suo nome, i giorni di ripetizione e la durata del rinvio. Se suonano insieme, puoi gestirle una alla volta. Scorri per spegnere la suoneria.
- **Una suoneria diversa ogni giorno.** Pulso può usare fino a 12 secondi del file audio riprodotto nella routine del giorno prima. Se il file non è disponibile o il brano proveniva da Spotify, YouTube Music o YouTube, usa uno dei sette toni integrati.
- **Una breve conversazione al risveglio.** Racconta cosa hai in mente. Gemini stima il tuo umore dalle parole e dal tono di voce. Pulso può leggere la risposta usando la sintesi vocale di Android. Scegli lo stile dei messaggi o scrivi quando preferisci.
- **Un incoraggiamento prima della musica.** Attiva **Incoraggiami ogni mattina** in **Preferenze** → **Musica e messaggi**. Pulso mostra un messaggio di incoraggiamento e lo legge se **Leggi le risposte ad alta voce** è attivo. **Inizia con la musica** offre un messaggio anche offline.
- **Musica secondo i tuoi gusti.** Pulso ricorda gli artisti, i generi e i brani che menzioni o contrassegni con **Mi piace** o **Non mi piace**. Per vedere o cancellare queste informazioni, vai in **Preferenze** → **Gusti appresi**.
- **Scegli il tuo lettore.** Usa Spotify, YouTube Music, YouTube o un file audio sul telefono. I file locali vengono riprodotti direttamente. A seconda del lettore esterno, Pulso può aprire il brano o i risultati della ricerca. [Riproduzione su Android](https://developer.android.com/guide/components/intents-common#Music)

<a name="pulso-app-languages"></a>

## Lingue dell’app

Apri **Preferenze** → **Lingua** per scegliere fra 13 lingue. Pulso segue la lingua di Android e usa lo spagnolo neutro quando necessario. La scelta vale per l’interfaccia, le notifiche delle sveglie, i messaggi offline e le risposte di Gemini. La lettura ad alta voce usa le voci installate su Android.

<a name="pulso-getting-started"></a>

## Come iniziare

1. Scarica l’APK e installalo su **Android 10 o versioni successive**. [Scarica l’APK](https://github.com/Fliparexx/Pulso-Clock/releases/download/v2.3/Pulso-Android-v2.3.apk)
2. Aggiungi la tua chiave Gemini in **Preferenze**, poi tocca **Prova la connessione**. [Google AI Studio](https://aistudio.google.com/apikey)
3. Tocca **Aggiungi sveglia** e imposta l’ora, i giorni di ripetizione e la durata del rinvio. Android può chiederti i permessi per sveglie esatte, notifiche e avvisi a schermo intero. Regola la suoneria con il volume della sveglia del telefono.
4. Tocca **Prova ora** per provare una conversazione. Quando suona la sveglia, aprila con **Parla con Pulso**.

## Privacy

Pulso usa Android per cifrare la chiave prima di salvarla sul telefono. Durante la conversazione invia a Gemini il frammento vocale corrente, di massimo 15 secondi, e il testo degli ultimi scambi. Pulso elimina l’audio dopo averlo elaborato e conserva i tuoi gusti musicali sul telefono. **Prova la connessione** invia solo un messaggio di esempio. [Gemini API](https://ai.google.dev/api/generate-content)

## Compilare dai sorgenti

Apri il progetto in Android Studio con SDK 35, JDK 17 e Gradle 8.9. Seleziona **Build APK(s)** o esegui `gradle :app:assembleDebug`. Il nome del pacchetto è `com.pulso.despertador`.

## Crediti

[@Fliparexx](https://github.com/Fliparexx) ha proposto l’idea e guidato il progetto.
