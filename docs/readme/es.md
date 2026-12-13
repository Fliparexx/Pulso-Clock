<div align="center">
  <p><strong>Leer en</strong><br>
  <a href="../../README.md">English</a> · <a href="es-MX.md">Español (México)</a> · <strong>Español (neutro)</strong> · <a href="fr.md">Français</a> · <a href="it.md">Italiano</a> · <a href="de.md">Deutsch</a> · <a href="pt-BR.md">Português (Brasil)</a><br>
  <a href="pl.md">Polski</a> · <a href="ru.md">Русский</a> · <a href="ja.md">日本語</a> · <a href="ko.md">한국어</a> · <a href="zh-Hans.md">简体中文</a> · <a href="zh-Hant.md">繁體中文</a></p>
  <img src="../imagenes/cover.png" alt="Pulso Clock">
  <p><strong>Un despertador para Android con una charla breve y música que se adapta a cómo amaneces.</strong></p>
  <a href="https://github.com/Fliparexx/Pulso-Clock/releases/download/v2.3/Pulso-Android-v2.3.apk"><img alt="Descargar APK" src="https://img.shields.io/badge/v2.3-D6FA9D?style=for-the-badge&amp;label=Descargar%20APK"></a>
  <img alt="Android 10 o posterior" src="https://img.shields.io/badge/Android-10%2B-3B2D54?style=for-the-badge">
  <p><a href="#pulso-screenshots">Capturas</a> · <a href="#pulso-app-languages">Idiomas de la app</a> · <a href="#pulso-getting-started">Primer uso</a> · <a href="https://github.com/Fliparexx/Pulso-Clock/releases/tag/v2.3">Versión 2.3</a> · <a href="../../LICENSE">Licencia MIT</a></p>
</div>

<a name="pulso-screenshots"></a>

## Capturas

<table align="center">
  <tr>
    <th scope="col">Inicio</th>
    <th scope="col">Charla al despertar</th>
  </tr>
  <tr>
    <td><img src="../capturas/es/home.png" alt="Inicio" width="235"></td>
    <td><img src="../capturas/es/chat.png" alt="Charla al despertar" width="235"></td>
  </tr>
</table>

## Tu mañana con Pulso

- **Alarmas sin conexión.** Programa varias alarmas, cada una con su nombre, días de repetición y duración de la posposición. Si coinciden, puedes atenderlas por separado. Desliza para apagar el timbre.
- **Un timbre distinto cada día.** Pulso puede usar hasta 12 segundos del archivo de audio que reprodujo en la rutina de ayer. Si el archivo no está disponible o la canción se abrió en Spotify, YouTube Music o YouTube, usa uno de los siete tonos incluidos.
- **Una charla al despertar.** Cuenta lo que tengas en mente. Gemini estima tu ánimo a partir de tus palabras y tu tono. Pulso puede leer su respuesta en voz alta mediante Android. Puedes elegir el estilo de los mensajes o escribir cuando prefieras.
- **Ánimo antes de la música.** Activa **Dar ánimo cada mañana** en **Preferencias** → **Música y mensajes**. Pulso muestra un mensaje de aliento y lo lee si activas **Responder en voz alta**. **Empezar con música** también ofrece un mensaje sin conexión.
- **Música a tu gusto.** Pulso recuerda los artistas, géneros y canciones que mencionas o marcas con **Me gusta** o **No me gusta**. Puedes consultar y borrar esa memoria en **Preferencias** → **Gustos aprendidos**.
- **Elige tu reproductor.** Usa Spotify, YouTube Music, YouTube o un archivo de audio del teléfono. Los archivos locales se reproducen directamente. Los servicios externos pueden abrir la canción o su búsqueda, según el reproductor. [Reproducción en Android](https://developer.android.com/guide/components/intents-common#Music)

<a name="pulso-app-languages"></a>

## Idiomas de la app

Abre **Preferencias** → **Idioma** para elegir uno de los 13 idiomas. Pulso sigue el idioma de Android de forma predeterminada y usa español neutro cuando hace falta. La selección se aplica a la interfaz, los avisos de alarma, los mensajes sin conexión y las respuestas de Gemini. La lectura en voz alta usa las voces instaladas en Android.

<a name="pulso-getting-started"></a>

## Primer uso

1. Descarga el APK e instálalo en **Android 10 o posterior**. [Descargar APK](https://github.com/Fliparexx/Pulso-Clock/releases/download/v2.3/Pulso-Android-v2.3.apk)
2. Agrega tu propia clave de Gemini en **Preferencias** y pulsa **Probar conexión**. [Google AI Studio](https://aistudio.google.com/apikey)
3. Toca **Añadir alarma** y elige la hora, los días de repetición y la duración de la posposición. Android puede pedir permisos de alarmas exactas, notificaciones y avisos en pantalla completa. Ajusta el timbre con el volumen de alarma del teléfono.
4. Toca **Probar ahora** para conocer la charla. Cuando suene la alarma, puedes abrirla con **Hablar con Pulso**.

## Privacidad

Pulso usa Android para cifrar la clave antes de guardarla en el teléfono. Durante la charla, envía a Gemini el fragmento de voz actual de hasta 15 segundos y el texto de los últimos intercambios. Pulso descarta el audio después de procesarlo y guarda los gustos musicales en el teléfono. **Probar conexión** solo envía un mensaje de ejemplo para verificar la conexión. [Gemini API](https://ai.google.dev/api/generate-content)

## Compilar el código

Abre el proyecto en Android Studio con el SDK 35, JDK 17 y Gradle 8.9. Selecciona **Build APK(s)** o ejecuta `gradle :app:assembleDebug`. El paquete es `com.pulso.despertador`.

## Créditos

[@Fliparexx](https://github.com/Fliparexx) aportó la idea y dirigió el proyecto.
