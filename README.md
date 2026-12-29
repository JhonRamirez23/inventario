# Sistema Inventarios

MVP de inventario y nómina para una prueba técnica. El flujo principal registra la
recepción de una compra y actualiza el inventario dentro de una transacción.

## Qué incluye

- Autenticación con access token JWT y refresh token en cookie HttpOnly.
- Roles `SUPERADMIN`, `COMPRAS` y `NOMINA`, con autorización en backend.
- Consulta y edición de productos, control de versión y desactivación por rol.
- Registro de compras con actualización de existencias y movimientos de inventario.
- Registro de empleados y liquidación simple por periodo.
- Alta de usuarios `COMPRAS` y `NOMINA` por el superadmin.

La liquidación usa el salario base completo como valor bruto, deducciones cero y neto
igual al bruto. No prorratea días ni implementa cálculo legal colombiano.

## Requisitos y arranque

Requisitos: Java 21, Docker con Docker Compose, Node.js/npm, Bash y `curl`.

Desde la raíz del repositorio:

```bash
bash start.sh
```

El script inicia PostgreSQL 17 mediante Docker Compose, espera su healthcheck hasta
120 segundos, arranca el backend para que Flyway aplique las migraciones y espera
hasta 120 segundos a que `GET /api/health` responda HTTP 200 con `{"status":"UP"}`.
Solo entonces inicia Angular.

Direcciones locales:

| Servicio | Dirección |
|---|---|
| Angular | `http://localhost:4200` |
| API y healthcheck | `http://localhost:8081` |
| Healthcheck | `http://localhost:8081/api/health` |

El Compose actual levanta PostgreSQL. Backend y frontend se ejecutan localmente desde
`start.sh`.

## Configuración y datos demo

Puedes copiar `.env.example` a `.env` y cambiar los valores antes de iniciar. El
archivo `.env` es local y no debe agregarse al repositorio. Las variables disponibles
son:

| Variable | Uso | Valor predeterminado |
|---|---|---|
| `POSTGRES_DB` | Base de datos PostgreSQL | `inventario` |
| `POSTGRES_USER` | Usuario PostgreSQL | `inventario` |
| `POSTGRES_PASSWORD` | Contraseña PostgreSQL | `inventario` |
| `POSTGRES_PORT` | Puerto local de PostgreSQL | `5432` |
| `SERVER_PORT` | Puerto del backend | `8081` |
| `JWT_SECRET` | Secreto para firmar JWT | Valor de desarrollo en `application.yaml` |
| `REFRESH_COOKIE_SECURE` | Marca Secure de la cookie refresh | `false` |
| `CORS_ALLOWED_ORIGINS` | Orígenes CORS permitidos | `http://localhost:4200,http://localhost:8081` |
| `DEMO_PASSWORD` | Contraseña de los usuarios demo | `Demo2026*` |

El perfil `demo`, activado por `start.sh`, carga de forma idempotente los usuarios
`superadmin`, `compras` y `nomina`, cinco categorías, quince productos y tres
empleados. La contraseña inicial para los tres usuarios es `Demo2026*`, salvo que se
cambie `DEMO_PASSWORD`.

## Pruebas del núcleo

| Punto | Dónde se demuestra |
|---|---|
| Migraciones Flyway | `backend/src/main/resources/db/migration/`; `MigrationIT` |
| Autenticación y autorización 401/403 | `SecurityConfig`, `AuthorizationIT`, `ValidationIT` |
| CORS permitido y rechazado | `SecurityConfig`, `CorsIT` |
| Productos, conflicto de versión y consultas | `ProductController`, `ProductConflictIT`, `ProductQueryCountIT` |
| Compra transaccional y rollback | `PurchaseService`, `PurchaseRollbackIT` |
| Empleados y liquidación simple | `PayrollService`, `PayrollIT` |
| Usuarios demo y alta por superadmin | `DemoUserLoader`, `UserController`, `UserManagementIT`, `DemoDataIT` |

Las pruebas de integración usan PostgreSQL mediante Testcontainers y se ejecutan con
Maven Failsafe durante `verify`. Requieren Docker disponible.

## Decisiones y uso de IA

Las decisiones de arquitectura y alcance están en [`docs/decisiones.md`](docs/decisiones.md).
Las correcciones de IA registradas durante el desarrollo están en
[`docs/uso-ia.md`](docs/uso-ia.md).

## Pendiente y límites

- La nómina no calcula prestaciones ni reglas legales colombianas.
- El Compose no empaqueta el backend ni Angular en contenedores; `start.sh` inicia
  esos dos servicios localmente.
- El manual de usuario y las capturas de la aplicación quedan pendientes.
