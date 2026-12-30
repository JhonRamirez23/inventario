# AGENTS.md — MVP Inventario y Nómina

## Objetivo
Prueba técnica evaluada. Prioridad: núcleo completo y explicable > más pantallas.
Función principal: **recepción de compras que actualiza el inventario**.
Nómina es un módulo mínimo (empleados + liquidación simple, sin cálculo legal colombiano).

## Stack
Java 21 · Spring Boot 4.2.x (Maven, MVC) · JPA/Hibernate · Flyway · PostgreSQL 17 ·
Angular 21 (sin SSR) · JUnit + Testcontainers 2 · Docker Compose

## Estructura
    backend/  paquete por módulo: auth, inventory, purchasing, payroll, shared
              (cada módulo: web, dto, service, repository, domain)
    frontend/ Angular: core (auth, interceptors, guards) y features
    docs/     decisiones.md, uso-ia.md, capturas/

Detalle de capas y carpetas: docs/arquitectura.md (leer antes de crear archivos).

## Roles
| Acción | SUPERADMIN | COMPRAS | NOMINA |
|---|---|---|---|
| Ver y editar productos | sí | sí | no |
| Registrar compra | sí | sí | no (403) |
| Empleados y liquidación | sí | no (403) | sí |
| Desactivar producto | sí | no (403) | no (403) |

## Modelo
users, refresh_tokens, categories, products(version), purchases, purchase_items,
stock_movements, employees, payroll_runs, payroll_items

## Skills (leer el que aplique ANTES de escribir código)
| Tarea | Skill |
|---|---|
| Entidades, servicios, API, errores, migraciones | .agents/skills/backend-spring |
| Login, JWT, refresh, roles | .agents/skills/auth-jwt |
| Cualquier prueba | .agents/skills/pruebas-nucleo |
| Pantallas Angular | .agents/skills/frontend-angular |
| Docker, README, manual, commits | .agents/skills/entrega |

## Fases (una a la vez)
| Fase | Contenido | Hecho cuando | Horas |
|---|---|---|---|
| 0 | Esqueleto, compose con PostgreSQL, V1 | La app arranca y migra | 1.5 |
| 1 | Auth, roles, formato de error | Pruebas 401/403/400 pasan | 3 |
| 2 | Productos: listado y versión | Pruebas N+1 y 409 pasan | 2.5 |
| 3 | Compra transaccional | Prueba de rollback pasa | 2 |
| 4 | Nómina mínima | Liquidar un periodo funciona | 1.5 |
| 5 | Frontend | Flujos completos en navegador | 2.5 |
| 6 | Usuarios y accesos (punto 11), backend y pantalla | Los 3 usuarios demo inician sesión y el superadmin crea COMPRAS y NOMINA | 1.5 |
| 7 | Compose completo, README, MANUAL | Arranca desde un clon limpio | 2 |

## Reglas de trabajo
1. Antes de cada fase: presentar plan corto y esperar aprobación.
2. No agregar dependencias, pantallas ni funciones que no estén aquí sin preguntar.
3. Cada punto del núcleo lleva su prueba en la misma fase. Nunca borrar, saltar o debilitar una prueba para que pase.
4. Commits y PR según docs/flujo-git.md: pedir aprobación al terminar cada funcionalidad. Sin aprobación no hay commit, push ni PR.
5. Al cerrar fase: ejecutar `./mvnw verify` (o `ng build`), mostrar el resultado real, explicar los archivos clave y hacer 3 preguntas de defensa al autor.
6. Decisiones en docs/decisiones.md. En docs/uso-ia.md registrar solo correcciones que hayan ocurrido de verdad.
7. Si una API o versión no está clara, verificar en la documentación; no inventar.
8. Crear `start.sh` como único comando de arranque, documentado en el README como `bash start.sh`: levanta PostgreSQL con Docker Compose, espera a que esté saludable (con tiempo límite y error si falla), inicia el backend para que Flyway migre y, solo si queda saludable, levanta Angular.
9. Correr en terminal con previa autorización del usuario.
10. CORS en Spring Security (`.cors()` con un `CorsConfigurationSource`): orígenes exactos por variable de entorno (por defecto `http://localhost:4200` y `http://localhost:8081`), métodos GET, POST, PUT, DELETE y OPTIONS, headers `Authorization` y `Content-Type`, `allowCredentials=true` y sin `*`. Incluir una prueba de integración con un origen permitido y otro rechazado (403).
11. Roles SUPERADMIN, COMPRAS y NOMINA: el superadmin inicial se crea con un cargador idempotente, y solo él puede crear usuarios con rol COMPRAS o NOMINA (`POST /api/users`, contraseña con BCrypt, nunca devuelta; nombre duplicado responde 409). Conservar los usuarios de ejemplo COMPRAS y NOMINA del perfil `demo` e incluir una pantalla de alta visible solo para el superadmin y pruebas de 201 y 403.
