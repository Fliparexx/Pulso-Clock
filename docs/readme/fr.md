<div align="center">
  <p><strong>Lire en</strong><br>
  <a href="../../README.md">English</a> · <a href="es-MX.md">Español (México)</a> · <a href="es.md">Español (neutro)</a> · <strong>Français</strong> · <a href="it.md">Italiano</a> · <a href="de.md">Deutsch</a> · <a href="pt-BR.md">Português (Brasil)</a><br>
  <a href="pl.md">Polski</a> · <a href="ru.md">Русский</a> · <a href="ja.md">日本語</a> · <a href="ko.md">한국어</a> · <a href="zh-Hans.md">简体中文</a> · <a href="zh-Hant.md">繁體中文</a></p>
  <img src="../imagenes/cover.png" alt="Pulso Clock">
  <p><strong>Un réveil pour Android avec une courte conversation et de la musique adaptée à ton humeur au réveil.</strong></p>
  <a href="https://github.com/Fliparexx/Pulso-Clock/releases/download/v2.3/Pulso-Android-v2.3.apk"><img alt="Télécharger l’APK" src="https://img.shields.io/badge/v2.3-D6FA9D?style=for-the-badge&amp;label=T%C3%A9l%C3%A9charger%20l%E2%80%99APK"></a>
  <img alt="Android 10 ou version ultérieure" src="https://img.shields.io/badge/Android-10%2B-3B2D54?style=for-the-badge">
  <p><a href="#pulso-screenshots">Captures d’écran</a> · <a href="#pulso-app-languages">Langues de l’application</a> · <a href="#pulso-getting-started">Premiers pas</a> · <a href="https://github.com/Fliparexx/Pulso-Clock/releases/tag/v2.3">Version 2.3</a> · <a href="../../LICENSE">Licence MIT</a></p>
</div>

<a name="pulso-screenshots"></a>

## Captures d’écran

<table align="center">
  <tr>
    <th scope="col">Accueil</th>
    <th scope="col">Conversation au réveil</th>
  </tr>
  <tr>
    <td><img src="../capturas/fr/home.png" alt="Accueil" width="235"></td>
    <td><img src="../capturas/fr/chat.png" alt="Conversation au réveil" width="235"></td>
  </tr>
</table>

## Tes matins avec Pulso

- **Alarmes hors connexion.** Programme plusieurs alarmes avec leur propre nom, leurs jours de répétition et leur délai de rappel. Si elles sonnent ensemble, tu peux les traiter une par une. Fais glisser le curseur pour arrêter la sonnerie.
- **Une sonnerie différente chaque jour.** Pulso peut utiliser jusqu’à 12 secondes du fichier audio lu pendant la routine de la veille. Si le fichier est indisponible ou si le morceau venait de Spotify, YouTube Music ou YouTube, Pulso utilise l’une des sept sonneries intégrées.
- **Une courte conversation au réveil.** Parle de ce qui te passe par la tête. Gemini estime ton humeur d’après tes mots et ton ton. Pulso peut lire la réponse à voix haute avec la synthèse vocale d’Android. Choisis le ton des messages ou écris si tu préfères.
- **Un encouragement avant la musique.** Active **M’encourager chaque matin** dans **Préférences** → **Musique et messages**. Pulso affiche un message d’encouragement et le lit si **Lire les réponses à voix haute** est activé. **Commencer en musique** propose aussi un message hors connexion.
- **De la musique à ton goût.** Pulso retient les artistes, genres et titres que tu mentionnes ou que tu marques avec **J’aime** ou **Je n’aime pas**. Consulte ou efface ces préférences dans **Préférences** → **Goûts mémorisés**.
- **Le lecteur de ton choix.** Utilise Spotify, YouTube Music, YouTube ou un fichier audio de ton téléphone. Les fichiers locaux sont lus directement. Selon le lecteur externe, Pulso peut ouvrir le titre ou les résultats de recherche. [Lecture sur Android](https://developer.android.com/guide/components/intents-common#Music)

<a name="pulso-app-languages"></a>

## Langues de l’application

Ouvre **Préférences** → **Langue** pour choisir l’une des 13 langues. Pulso utilise par défaut la langue d’Android et se replie sur l’espagnol neutre si nécessaire. Le choix s’applique à l’interface, aux notifications d’alarme, aux messages hors connexion et aux réponses de Gemini. La lecture à voix haute utilise les voix installées sur Android.

<a name="pulso-getting-started"></a>

## Premiers pas

1. Télécharge l’APK et installe-le sur **Android 10 ou version ultérieure**. [Télécharger l’APK](https://github.com/Fliparexx/Pulso-Clock/releases/download/v2.3/Pulso-Android-v2.3.apk)
2. Ajoute ta propre clé Gemini dans **Préférences**, puis appuie sur **Tester la connexion**. [Google AI Studio](https://aistudio.google.com/apikey)
3. Appuie sur **Ajouter une alarme** et règle l’heure, les jours de répétition et le délai de rappel. Android peut demander l’autorisation de programmer des alarmes exactes, d’envoyer des notifications et d’afficher des alertes en plein écran. Règle la sonnerie avec le volume d’alarme du téléphone.
4. Appuie sur **Essayer maintenant** pour lancer une conversation. Quand l’alarme sonne, ouvre-la avec **Parler à Pulso**.

## Confidentialité

Pulso chiffre la clé avec Android avant de la stocker sur le téléphone. Pendant la conversation, Pulso envoie à Gemini l’extrait vocal en cours, d’une durée maximale de 15 secondes, ainsi que le texte des derniers échanges. Pulso supprime l’audio après traitement et conserve tes goûts musicaux sur le téléphone. **Tester la connexion** envoie uniquement un message d’exemple. [Gemini API](https://ai.google.dev/api/generate-content)

## Compiler le code

Ouvre le projet dans Android Studio avec le SDK 35, le JDK 17 et Gradle 8.9. Sélectionne **Build APK(s)** ou exécute `gradle :app:assembleDebug`. Le nom du paquet est `com.pulso.despertador`.

## Crédits

[@Fliparexx](https://github.com/Fliparexx) a proposé l’idée et dirigé le projet.
