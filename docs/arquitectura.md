# Arquitectura

## Backend: capas dentro de cada módulo
    com.tuusuario.inventario/
    ├── auth/  inventory/  purchasing/  payroll/
    │   ├── web/          controladores
    │   ├── dto/          request y response (record)
    │   ├── service/      reglas y transacciones
    │   ├── repository/   Spring Data JPA
    │   └── domain/       entidades JPA
    └── shared/           errores, seguridad, configuración

Flujo: `web → service → repository → base de datos`

| Capa | Hace | No hace |
|---|---|---|
| web | HTTP, `@Valid`, códigos de estado | Reglas de negocio, acceder a repositorios |
| service | Reglas, `@Transactional`, mapeo a DTO | Conocer HTTP |
| repository | Consultas | Reglas de negocio |
| domain | Estado y restricciones de la entidad | Salir por la API |

Entre módulos: un service usa el service de otro módulo, nunca su repository.
Ejemplo: `PurchaseService` pide a `ProductService` aumentar el stock, dentro de la
misma transacción.

## Frontend: por funcionalidad
    src/app/
    ├── core/             auth, interceptor, guards, layout (una sola instancia)
    ├── shared/           componentes y pipes reutilizables sin lógica de negocio
    └── features/
        ├── login/
        ├── products/
        │   ├── pages/         componentes con ruta
        │   ├── components/    tabla, filtros, formulario
        │   ├── data-access/   servicio HTTP y estado
        │   ├── models/        interfaces
        │   └── products.routes.ts
        ├── purchases/
        └── payroll/

Dependencias: `features → core, shared`. Una feature no importa de otra; lo común
sube a shared. Cada feature se carga con lazy loading.
Crear solo las carpetas que tengan archivos.
