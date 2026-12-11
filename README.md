# Pulso para Android

Pulso es un despertador para Android 10 o posterior. Puedes programar varias alarmas y mantener una charla breve con Gemini después de despertar.

## Primer uso

1. En **Preferencias**, agrega tu propia clave de Google AI Studio. Android cifra la clave antes de guardarla. **Probar conexión** envía un mensaje de prueba sin usar tu voz ni tus gustos.
2. En **Alarmas**, toca **Añadir alarma** para elegir nombre, hora, días y posposición. Puedes activar varias y atenderlas por separado aunque coincidan. Android puede pedir permiso para alarmas exactas, avisos y pantalla completa. El deslizador de volumen usa el canal de alarma del teléfono.
3. Cuando suene, toca **Hablar con Pulso**. Habla de lo que tengas en mente. Gemini deduce tu ánimo por tus palabras y el tono, y Pulso te responde con la voz en español de Android. Puedes seguir hablando, escribir o pedir que ponga música. **Probar ahora** abre la misma charla sin esperar a la alarma.
4. Los gustos musicales claros que menciones y las canciones que marques con **Me gusta** o **No me gusta** se guardan en **Preferencias → Gustos aprendidos**. Puedes quitar una preferencia o borrar la memoria musical. El estilo de la charla se puede ajustar para cada ánimo.

El timbre funciona sin conexión. Durante la charla, Pulso usa la API de generación de contenido de Gemini. Cada solicitud incluye el fragmento actual de voz, de hasta 15 segundos, y el texto de los últimos intercambios. Pulso descarta los fragmentos de audio y conserva los gustos aprendidos en el teléfono. [Gemini API](https://ai.google.dev/api/generate-content)

Después de responder, Pulso da tiempo para que sigas hablando antes de intentar reproducir música. Si el servicio acepta la orden de reproducción de Android, empieza a sonar. Cuando hace falta abre el enlace guardado o una búsqueda. Para iniciar directamente desde el teléfono, elige **Archivos del teléfono** y agrega un archivo como favorito. [Órdenes de reproducción de Android](https://developer.android.com/guide/components/intents-common#Music)

## Compilar

Abre esta carpeta en Android Studio con el SDK 35, JDK 17 y Gradle 8.9. Selecciona **Build APK(s)** o ejecuta `gradle :app:assembleDebug`. El paquete es `com.pulso.despertador` y no requiere bibliotecas de terceros.
