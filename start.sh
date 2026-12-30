#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BACKEND_PID=""
FRONTEND_PID=""

cleanup() {
  if [[ -n "${FRONTEND_PID}" ]]; then kill "${FRONTEND_PID}" 2>/dev/null || true; fi
  if [[ -n "${BACKEND_PID}" ]]; then kill "${BACKEND_PID}" 2>/dev/null || true; fi
}
trap cleanup EXIT INT TERM

cd "${ROOT_DIR}"

compose_env() {
  local key="$1"
  docker compose config --environment |
    awk -F= -v key="${key}" '$1 == key { sub(/^[^=]*=/, ""); print; exit }'
}

POSTGRES_DB="$(compose_env POSTGRES_DB)"
POSTGRES_USER="$(compose_env POSTGRES_USER)"
POSTGRES_PASSWORD="$(compose_env POSTGRES_PASSWORD)"
POSTGRES_PORT="$(compose_env POSTGRES_PORT)"

: "${POSTGRES_DB:=inventario}"
: "${POSTGRES_USER:=inventario}"
: "${POSTGRES_PASSWORD:=inventario}"
: "${POSTGRES_PORT:=5432}"

export DB_URL="jdbc:postgresql://127.0.0.1:${POSTGRES_PORT:-55432}/${POSTGRES_DB:-inventario}"
export DB_USERNAME="${POSTGRES_USER:-inventario}"
export DB_PASSWORD="${POSTGRES_PASSWORD:-inventario}"
export SPRING_DATASOURCE_URL="${DB_URL}"
export SPRING_DATASOURCE_USERNAME="${DB_USERNAME}"
export SPRING_DATASOURCE_PASSWORD="${DB_PASSWORD}"
export SPRING_PROFILES_ACTIVE="${SPRING_PROFILES_ACTIVE:-demo}"

docker compose up -d db

DB_CONTAINER_ID="$(docker compose ps -q db)"
if [[ -z "${DB_CONTAINER_ID}" ]]; then
  echo "No se pudo obtener el contenedor de PostgreSQL." >&2
  docker compose logs db >&2
  exit 1
fi

for attempt in {1..60}; do
  health_status="$(docker inspect --format '{{if .State.Health}}{{.State.Health.Status}}{{else}}no-healthcheck{{end}}' "${DB_CONTAINER_ID}" 2>/dev/null || true)"
  if [[ "${health_status}" == "healthy" ]]; then break; fi
  if [[ "${health_status}" == "unhealthy" ]]; then
    echo "PostgreSQL quedó en estado unhealthy." >&2
    docker compose logs db >&2
    exit 1
  fi
  if [[ "${attempt}" -eq 60 ]]; then
    echo "PostgreSQL no alcanzó el estado saludable en 120 segundos (estado: ${health_status})." >&2
    docker compose logs db >&2
    exit 1
  fi
  sleep 2
done

cd "${ROOT_DIR}/backend"

echo "Iniciando backend Java - Spring Boot"
./mvnw spring-boot:run > "${ROOT_DIR}/backend.log" 2>&1 &
BACKEND_PID=$!

echo "Backend ejecutándose en segundo plano"
echo "Esperando a que el backend esté disponible..."

for attempt in {1..60}; do
  health_response="$(curl --silent --show-error --max-time 1 --write-out $'\n%{http_code}' http://127.0.0.1:8081/api/health 2>/dev/null || true)"
  http_status="${health_response##*$'\n'}"
  health_body="${health_response%$'\n'*}"
  if [[ "${http_status}" == "200" && "${health_body//[[:space:]]/}" == '{"status":"UP"}' ]]; then break; fi
  if ! kill -0 "${BACKEND_PID}" 2>/dev/null; then
    echo "El backend terminó antes de estar saludable." >&2
    tail -n 80 "${ROOT_DIR}/backend.log" >&2
    exit 1
  fi
  if [[ "${attempt}" -eq 60 ]]; then
    echo "El backend no alcanzó el estado saludable en 120 segundos (HTTP ${http_status:-sin respuesta})." >&2
    tail -n 80 "${ROOT_DIR}/backend.log" >&2
    exit 1
  fi
  sleep 1
done

echo "Backend Java iniciando correctamente."
echo "API disponible en http://localhost:8081"

cd "${ROOT_DIR}/frontend"

if [[ ! -d "node_modules" ]]; then
  echo "Dependencias no encontradas. Instalando dependencias del frontend..."
  npm ci
else
  echo "Las dependencias ya están instaladas."
fi

echo "Iniciando frontend Angular..."
npm start -- --host 0.0.0.0
