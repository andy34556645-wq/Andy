# Tomate Agente

Aplicación Android nativa (Java + C++/JNI), sin WebView. El reconocimiento se inicia solo al tocar la mascota; los comandos `salta` y `juega` ejecutan un único toque en el centro de la zona de juego. No hay escucha permanente ni repetición automática de gestos.

## Compilar sin PC con GitHub Actions

1. Crea un repositorio en GitHub y sube esta carpeta conservando la estructura. El repositorio debe incluir `.github/workflows/android.yml`.
2. En la pestaña **Actions**, habilita los workflows si GitHub lo solicita.
3. Abre **Android APK**, pulsa **Run workflow** y espera a que el job termine.
4. En la ejecución, descarga el artefacto **tomate-agente-debug-apk**. Dentro está `app-debug.apk`.
5. Descarga el APK al teléfono, permite instalar desde esa fuente cuando Android lo solicite e instálalo.

El workflow instala JDK, Gradle, SDK Android y NDK en GitHub Actions; no hay que guardar secretos. El APK `debug` es para pruebas, no una publicación firmada.

## Compilar con AIDE

AIDE no ofrece soporte consistente para CMake/NDK en todas sus versiones. Para esta estructura se recomienda GitHub Actions. Si tu versión de AIDE permite proyectos Android con CMake, abre la carpeta como proyecto Gradle, instala SDK 35, NDK y CMake 3.22.1 desde su gestor y ejecuta la tarea `assembleDebug`.

## Primer inicio y uso

1. Pulsa **Permiso de ventana flotante** y habilita «Permitir mostrar sobre otras apps».
2. Pulsa **Configurar accesibilidad** y activa «Tomate Agente: toques por orden». Android muestra una advertencia estándar porque el servicio puede despachar gestos; el código solo envía un toque puntual tras reconocer `salta` o `juega`.
3. Pulsa **Activar tomate** y concede el permiso de micrófono.
4. Toca la mascota, espera el pitido/escucha y di `salta`, `juega`, `hola` o `para`.

El toque usa el punto central horizontal y al 62% de la altura de pantalla, que puede no ser adecuado para todos los juegos o dispositivos. Prueba en un entorno seguro. La disponibilidad del reconocimiento depende del servicio de voz instalado y puede requerir conexión a Internet.
