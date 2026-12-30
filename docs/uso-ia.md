# Uso de IA

## Fase 0

- Se corrigió la configuración inicial de Angular para eliminar SSR y conservar
  únicamente el arranque de navegador requerido por el proyecto.
- Se corrigió el contenedor de pruebas para usar la imagen explícita `postgres:17`
  en lugar de `postgres:latest`.
- Se corrigió `start.sh` para mapear las variables `POSTGRES_*` de `.env` a las
  variables `DB_*` que consume Spring.
- Se corrigió la carga de `.env` para normalizar finales de línea CRLF de Windows
  antes de iniciar el backend.

## Fase 1

- Se corrigió el import de `JwsHeader` para la API disponible en Spring Boot 4.2.1.
- Se corrigieron los imports de `AutoConfigureMockMvc` para el paquete de pruebas
  de Spring Boot 4.
- Se corrigió la respuesta de autorización para que `AuthorizationDeniedException`
  devuelva 403 con el formato ProblemDetail.
- Se corrigió la transacción de refresh: una excepción 401 no debe deshacer la
  revocación de tokens detectados como reutilizados.
- Se corrigió la configuración de Maven Failsafe para ejecutar las pruebas `*IT`
  durante `verify`.

## Fase 2

- Se corrigió la construcción de `Specification` para Spring Data de Boot 4.2:
  `Specification.where(null)` es ambiguo y combinar una especificación nula
  produce una excepción; los filtros opcionales ahora se agregan condicionalmente.
- Se corrigió el estado inicial de `@Version` en productos con UUID asignado:
  usar `0` hacía que Spring Data intentara un `merge` de una entidad nueva y
  provocara un conflicto falso; Hibernate inicializa la versión al persistirla.
- Se corrigieron las pruebas de productos para fijar explícitamente el rol de
  MockMvc y se usó `saveAndFlush` para devolver la versión incrementada en el
  mismo `PUT`.

## Fase 6

- Se corrigió el principal simulado de `UserManagementIT` para asignarle
  explícitamente el rol SUPERADMIN en las solicitudes de MockMvc; el helper JWT
  usado inicialmente no estaba creando esa autoridad en la prueba.

## Extensión demo y productos

- Se corrigió la prueba de carga demo para consultar el producto con su categoría
  cargada explícitamente y evitar acceder a una relación lazy fuera de la sesión.
