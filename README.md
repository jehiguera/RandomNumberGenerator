# Randomizer 🎲

Randomizer reúne nueve herramientas de azar para Android con una estética gatuna. Los sorteos se calculan en el dispositivo y funcionan sin conexión, sin cuenta, sin anuncios y sin analítica de la app.

**Versión: 0.3.2-beta.1** · Android 7.0 o posterior (API 24) · Compila y apunta a Android 16 (API 36).

## Qué puedes hacer

- **Números:** elige mínimo, máximo y cantidad. Puedes excluir repeticiones y copiar la lista completa.
- **Ruleta:** escribe o guarda listas locales y gira una rueda que se detiene en la opción sorteada.
- **Dados:** lanza hasta 20 dados animados y consulta el total.
- **Equipos:** reparte participantes en grupos de tamaño equilibrado y comparte el resultado.
- **Decisiones rápidas:** moneda, sí o no, piedra-papel-tijera, color al azar y girar la botella.

### Ambiente CESA

Entra en **Números** y activa **Ambiente CESA**. Cada sorteo válido cambia la escena de electrónica: amplificadores MOSFET y BJT, LM317, TL431, convertidor DC/DC buck, fotovoltaica, baterías y amplificadores operacionales. Los ocho temas aparecen en orden aleatorio antes de repetir. La ambientación no cambia los números sorteados y se puede desactivar.

### Acerca de y privacidad

Desde la pantalla principal, abre **Acerca de y privacidad** para ver la versión instalada, las funciones y el contacto del desarrollador, **Jorge Higuera Portilla**. Puedes copiar el correo o abrir un borrador en tu app de correo. Las listas guardadas permanecen en el dispositivo y se pueden borrar desde la ruleta.

## Compilación y pruebas

El proyecto usa Kotlin, Jetpack Compose y Material 3. Instala **JDK 17** y **Android SDK 36**. En Linux/macOS, o desde un entorno de shell compatible en Windows, ejecuta:

~~~sh
sh gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug bundleRelease
~~~

El script descarga y comprueba Gradle 8.11.1. También puedes abrir el proyecto en Android Studio.

- **APK de prueba:** `app/build/outputs/apk/debug/app-debug.apk`. Se instala como **Randomizer CESA** (`com.jehiguera.randomnumbergenerator.cesatest`), en paralelo a una instalación con el identificador de producción. Dos APK de prueba con firmas distintas no se pueden actualizar entre sí.
- **AAB de distribución sin firmar:** `app/build/outputs/bundle/release/app-release.aab`. El identificador de producción es `com.jehiguera.randomnumbergenerator`.

Consulta [GitHub Actions](https://github.com/jehiguera/RandomNumberGenerator/actions) para encontrar los APK, AAB e informes de la ejecución correspondiente. El APK de depuración no se sube a Google Play.

## Google Play

La compilación no publica automáticamente. Consulta la [guía de preparación](docs/GOOGLE_PLAY.md), el [borrador de ficha](docs/STORE_ES.md) y el [borrador de privacidad](docs/PRIVACIDAD.md). Usa el código de versión actual de [Gradle](app/build.gradle.kts) como referencia antes de subir un paquete.
