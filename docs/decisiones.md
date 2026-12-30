# Decisiones

## Fase 0

- Se usa PostgreSQL 17 tanto en Docker Compose como en Testcontainers para evitar
  diferencias entre desarrollo y pruebas.
- Flyway es la fuente de verdad del esquema inicial; Hibernate queda configurado
  con `ddl-auto: validate` y no crea tablas.
- El frontend se mantiene como aplicación Angular 21 sin SSR, tal como exige el
  alcance del proyecto.
- `start.sh` coordina la disponibilidad de PostgreSQL y el healthcheck del backend
  antes de iniciar Angular.

## Fase 1

- La API usa sesiones stateless, JWT HS256 con claims `sub` y `roles`, y
  `@EnableMethodSecurity` con `@PreAuthorize`; no se implementa un filtro JWT propio.
- El refresh token se genera aleatoriamente, se almacena únicamente como hash
  SHA-256 y se entrega en cookie HttpOnly, SameSite Strict, con `Path=/api/auth`.
- El refresh rota el token. Si se reutiliza un token revocado, se revocan los
  refresh tokens activos del usuario dentro de una transacción que conserva la
  revocación aunque la respuesta sea 401.
- CSRF queda desactivado porque la API usa Bearer para el access token y una cookie
  SameSite Strict limitada a `/api/auth`; cuando los puertos difieren, las solicitudes
  con la cookie usan credenciales y el backend permite el origen explícito mediante CORS.
- Failsafe queda configurado para que las pruebas `*IT` se ejecuten durante
  `verify`, usando PostgreSQL 17 real mediante Testcontainers.

## Fase 2

- El listado de productos usa `Specification` con `@EntityGraph` para cargar la
  categoría en la misma consulta y evitar N+1; el tamaño máximo de página es 100
  y el ordenamiento usa una lista blanca de campos.
- La actualización exige la versión recibida en el DTO y compara explícitamente
  antes de modificar. Las entidades nuevas mantienen `version` nula hasta que
  Hibernate las persiste, porque usan UUID asignado; así Spring Data las trata
  como nuevas y la base inicializa la versión en 0.
- La desactivación es una operación separada (`DELETE`) reservada a `SUPERADMIN`;
  los listados de esta fase muestran productos activos.

## Fase 3

- El registro de una compra se concentra en `PurchaseService.register` dentro de
  una sola transacción: persiste la compra y sus ítems, incrementa el stock mediante
  `ProductService` y registra un movimiento por ítem.
- El rollback se demuestra con PostgreSQL real y `@MockitoSpyBean` sobre
  `StockMovementRepository`, provocando un fallo en el segundo movimiento y
  verificando que no queden compras, ítems, movimientos ni stock incrementado.

## Fase 4

- La nómina mínima registra empleados con salario base y consulta los empleados
  activos. Cada liquidación guarda un periodo cerrado y una línea por empleado activo.
- La liquidación toma el salario base completo como bruto para el periodo, aplica
  deducciones de cero y calcula neto igual al bruto. No prorratea por días ni aplica
  reglas legales; ese alcance queda explícitamente fuera del MVP.
- La creación del periodo y sus ítems se guarda en una única transacción. Se usan
  las tablas `employees`, `payroll_runs` y `payroll_items` de V1, por lo que no se
  agrega una migración para esta fase.

## Fase 5

- El frontend usa rutas lazy por pantalla y guards de rol solo como ayuda de
  navegación; la API sigue siendo la autoridad para la autorización.
- El access token vive en memoria. El refresh token permanece en cookie HttpOnly;
  la restauración de sesión ocurre antes de activar rutas y el interceptor comparte
  un único refresh ante respuestas 401.
- En desarrollo, Angular reenvía `/api` al backend `localhost:8081`, manteniendo
  las URL relativas del cliente. CORS usa una lista configurable de orígenes
  explícitos, permite credenciales y no usa comodines.
- La UI obtiene las categorías disponibles de productos activos del primer listado,
  porque la API existente no expone un endpoint independiente de categorías.

## Fase 6

- El endpoint `POST /api/users` queda limitado en el backend al rol SUPERADMIN.
  Los únicos roles asignables son COMPRAS y NOMINA; se almacenan contraseñas BCrypt
  y la respuesta solo incluye identificador, nombre y rol.
- El perfil `demo` crea de forma idempotente `superadmin`, `compras` y `nomina` con
  la contraseña configurable `DEMO_PASSWORD` (por defecto `Demo2026*`). El comando
  `start.sh` activa ese perfil para que los accesos de ejemplo estén disponibles.
- La pantalla de alta se carga con ruta lazy y guard SUPERADMIN; el enlace del menú
  también se muestra solo a ese rol. La autorización efectiva permanece en Spring.

## Extensión de catálogo demo

- El perfil `demo` completa el catálogo con cinco categorías, quince productos y
  tres empleados. Omite cada fila existente por nombre, SKU o número de documento,
  respectivamente, y no actualiza registros previamente creados.
- La creación de productos queda disponible en `POST /api/productos` para COMPRAS
  y SUPERADMIN; los endpoints `/api/products` existentes se conservan.
- El formulario reutiliza las categorías que aparecen en el catálogo. El perfil demo
  siembra productos para que esas categorías estén disponibles desde el primer uso.
