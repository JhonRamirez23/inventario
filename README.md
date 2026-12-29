# Sistema Inventarios

MVP de inventario y nómina. La funcionalidad principal será la recepción de compras
con actualización transaccional del inventario.

## Arranque

Requisitos: Java 21, Docker con Compose, Node.js/npm y Bash.

```bash
bash start.sh
```

El script levanta PostgreSQL 17, espera su healthcheck, inicia el backend para que
Flyway aplique las migraciones y finalmente inicia Angular.

Servicios locales:

- Backend: `http://localhost:8081`
- Healthcheck: `http://localhost:8081/api/health`
- Frontend: `http://localhost:4200`

La configuración local puede copiarse desde `.env.example`. No subir `.env` al
repositorio. `start.sh` usa `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` y
`POSTGRES_PORT` también para configurar la conexión del backend.
