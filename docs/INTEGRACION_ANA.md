# Para Ana · Perfil y contraseñas

Entrega del backend del 14/12/2026. No cambió el JSON de registro/login ni se usa JWT. Configura la misma URL base que usa actualmente la app.

## 1. Rutas nuevas

| Pantalla | Método / ruta | Cuerpo | Respuesta |
|---|---|---|---|
| Mi cuenta | GET `/api/usuarios/mi-perfil` | Sin cuerpo, Bearer | `UsuarioResponse` |
| Editar cuenta | PUT `/api/usuarios/mi-perfil` | `nombre`, `correo` opcional | `UsuarioResponse` |
| Cambiar clave | PUT `/api/auth/password` | `passwordActual`, `passwordNueva`, Bearer | `MensajeResponse` |
| Recuperación: pedir código | POST `/api/auth/recuperar-password` | `correo`, sin Bearer | `RecuperacionResponse` |
| Recuperación: confirmar | POST `/api/auth/restablecer-password` | `token`, `passwordNueva`, sin Bearer | `MensajeResponse` |
| Salir | POST `/api/auth/logout` | Sin cuerpo, Bearer | `MensajeResponse` |

Las especialidades/cupos siguen en PUT `/api/profesores/mi-perfil`. No mezclar ese formulario con la edición de nombre/correo.

## 2. DTO Kotlin para agregar

Reutiliza el `UsuarioResponse` actual (`id: Long`, `nombre`, `correo`, `rol`). Agrega estos tipos al paquete de red que ya use tu frontend; no dupliques un tipo existente con el mismo nombre.

```kotlin
data class EditarPerfilRequest(val nombre: String, val correo: String? = null)
data class CambiarPasswordRequest(val passwordActual: String, val passwordNueva: String)
data class RecuperarPasswordRequest(val correo: String)
data class RestablecerPasswordRequest(val token: String, val passwordNueva: String)
data class MensajeResponse(val mensaje: String)
data class RecuperacionResponse(
    val mensaje: String,
    val codigoSimulado: String? = null,
    val venceEn: String? = null
)
data class ApiError(
    val status: Int,
    val mensaje: String,
    val campos: Map<String, String> = emptyMap()
)
```

## 3. Métodos Retrofit

Agrega a la interfaz de API existente. Los argumentos `auth` incluyen el prefijo `Bearer `.

```kotlin
@GET("api/usuarios/mi-perfil")
suspend fun miPerfil(@Header("Authorization") auth: String): UsuarioResponse

@PUT("api/usuarios/mi-perfil")
suspend fun editarMiPerfil(
    @Header("Authorization") auth: String,
    @Body datos: EditarPerfilRequest
): UsuarioResponse

@PUT("api/auth/password")
suspend fun cambiarPassword(
    @Header("Authorization") auth: String,
    @Body datos: CambiarPasswordRequest
): MensajeResponse

@POST("api/auth/recuperar-password")
suspend fun pedirRecuperacion(@Body datos: RecuperarPasswordRequest): RecuperacionResponse

@POST("api/auth/restablecer-password")
suspend fun restablecerPassword(@Body datos: RestablecerPasswordRequest): MensajeResponse

@POST("api/auth/logout")
suspend fun logout(@Header("Authorization") auth: String): MensajeResponse
```

Imports: `retrofit2.http.GET`, `PUT`, `POST`, `Header`, `Body`.

## 4. Comportamiento de las pantallas

**Editar perfil:** cargar con GET; habilitar nombre y correo; no habilitar ID ni rol. Enviar PUT. Si solo cambió el nombre, actualizar el usuario en el estado de la app y seguir. Si cambió el correo, un 200 significa que ya se guardó: borrar el token y pedir login con el nuevo correo. El alumno solo puede conservar dominio alumno y el profesor dominio profesor.

**Cambiar contraseña:** solicitar contraseña actual, nueva y confirmación. Comparar nueva/confirmación en Android; enviar solo `passwordActual` y `passwordNueva`. Si responde 200, borrar token, limpiar campos y volver al login. Si responde 400, mostrar el error y mantener la pantalla. No recortar los espacios de las claves.

**Olvidé mi contraseña:** no requiere sesión. Paso A: ingresar correo y pedir código. Mostrar el mensaje genérico recibido. Paso B: pegar el código recibido por correo, ingresar contraseña nueva y confirmación. Enviar `token` (código de recuperación, no token de login) y `passwordNueva`. Un 200 vuelve al login. Código vencido/consumido → 400; permitir solicitar otro. Código válido 15 minutos, reenvío cada 60 segundos.

**Salir:** llamar logout con Bearer y borrar la sesión local. Si ya recibes 401, también puedes borrar la copia local porque no es válida.

Desactivar los botones mientras hay una solicitud, usar corrutinas desde el ViewModel, mostrar indicadores de carga y capturar errores de red. No imprimir tokens ni contraseñas en Logcat.

## 5. Ejemplos JSON

```http
PUT /api/usuarios/mi-perfil
Authorization: Bearer TOKEN_LOGIN
Content-Type: application/json

{"nombre":"Ana Farmer Actualizada"}
```

```json
{"id":1,"nombre":"Ana Farmer Actualizada","correo":"ana@profesor.esucar.cl","rol":"PROFESOR"}
```

```http
PUT /api/auth/password
Authorization: Bearer TOKEN_LOGIN
Content-Type: application/json

{"passwordActual":"ClaveDemo123","passwordNueva":"NuevaClave456"}
```

```json
{"mensaje":"Contraseña actualizada. Inicia sesión nuevamente"}
```

Errores de negocio/validación:

```json
{"status":400,"mensaje":"Revisa los campos enviados","campos":{"nombre":"El nombre es obligatorio"}}
```

Si el error no tiene `mensaje`, mostrar un texto de respaldo. Correo duplicado → 409; sin sesión → 401; sin permisos → 403. Recuperación desactivada → 503.

## 6. Mostrar el código en la misma app: ya funciona por defecto

**No activar ningún perfil especial.** La recuperación simulada ya es el comportamiento normal del proyecto. No necesita SMTP ni acceso a los dominios ficticios.

Después de pedir recuperación, si `respuesta.codigoSimulado != null`, muestra:

```text
Modo de prueba: recuperación simulada
Código de prueba: <codigoSimulado>
[Copiar código] [Continuar]
```

Puedes usarlo para precargar el campo de código. Al confirmar, envía `RestablecerPasswordRequest(token = codigoSimulado, passwordNueva = nuevaClave)`. El servidor lo valida y cambia la contraseña de verdad; luego permite login con esa nueva clave.

El código es aleatorio, de 43 caracteres, dura 15 minutos y es de un solo uso. No lo inventes en Android ni lo hardcodees. Si no viene `codigoSimulado`, conserva el mensaje genérico: la cuenta puede no existir o estar dentro del plazo de reenvío de 60 segundos.

La app muestra el bloque cuando recibe `codigoSimulado`. La simulación no verifica identidad y corresponde a las cuentas ficticias de este proyecto. El transporte SMTP es opcional y solo se activa explícitamente con PASSWORD_RESET_DELIVERY=smtp; no es necesario para la entrega.

### Bloque Compose opcional para mostrar y copiar

Agregar los imports de `android.content.ClipData`, `android.content.ClipboardManager`, `androidx.compose.foundation.layout.*`, `androidx.compose.foundation.text.selection.SelectionContainer`, `androidx.compose.material3.*`, `androidx.compose.runtime.Composable`, `androidx.compose.ui.Modifier`, `androidx.compose.ui.platform.LocalContext` y `androidx.compose.ui.unit.dp`.

```kotlin
@Composable
fun CodigoRecuperacionDemo(codigo: String?) {
    if (codigo == null) return
    val context = LocalContext.current
    Card {
        Column(Modifier.padding(16.dp)) {
            Text("Modo de prueba: recuperación simulada")
            Text("Código de prueba")
            SelectionContainer { Text(codigo) }
            TextButton(onClick = {
                context.getSystemService(ClipboardManager::class.java)
                    .setPrimaryClip(ClipData.newPlainText("Código de prueba", codigo))
            }) { Text("Copiar código") }
        }
    }
}
```

Llamar a `CodigoRecuperacionDemo(respuesta.codigoSimulado)` después de una recuperación exitosa. El código debe pertenecer al estado del ViewModel de esa pantalla; limpiarlo cuando se use, se cambie de cuenta o se salga del flujo.

## 7. Qué quedó verificado

Pruebas unitarias JUnit/Mockito y de integración MockMvc/JPA/H2 con correo simulado. Ver `docs/RESULTADOS_PRUEBAS.md`. No se cambió el frontend ni se probó el SMTP de un proveedor real. No se requiere SQL adicional para estas rutas.

```mermaid
sequenceDiagram
    participant App as Android
    participant API as Spring Boot
    participant Mail as SMTP / Mailpit
    participant DB as PostgreSQL
    App->>API: POST recuperar-password (correo)
    alt Simulación por defecto
        API-->>App: codigoSimulado y venceEn
    else SMTP opcional
        API->>Mail: Código aleatorio, un uso, 15 minutos
        API-->>App: Mensaje genérico
    end
    App->>API: POST restablecer-password (código y nueva clave)
    API->>DB: Guarda nuevo hash BCrypt
    API->>API: Consume código y revoca sesiones
    API-->>App: 200; volver al login
```

## 8. Resumen corto para compartir

Ya están las rutas de editar perfil, cambiar clave, recuperar/restablecer y logout. Registro/login mantienen su contrato. Las claves se guardan con BCrypt. La recuperación usa un código temporal: por defecto se devuelve como codigoSimulado para mostrarlo en la app, sin perfiles especiales ni correos reales. Cambiar clave o correo obliga a iniciar sesión otra vez. No configurar SPRING_PROFILES_ACTIVE=demo: no es necesario; basta reiniciar el backend actualizado. Los cambios están en archivos del backend; no asumir que ya estén desplegados en Render.
