# Resultados de pruebas · 14/12/2026

Comando final: `mvn clean verify` (equivalente: `mvnw.cmd clean verify`).

Resultado: **BUILD SUCCESS**. **59 pruebas, 0 fallos, 0 errores, 0 omitidas**.

| Alcance | Cobertura de líneas | Cobertura de ramas |
|---|---|---|
| Backend completo | 89.0 % (397/446) | 79.2 % (103/130) |
| Paquete de servicios | 91.7 % (232/253) | 84.2 % (101/120) |

Herramienta: JaCoCo 0.8.14. Porcentajes calculados sumando las líneas/ramas cubiertas y no cubiertas del CSV generado; no son porcentajes de requisitos funcionales ni una garantía de ausencia de errores.

| Clase de pruebas | Ejecutadas | Fallos | Errores |
|---|---:|---:|---:|
| `CuentaApiIntegrationTests` | 10 | 0 | 0 |
| `DemoRecuperacionIntegrationTests` | 2 | 0 | 0 |
| `TutorApiApplicationTests` | 1 | 0 | 0 |
| `AsignacionServiceTests` | 5 | 0 | 0 |
| `AuthServiceTests` | 19 | 0 | 0 |
| `PasswordResetServiceTests` | 16 | 0 | 0 |
| `ProfesorServiceTests` | 3 | 0 | 0 |
| `SmtpPasswordResetDeliveryTests` | 3 | 0 | 0 |

## Qué se comprobó

- Registro/login, dominios, normalización de correo, BCrypt y expiración de sesión.
- Edición de nombre/correo, correo duplicado, conservación de ID/rol y revocación por cambio de correo.
- Cambio de contraseña: clave actual, contraseña nueva válida/distinta, nuevo login y tokens anteriores revocados.
- Recuperación: código aleatorio, vencimiento, uso único, reemplazo, espera de reenvío, cuenta inexistente y cambios previos de correo/clave.
- Transporte SMTP simulado y fallo de entrega, sin correos reales.
- Simulación por defecto, sin perfil demo: código visible, cambio de clave efectivo y rechazo al reutilizarlo.
- Transporte no simulado: ausencia de `codigoSimulado` en la respuesta.
- Respuestas HTTP y validación de JSON/DTO mediante MockMvc y base H2.
- Pruebas existentes de perfiles de profesores y asignación/reserva de cupos.

## Límites de la verificación

H2 es una base temporal de pruebas. No se ejecutaron cambios en Supabase ni se verificó un proveedor SMTP real. No se modificó Android ni se desplegó el backend. El código para mostrar/copiar el código en Android se entrega como ejemplo para integrar en la guía de Ana.

La sesión y los códigos siguen en memoria de una sola instancia. La recuperación simulada no verifica identidad y corresponde a las cuentas ficticias de este proyecto. No necesita activar perfiles.

Reporte visual local: `target/site/jacoco/index.html`. Detalle JUnit: `target/surefire-reports/`. El ZIP de fuentes no incluye target; se generan con el comando de pruebas.
