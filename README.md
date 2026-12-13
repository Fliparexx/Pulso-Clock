<div align="center">
  <img src="docs/imagenes/portada.jpg" alt="Pulso Clock · Despierta a tu ritmo. Un reloj junto a una onda verde en un amanecer violeta.">
  <p><strong>Un despertador para Android con una charla breve y música que se adapta a cómo amaneces.</strong></p>
  <a href="https://github.com/Fliparexx/Pulso-Clock/releases/download/v2.2/Pulso-Android-v2.2.apk"><img alt="Descargar el APK de Pulso Clock 2.2" src="https://img.shields.io/badge/Descargar_APK-v2.2-D6FA9D?style=for-the-badge"></a>
  <img alt="Android 10 o posterior" src="https://img.shields.io/badge/Android-10%2B-3B2D54?style=for-the-badge">
  <p><a href="#un-vistazo">Capturas</a> · <a href="#primer-uso">Primer uso</a> · <a href="https://github.com/Fliparexx/Pulso-Clock/releases/tag/v2.2">Versión 2.2</a> · <a href="LICENSE">Licencia MIT</a></p>
</div>

## Un vistazo

<table align="center">
  <tr>
    <th scope="col">Inicio</th>
    <th scope="col">Charla al despertar</th>
  </tr>
  <tr>
    <td><img src="docs/capturas/inicio.png" alt="Inicio de Pulso con la próxima alarma y el botón Probar ahora" width="235"></td>
    <td><img src="docs/capturas/charla.png" alt="Pantalla de charla de Pulso con opciones para hablar, escribir o empezar con música" width="235"></td>
  </tr>
</table>

## Tu mañana con Pulso

- **Alarmas sin conexión.** Programa varias alarmas con nombre, días de repetición y posposición propios. Si coinciden, puedes atenderlas por separado. Desliza para apagar el timbre.
- **Un timbre distinto cada día.** La alarma puede usar un fragmento de hasta 12 segundos del archivo de audio que Pulso reprodujo en la rutina de ayer. Para Spotify, YouTube Music, YouTube o cuando el archivo local no está disponible, usa uno de los siete tonos incluidos.
- **Una charla al despertar.** Cuenta lo que tengas en mente. Gemini estima tu ánimo a partir de tus palabras y tu tono. Pulso te responde en voz alta con la voz en español de Android. Puedes ajustar el estilo de los mensajes o escribir cuando prefieras.
- **Ánimo antes de la música.** Activa **Dar ánimo cada mañana** en **Preferencias → Música y mensajes**. Pulso muestra un mensaje de aliento y lo lee si tienes activado **Responder en voz alta**. **Empezar con música** también ofrece un mensaje sin necesidad de conectarse a Gemini.
- **Música a tu gusto.** Pulso recuerda los artistas, géneros y canciones que mencionas o marcas con **Me gusta** o **No me gusta**. Puedes ver y borrar esa memoria en **Preferencias → Gustos aprendidos**.
- **Tu reproductor favorito.** Elige Spotify, YouTube Music, YouTube o un archivo del teléfono. Los archivos locales admiten reproducción directa. Los servicios externos pueden abrir la canción o su búsqueda, según el reproductor. [Reproducción en Android](https://developer.android.com/guide/components/intents-common#Music)

## Primer uso

1. Descarga el APK e instálalo en **Android 10 o posterior**. [Descargar Pulso Clock 2.2](https://github.com/Fliparexx/Pulso-Clock/releases/download/v2.2/Pulso-Android-v2.2.apk)
2. Agrega tu propia clave de Gemini en **Preferencias** y pulsa **Probar conexión**. [Google AI Studio](https://aistudio.google.com/apikey)
3. Toca **Añadir alarma** y elige la hora, los días y la duración de la posposición. Android puede pedir permisos de alarmas exactas, avisos y pantalla completa. Ajusta el timbre con el volumen de alarma del teléfono.
4. Abre **Probar ahora** para conocer la charla. Cuando suene la alarma, puedes abrirla con **Hablar con Pulso**.

## Privacidad

Android cifra la clave antes de guardarla en el teléfono. Durante la charla, Pulso envía a Gemini el fragmento de voz actual de hasta 15 segundos y el texto de los últimos intercambios. La app descarta el audio después de procesarlo y guarda los gustos en el teléfono. **Probar conexión** usa un mensaje de ejemplo, sin usar tu voz ni tus gustos. [Gemini API](https://ai.google.dev/api/generate-content)

## Compilar

Abre el proyecto en Android Studio con el SDK 35, JDK 17 y Gradle 8.9. Selecciona **Build APK(s)** o ejecuta `gradle :app:assembleDebug`. El paquete es `com.pulso.despertador`.

## Créditos

[@Fliparexx](https://github.com/Fliparexx) aportó la idea y dirigió el proyecto.
