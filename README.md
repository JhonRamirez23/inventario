# Sistema Inventarios

MVP de inventario y nómina para una prueba técnica.

```bash
bash start.sh
```

Luego abre `http://localhost:4200`. Guía para usuarios: [Manual de usuario](MANUAL.md).

## Problema y propuesta
Un negocio de alimentos necesita saber qué tiene en bodega y quién puede modificarlo.
Si las compras se anotan aparte, las existencias dejan de coincidir con lo recibido.
La propuesta registra la recepción de una compra y actualiza el inventario en una sola
transacción: se guarda todo o no se guarda nada. Se complementa con un módulo pequeño
de empleados y liquidación, separado por roles.

## Qué se construyó en este MVP
- Autenticación con access token JWT y refresh token en cookie HttpOnly.
- Roles `SUPERADMIN`, `COMPRAS` y `NOMINA`, con autorización en el backend.
- Consulta, creación y edición de productos, control de versión y desactivación por rol.
- Registro de compras con actualización de existencias y movimientos de inventario.
- Registro de empleados y liquidación simple por periodo.
- Alta de usuarios `COMPRAS` y `NOMINA` por el superadmin.

## Qué queda para después
- Reglas legales colombianas, prestaciones y prorrateo de la nómina. Hoy el bruto es el
  salario base completo, las deducciones son cero y el neto es igual al bruto.
- Empaquetar backend y Angular en contenedores. Compose solo levanta PostgreSQL.

## Requisitos y arranque
Java 21, Docker con Docker Compose, Node.js/npm, Bash (en Windows, Git Bash) y `curl`.

`start.sh` levanta PostgreSQL 17, espera su healthcheck (hasta 120 s), arranca el
backend para que Flyway aplique las migraciones, espera a que `GET /api/health`
responda `{"status":"UP"}` (hasta 120 s) y solo entonces inicia Angular.

| Servicio | Dirección |
|---|---|
| Aplicación | `http://localhost:4200` |
| API | `http://localhost:8081` |
| Healthcheck | `http://localhost:8081/api/health` |

## Usuarios y datos de ejemplo
El perfil `demo`, activado por `start.sh`, carga sin duplicar tres usuarios, cinco
categorías, quince productos y tres empleados.

| Usuario | Contraseña | Acceso |
|---|---|---|
| `superadmin` | `Demo2026*` | Todo, incluidos los usuarios |
| `compras` | `Demo2026*` | Productos y compras |
| `nomina` | `Demo2026*` | Empleados y nómina |

## Configuración
Opcionalmente, copia `.env.example` a `.env`. No subas `.env` al repositorio.

| Variable | Uso | Valor predeterminado |
|---|---|---|
| `POSTGRES_DB` | Base de datos | `inventario` |
| `POSTGRES_USER` | Usuario de la base | `inventario` |
| `POSTGRES_PASSWORD` | Contraseña de la base | `inventario` |
| `POSTGRES_PORT` | Puerto de PostgreSQL | `5432` |
| `SERVER_PORT` | Puerto del backend | `8081` |
| `JWT_SECRET` | Firma de los JWT | Valor de desarrollo en `application.yaml` |
| `REFRESH_COOKIE_SECURE` | Cookie refresh solo por HTTPS | `false` |
| `CORS_ALLOWED_ORIGINS` | Orígenes permitidos | `http://localhost:4200,http://localhost:8081` |
| `DEMO_PASSWORD` | Clave de los usuarios demo | `Demo2026*` |

## Decisiones importantes
- **Capas por módulo** en el backend y **carpetas por funcionalidad** en Angular.
- **Transacción en el servicio de compras**, para no dejar registros a medias.
- **Versión en el producto:** un cambio sobre datos desactualizados responde 409.
- **JWT sin sesión HTTP**, con refresh token en cookie HttpOnly.
- **Flyway** para versionar el esquema.

Detalle en [docs/decisiones.md](docs/decisiones.md).

## Núcleo obligatorio
Las pruebas usan PostgreSQL con Testcontainers. Con Docker encendido:
`cd backend && ./mvnw verify`.

| Punto | Dónde se demuestra |
|---|---|
| 1. Transacción y rollback | `PurchaseService`, `PurchaseRollbackIT` |
| 2. Concurrencia optimista (409) | `ProductController`, `ProductConflictIT` |
| 3. Listado paginado sin N+1 | `ProductController`, `ProductQueryCountIT` |
| 4. Errores de validación uniformes | `ValidationIT` |
| 5. Autenticación, roles y 403 | `SecurityConfig`, `AuthorizationIT`, `UserManagementIT` |
| 6. Migraciones versionadas | `backend/src/main/resources/db/migration/`, `MigrationIT` |
| 7. Pruebas contra PostgreSQL | Pruebas `*IT` con Testcontainers |
| 8. Un comando y datos de ejemplo | `start.sh`, `DemoUserLoader`, `DemoDataIT` |

## Uso de IA
| Herramienta | Para qué se usó |
|---|---|
| Claude (chat) | Planear `AGENTS.md`, skills y fases; redactar el borrador del manual y del README |
| Codex (agente) | Desarrollar el proyecto por fases siguiendo `AGENTS.md` y las skills |

Al agotarse los tokens de uso del agente, solucioné manualmente algunas fallas:
- Código en los mensajes de error al usuario
- Formateo en el CSS

Registro completo en [docs/uso-ia.md](docs/uso-ia.md).