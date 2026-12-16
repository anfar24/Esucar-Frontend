# Tutor Virtual ESUCAR — Versión 0.3.0

Ana Farmer y Hugo León · Profesor Juan Guillermo Azócar · Sede Plaza Vespucio

Proyecto nuevo a partir de la versión 2 (repositorio `ana-farmer/ESUCAR`). Se instala junto a las versiones anteriores porque usa otro identificador (`cl.duoc.tutorvirtual.v3`) y aparece en el teléfono como **Tutor ESUCAR v3**.

Aplicación Android académica con Kotlin, Jetpack Compose y Material 3. Conserva la paleta institucional del proyecto: verde `#007328`, verde claro `#DCE1D6`, dorado `#C5A059` y fondo `#F6FBF3`. Se conecta al backend Spring Boot desplegado en Railway.

## Cambios de la versión 0.3.0

- Login y registro remoto con dominios `@alumno.esucar.cl` y `@profesor.esucar.cl`.
- Cuenta editable, cambio y recuperación simulada de contraseña con código visible en la app.
- Panel diferenciado para estudiante, profesor de asignatura, profesor ayudante y coordinador.
- Entregas, revisiones, correcciones y avisos sincronizados con el backend.
- Selección de profesor con coincidencias 100%, 75%, 50% y navegación anterior/siguiente antes de confirmar.
- Panel del coordinador para consultar asignaciones, reasignar estudiantes y crear docentes.
- Registro de dispositivos y notificaciones push mediante Firebase Cloud Messaging.
- Borradores y contenidos educativos locales conservados para uso sin conexión.

## Funciones

- Pantalla inicial en cada apertura: Comenzar para visitantes y saludo personalizado con transición automática de dos segundos para perfiles locales guardados.
- Inicio Ruta de titulación: cabecera institucional, acción para continuar, cinco etapas conectadas y próxima entrega.
- Navegación inferior Ruta / Tutor / Biblioteca y menú para guía, anteproyecto, avances y perfil.
- Cinco etapas metodológicas alimentadas desde `GuiaRepository`.
- Anteproyecto con ocho apartados, validación de completitud, borradores y resumen.
- Tutor de preguntas frecuentes con búsqueda textual y categorías, disponible sin conexión.
- Biblioteca de orientación local y enlace externo a APA Style.
- Registro de cuatro hitos, envío de versiones y revisión del profesor de prueba con observaciones, aprobación o solicitud de correcciones.
- Progreso calculado desde los apartados completados y compartido entre pantallas.
- Perfil editable, cámara mediante aplicación del sistema y galería con permiso persistente de lectura.
- Notificaciones locales aproximadas a las 09:00 del día de entrega.
- Guardado local con DataStore y ViewModel con StateFlow.

## Ejecutar

Abrir esta carpeta con Android Studio, sincronizar Gradle y ejecutar el módulo `app` en un dispositivo API 24 o superior. El SDK configurado es compileSdk 37 / targetSdk 36; usar el JDK integrado de Android Studio.

```powershell
./gradlew.bat assembleDebug testDebugUnitTest
./gradlew.bat connectedDebugAndroidTest lintDebug
```

### APK firmada para la entrega

El ejecutable de entrega es [app-release.apk](app/release/app-release.apk). Abre el enlace de GitHub, descarga el archivo e instálalo en el teléfono Android.

Para volver a generarla, usa **Build → Generate Signed App Bundle or APK… → APK**, selecciona la variante **release** y utiliza el almacén de claves `.jks` del equipo. El archivo de firma y sus contraseñas se custodian fuera del repositorio.

Para compilar el frontend con Firebase, coloca la configuración Android en `app/google-services.json`, junto a `app/build.gradle.kts`. La APK generada incorpora esa configuración.

APK de depuración: `app/build/outputs/apk/debug/app-debug.apk`.

La carpeta `output/` contiene archivos locales de trabajo y está excluida del repositorio.

Si el JDK de Windows muestra `Unable to establish loopback connection`, utilizar `tools/verify.ps1`, que configura una ruta temporal corta únicamente para el proceso de verificación.

## Organización

- `MainActivity.kt`: entrada y tema.
- `ui/screens/EsucarApp.kt`: navegación, componentes compartidos y pantallas.
- `ui/screens/Reminders.kt`: programación y recepción de recordatorios.
- `viewmodel/TutorViewModel.kt`: estado compartido y persistencia local.
- `data/repository`: guía y preguntas frecuentes didácticas.
- `ui/theme`: colores y tipografía.

La navegación activa utiliza `EsucarApp`; se eliminaron las pantallas anteriores para evitar mantener contenido duplicado.

## Uso y alcance

Guardar cada borrador antes de salir; «Completar» requiere al menos 20 caracteres, lo cual comprueba completitud mínima y no calidad académica. Se puede volver a guardar como borrador para reabrir el apartado. El tutor usa contenido local, no un servicio de IA. La app incluye dos identidades locales de demostración y recuerda la última seleccionada. No existe autenticación ni sincronización institucional.

Tras guardar o cambiar fechas y estados de envío, pulsar «Programar / actualizar recordatorios». Repetir después de reiniciar el teléfono. Los hitos enviados no se programan al actualizar recordatorios. El sistema puede retrasar las alarmas y requiere autorización de notificaciones desde Android 13.

La foto se conserva entre reinicios. La cámara se abre con una aplicación externa mediante FileProvider; no se solicita permiso de acceso directo al sensor. Cancelar conserva la foto anterior.

La bienvenida y el inicio utilizan el escudo suministrado por el usuario. El recorte del margen exterior se aplica al renderizar, conservando intacto el archivo original y su diseño. Quedan pendientes fotografías y documentos institucionales autorizados. El contenido local orienta y debe ser revisado por el profesor guía.

## Verificación

Las pruebas unitarias cubren el cálculo del progreso y los estados de entrega; las instrumentadas cubren la entrada a la guía, su detalle, los hitos y la conservación del borrador al recrear la actividad. Cámara, galería y entrega real de notificaciones requieren comprobación adicional en teléfono físico. La cuadrícula y el ancho del contenido se adaptan con WindowSizeClass; queda pendiente validar exhaustivamente tablet y escalas de fuente grandes.

## Icono de la aplicación

El icono de lanzamiento utiliza el escudo original sobre verde institucional, con variantes adaptativas, redondas y de compatibilidad para Android 7. La capa monocromática utiliza un escudo con libro para los iconos temáticos del sistema. Los recursos pueden regenerarse con `java tools/GenerateLauncherIcons.java .`.

## Diseño Ruta de titulación

El inicio implementa la propuesta visual de Ruta: fondo claro, cabecera verde oscuro con escudo y decoración vegetal, títulos serif, acentos dorados, una acción principal y una línea vertical de etapas. Los valores proceden del perfil, los borradores y las fechas guardadas; no se precargan ejemplos de progreso ni entregas.

Las etapas agrupan ocho apartados: problema/delimitación, objetivos/preguntas/justificación, marco conceptual, metodología y resultados. Al pulsar una etapa se abre y se desplaza al apartado pendiente. El menú de la cabecera conserva el acceso a perfil y módulos secundarios.

Los seis apartados originales permanecen guardados. Si estaban completos, representan el 75 % de los ocho apartados actuales y la ruta continúa en metodología. El estado de completitud registrado por el estudiante no equivale a aprobación docente.

## Dos perfiles de prueba asociados

- **Estudiante de prueba 1**: `estudiante1@esucar.example`.
- **Profesor de prueba 1**: `profesor1@esucar.example`.

El estudiante está asignado exclusivamente a ese profesor. El botón **Cambiar de perfil** está en ambas cabeceras, las pantallas internas y el menú. El cambio vuelve al inicio del rol seleccionado y conserva los cambios guardados. Las identidades de prueba y su asociación son fijas; la foto y asignatura se guardan separadas para cada perfil.

La primera apertura selecciona el estudiante; las posteriores recuerdan el último perfil. Es una demostración local sin contraseña. El registro personal anterior se conserva como respaldo y sus borradores se copian una sola vez al estudiante de prueba.

### Probar una revisión

1. Como estudiante, completar y guardar los apartados de un hito (mínimo 20 caracteres cada uno).
2. En Mis avances, pulsar **Enviar al profesor**. Se guarda una copia de la versión enviada.
3. Pulsar **Cambiar de perfil** y elegir Profesor de prueba 1.
4. Abrir las entregas del estudiante, leer la versión enviada y aprobarla o solicitar correcciones con una observación.
5. Volver al estudiante para ver el estado y la retroalimentación. Enviar una nueva versión inicia una nueva revisión.

Las ediciones posteriores del borrador no alteran la copia enviada. El profesor no modifica borradores del alumno y el alumno no puede asignarse aprobaciones. El ViewModel comprueba estas operaciones, además de separar sus pantallas. Son permisos de una demostración en un solo dispositivo; no equivalen a autenticación remota.

## Rediseño — Paso 1: Room, login y trabajos en grupo

- **Base de datos local con Room** (`data/local`): tablas `usuarios`, `trabajos` e `integrantes` (tabla intermedia: un trabajo puede tener uno o más estudiantes y un profesor guía). Los id son UUID para facilitar una futura sincronización con la nube.
- **Repositorios como interfaces** (`data/repository`): `AuthRepository` y `TrabajoRepository`, implementados hoy con Room (`RoomAuthRepository`, `RoomTrabajoRepository`). `data/Dependencias.kt` decide qué implementación se usa.
- **Login y registro** con rol (estudiante o profesor guía) y grado. Contraseñas guardadas con sal + SHA-256 (`utils/Seguridad.kt`). La sesión se recuerda con DataStore (`SesionStore`).
- **Mis trabajos**: el estudiante crea un trabajo eligiendo su etapa (Anteproyecto, Primera etapa, Etapa final con defensa) y obtiene un código `ESU-XXXX`. Compañeros y profesor guía se unen con ese código.
- **Validaciones centralizadas** en `utils/Validadores.kt`, usadas por `AuthViewModel` y `TrabajoViewModel`; las pantallas solo muestran el error (ícono, mensaje animado y sacudida del campo).
- Reglas: máximo 4 estudiantes y 1 profesor por trabajo (`ReglasTrabajo`), un trabajo por estudiante en cada etapa, solo estudiantes crean trabajos.
- Al entrar a un trabajo se abre por ahora la app anterior; sus pantallas se rediseñan en los pasos siguientes. Las pruebas instrumentadas antiguas quedan en pausa (`@Ignore`) hasta entonces. Pruebas nuevas: `ValidadoresTest`.

## Rediseño — Paso 2: Asignaturas, versiones, comentarios e historial

- **Asignaturas** (reemplaza "Mis trabajos"): desplegables **Programa** (Perfeccionamiento) y **Asignatura** (Trabajo de Anteproyecto, Trabajo de Título I, Trabajo de Título II). Muestra el trabajo del usuario en esa asignatura.
- **Crear trabajo**: nombre **provisorio o final**, editable después desde el detalle.
- **Código para compartir** con el menú de Android (WhatsApp, correo…) o copiar. Es el mismo código para compañeros y profesor guía; los permisos dependen del rol (`Permisos`): estudiantes editan y suben versiones, el profesor guía solo ve y comenta.
- **Detalle del trabajo** con modo *Solo ver* y modo *Editar / nueva versión*.
- **Versiones del documento**: el estudiante sube su avance en un solo archivo Word o PDF (máx. 20 MB). Cada subida es una versión nueva; las anteriores se conservan. Se abren en modo lectura con la app del teléfono.
- **Comentarios** por versión (profesor y estudiantes).
- **Historial de modificaciones**: quién creó el trabajo, cambió el nombre, se unió, subió una versión o comentó, con fecha y hora.
- Base de datos versión 2 (tablas `versiones`, `comentarios`, `historial`). Al actualizar desde el paso 1 la base local se recrea.

## Rediseño — Paso 3: cuadernos, docentes, observaciones y nota

- **Sin "crear trabajo"**: al elegir el programa, cada estudiante recibe **3 cuadernos** (Trabajo de Anteproyecto, Trabajo de Título I y Trabajo de Título II). Quedan como registro, con nota y observaciones.
- **Docentes**: rol *Docente*. Se cargan docentes de demostración (Profesor 1 a 5, correo `profesorN@esucar.cl`, contraseña `Esucar2026`).
  - **Profesor de la asignatura**: asignado por defecto en cada cuaderno (`DocentesDemo`).
  - **Profesor guía**: solo en Título I y II; el grupo lo elige de la lista.
- **Trabajo en grupo**: un estudiante ingresa el código del cuaderno de su compañero; su cuaderno vacío de esa asignatura se reemplaza por el del grupo.
- **Cuaderno** (botón formal "Ingresar al anteproyecto" / "Ingresar al proyecto de título"):
  1. Datos, nombre provisorio o final, y docentes.
  2. **Adjunta tu anteproyecto / informe de avance / tesis** (Word o PDF, por versiones) y **Enviar a evaluación**.
  3. **Apartados** con *Qué debes hacer*, *Preguntas frecuentes* (Guía metodológica ESUCAR), *Bibliografía recomendada* (programas oficiales) y *Observaciones del profesor* con ubicación (página, párrafo, frase) y tipo (bien logrado, corregir, redacción, falta citar, eliminar). El estudiante marca cada observación como corregida.
  4. **Evaluación**: el profesor guía (Título I y II) o el profesor de la asignatura (Anteproyecto) registra la nota 1,0–7,0 con comentario, o devuelve el cuaderno para corregir.
  5. Grupo, código para compañeros e historial.
- Estados: En desarrollo → Enviado a evaluación → Evaluado (solo lectura).
- Base de datos versión 3. Las pantallas antiguas "Mi anteproyecto" y "Mis avances" redirigen a los cuadernos.

## Entrega EFT

### APK firmado

- **APK:** `app/release/app-release.apk`
- **Llave:** `keystore/esucar.jks` (alias `esucar`)
- **Configuración:** bloque `signingConfigs` en `app/build.gradle.kts`

Se generó en Android Studio con **Build → Generate Signed App Bundle or APK → APK**, usando el archivo `.jks` y la variante `release`. La firma identifica al autor y permite instalar y actualizar la app en dispositivos reales. En un proyecto real, las contraseñas de la llave se guardan fuera del repositorio.

Para compilar se necesita el archivo `app/google-services.json` de Firebase, que no se publica en el repositorio.

### Pruebas unitarias

Carpeta `app/src/test`. Usan JUnit y MockK para simular la API, sin internet ni servidor.

- `ApiAuthRepositoryTest`: validación de correo, registro, roles (estudiante, profesor, ayudante y coordinador) y errores 401, 409, 500 y sin conexión.
- `ProfesorGuiaRepositoryTest`: temas, coincidencias, asignación con token y mensajes de error.
- `CitaRepositoryTest`: formato APA, DOI inválido, errores de Crossref y guardado en Room.
- `ProfesorGuiaViewModelTest`: validación del perfil del profesor.

### Endpoints

- **Propios:** backend Spring Boot en `https://esucar-tutor-api-production.up.railway.app/` (código en `github.com/hleonCLduoc/Esucar-Backend-`).
- **Externo:** `GET https://api.crossref.org/works/{doi}` para generar citas APA.

### Trabajo colaborativo

- **Ana Farmer (`anfar24`):** app móvil v3, Room, integración Retrofit, login y registro, profesor guía, cita APA con Crossref, pruebas unitarias y APK firmado.
- **Hugo León (`hleonCLduoc`):** backend, Supabase, roles, cuentas y contraseñas, entregas, avisos, notificaciones Firebase y despliegue en Railway.

Planificación en Trello: https://trello.com/b/FyC3YLBo/esucar-tutor-virtual
