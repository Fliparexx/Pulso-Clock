<div align="center">
  <p><strong>Leer en</strong><br>
  <a href="../../README.md">English</a> · <strong>Español (México)</strong> · <a href="es.md">Español (neutro)</a> · <a href="fr.md">Français</a> · <a href="it.md">Italiano</a> · <a href="de.md">Deutsch</a> · <a href="pt-BR.md">Português (Brasil)</a><br>
  <a href="pl.md">Polski</a> · <a href="ru.md">Русский</a> · <a href="ja.md">日本語</a> · <a href="ko.md">한국어</a> · <a href="zh-Hans.md">简体中文</a> · <a href="zh-Hant.md">繁體中文</a></p>
  <img src="../imagenes/cover.png" alt="Pulso Clock">
  <p><strong>Una alarma para Android con una plática breve y música que acompaña cómo amaneces.</strong></p>
  <a href="https://github.com/Fliparexx/Pulso-Clock/releases/download/v2.3/Pulso-Android-v2.3.apk"><img alt="Descargar APK" src="https://img.shields.io/badge/v2.3-D6FA9D?style=for-the-badge&amp;label=Descargar%20APK"></a>
  <img alt="Android 10 o posterior" src="https://img.shields.io/badge/Android-10%2B-3B2D54?style=for-the-badge">
  <p><a href="#pulso-screenshots">Capturas</a> · <a href="#pulso-app-languages">Idiomas de la app</a> · <a href="#pulso-getting-started">Cómo empezar</a> · <a href="https://github.com/Fliparexx/Pulso-Clock/releases/tag/v2.3">Versión 2.3</a> · <a href="../../LICENSE">Licencia MIT</a></p>
</div>

<a name="pulso-screenshots"></a>

## Capturas

<table align="center">
  <tr>
    <th scope="col">Inicio</th>
    <th scope="col">Plática al despertar</th>
  </tr>
  <tr>
    <td><img src="../capturas/es-MX/home.png" alt="Inicio" width="235"></td>
    <td><img src="../capturas/es-MX/chat.png" alt="Plática al despertar" width="235"></td>
  </tr>
</table>

## Tu mañana con Pulso

- **Alarmas sin internet.** Programa varias alarmas con su propio nombre, días de repetición y tiempo para volver a sonar. Si suenan a la vez, puedes atenderlas una por una. Desliza para apagar el timbre.
- **Un tono diferente cada día.** Pulso puede usar hasta 12 segundos del archivo de audio que reprodujo en tu rutina de ayer. Si falta el archivo o la canción se abrió en Spotify, YouTube Music o YouTube, usa uno de los siete tonos incluidos.
- **Una plática al despertar.** Cuéntale a Pulso qué tienes en mente. Gemini estima tu estado de ánimo con base en tus palabras y tu tono. Pulso puede leer la respuesta en voz alta con Android. Tú eliges el estilo del mensaje y puedes escribir si lo prefieres.
- **Un poco de ánimo antes de la música.** Activa **Dar ánimo cada mañana** en **Configuración** → **Música y mensajes**. Pulso muestra un mensaje de ánimo y lo lee si activas **Responder en voz alta**. **Empezar con música** también te ofrece un mensaje aunque no tengas internet.
- **Música según tus gustos.** Pulso recuerda los artistas, géneros y canciones que mencionas o marcas con **Me gusta** o **No me gusta**. Puedes ver o borrar esos gustos en **Configuración** → **Gustos aprendidos**.
- **Elige dónde escuchar.** Usa Spotify, YouTube Music, YouTube o un archivo de audio de tu celular. Los archivos locales se reproducen directo. Según el reproductor externo, puede abrirse la canción o su búsqueda. [Reproducción en Android](https://developer.android.com/guide/components/intents-common#Music)

<a name="pulso-app-languages"></a>

## Idiomas de la app

Entra a **Configuración** → **Idioma** para elegir cualquiera de los 13 idiomas. Pulso sigue el idioma de Android y usa español neutro si hace falta. Tu elección se aplica a la interfaz, los avisos de alarma, los mensajes sin internet y las respuestas de Gemini. La lectura en voz alta usa las voces instaladas en Android.

<a name="pulso-getting-started"></a>

## Cómo empezar

1. Descarga el APK e instálalo en **Android 10 o posterior**. [Descargar APK](https://github.com/Fliparexx/Pulso-Clock/releases/download/v2.3/Pulso-Android-v2.3.apk)
2. Agrega tu propia clave de Gemini en **Configuración** y toca **Verificar conexión**. [Google AI Studio](https://aistudio.google.com/apikey)
3. Toca **Agregar alarma** y ajusta la hora, los días y el tiempo para que vuelva a sonar. Android puede pedirte permisos para alarmas exactas, notificaciones y avisos en pantalla completa. Ajusta el timbre con el volumen de alarma de tu celular.
4. Toca **Probar ahora** para iniciar una plática. Cuando suene tu alarma, puedes abrirla con **Platicar con Pulso**.

## Privacidad

Pulso cifra la clave con Android antes de guardarla en tu celular. En cada turno de la plática, envía a Gemini un fragmento de voz de hasta 15 segundos y el texto de los últimos intercambios. Pulso descarta el audio después de procesarlo y guarda tus gustos musicales en el celular. **Verificar conexión** solo usa un mensaje de ejemplo. [Gemini API](https://ai.google.dev/api/generate-content)

## Compilar el código

Abre el proyecto en Android Studio con el SDK 35, JDK 17 y Gradle 8.9. Selecciona **Build APK(s)** o ejecuta `gradle :app:assembleDebug`. El paquete es `com.pulso.despertador`.

## Créditos

[@Fliparexx](https://github.com/Fliparexx) propuso la idea y dirigió el proyecto.
