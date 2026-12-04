# Randomizer 🎲

Una caja de herramientas de azar para Android con estética gatuna. Incluye números con o sin repeticiones, dados, moneda, sí/no, ruleta de listas, piedra-papel-tijera, colores, botella y reparto de equipos.

## Beta 0.3.0

- Android 7.0 o posterior (API 24); compilación y destino Android 16 (API 36).
- Kotlin, Jetpack Compose y Material 3. No requiere una cuenta ni conexión para sortear.
- Identificador estable: com.jehiguera.randomnumbergenerator. No confundir la rama de desarrollo con el número de versión del APK.

## Compilación y pruebas

Instala JDK 17 y la plataforma Android SDK 36. En Linux/macOS, o desde un entorno de shell compatible en Windows, ejecuta:

~~~sh
sh gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug bundleRelease
~~~

El script descarga y comprueba Gradle 8.11.1. En Windows también puedes importar el proyecto en Android Studio y seleccionar Gradle 8.11.1 si no usas el script. Las rutas de salida son app/build/outputs/apk/debug/app-debug.apk y app/build/outputs/bundle/release/app-release.aab (sin firma). Android CI guarda ambos y sus informes en la ejecución de GitHub Actions correspondiente. El APK de depuración no se sube a Google Play.

Consulta [preparación de Google Play](docs/GOOGLE_PLAY.md), [ficha de tienda](docs/STORE_ES.md) y [política de privacidad](docs/PRIVACIDAD.md). La beta y su ficha no se publican automáticamente.
