# Randomizer: preparación para Google Play

La rama de beta no publica nada automáticamente. El primer envío debería ser a **pruebas internas** de Play Console. Usa el identificador com.jehiguera.randomnumbergenerator. El versionCode inicial de esta beta es 4; si ya se usó ese código en Play Console, auméntalo antes de cualquier nuevo envío.

## 1. Validación técnica

- [ ] CI verde en el commit candidato: tests unitarios, lint, APK debug y AAB.
- [ ] Probar la versión candidata en móvil pequeño y Android 16, con letra grande y TalkBack. Verificar Atrás, rotación, teclado y legibilidad.
- [ ] Ruleta: sector y ganador coinciden; no aceptar un segundo giro mientras el primero está en curso. Comprobar cierre y reapertura de listas guardadas.
- [ ] Dados: de 1 a 20 y suma correcta. Equipos: reparto equilibrado, ninguna duplicación accidental, mensaje si hay más equipos que participantes y envío mediante la hoja de compartir.
- [ ] Números: casos de un valor, orden mínimo/máximo incorrecto, sin repetición, rango máximo y copia. Probar sin conexión.
- [ ] Auditar dependencias y permisos del AAB final; contrastar comportamiento, tratamiento de datos locales y declaraciones.
- [ ] Si había un APK de depuración instalado, puede tener la misma ID con distinta firma. Guarda cualquier lista que quieras conservar antes de desinstalarlo para probar el paquete de Play.

## 2. Firmar el AAB (solo clave de subida)

**Opción preferente si no hay un entorno protegido:** en Android Studio, Build → Generate Signed Bundle / APK → Android App Bundle → release. Crea una clave de subida si aún no existe, guárdala fuera del repositorio con copia segura y usa la ya registrada si Play Console indica que existe. No compartas la clave ni su contraseña en chat. Verifica el resultado con `jarsigner -verify archivo.aab`. La firma de distribución queda gestionada por Play App Signing; no uses la clave de firma de distribución para CI.

**Opción automatizada:** en Settings → Environments de GitHub, crear play-signing, permitir únicamente la rama revisada y, si el plan lo admite, exigir aprobación de un revisor antes de liberar secretos. Si no puedes restringir ramas y acceso, usa la opción local. Guarda como secretos **del entorno** PLAY_KEYSTORE_BASE64 (archivo de subida codificado en Base64 sin saltos), PLAY_KEYSTORE_PASSWORD, PLAY_KEY_ALIAS y PLAY_KEY_PASSWORD. Nunca guardarlos como archivos del repo ni en mensajes. En Actions → Android CI (puede aparecer todavía como Android APK en la rama predeterminada) → Run workflow, selecciona feat/randomizer-0.3.0-beta y activa sign_release. La tarea firma exactamente el bundle de la ejecución que pasó las verificaciones y entrega Randomizer-SIGNED-AAB y su checksum, no lo sube a Google. Si GitHub no ofrece el lanzamiento manual para esta rama, usa la firma local; no fusiones a main solo para habilitarlo.

## 3. Ficha, pruebas y producción

- [ ] Cuenta de Play Console verificada. Crear ficha con la misma identidad indicada en la política.
- [ ] Preparar nombre, descripción, correo de soporte autorizado, icono, gráfico destacado y capturas reales de ruleta, dados y equipos. Ver [borrador ES](STORE_ES.md).
- [ ] Publicar una política accesible en una URL HTTPS pública que no requiera inicio de sesión. Añadirla a la ficha e incorporar texto o enlace dentro de la app. No usar el enlace privado a este repo.
- [ ] Completar Seguridad de los datos, anuncios, público objetivo, clasificación por edades y acceso a la app. Propuesta a verificar si no hay recopilación ni SDKs externos de telemetría: no recopila ni comparte datos según las definiciones de Google Play. El botón de compartir inicia una acción elegida por el usuario; revisar la excepción correspondiente para el formulario.
- [ ] Subir el AAB firmado, habilitar Play App Signing y distribuir a pruebas internas. Revisar pruebas en dispositivos e informe previo al lanzamiento.
- [ ] Si la cuenta es personal y se creó después del 13/11/2023, mantener al menos 12 probadores inscritos en pruebas cerradas durante 14 días consecutivos antes de solicitar producción. La prueba interna no sustituye este requisito.
- [ ] Lanzar solo tras resolver incidencias, aprobar el material y obtener acceso a producción.

Fuentes: [API objetivo](https://support.google.com/googleplay/android-developer/answer/11926878?hl=es), [firma](https://support.google.com/googleplay/android-developer/answer/9842756?hl=es), [Seguridad de los datos](https://support.google.com/googleplay/android-developer/answer/10787469?hl=es), [requisitos de prueba](https://support.google.com/googleplay/android-developer/answer/14151465?hl=es).
