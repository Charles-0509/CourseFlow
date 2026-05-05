#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
BACKEND="$ROOT/backend"
FRONTEND="$ROOT/frontend"
LOG_DIR="$ROOT/logs"
mkdir -p "$LOG_DIR"

DB_HOST="${DB_HOST:-127.0.0.1}"
DB_PORT="${DB_PORT:-3306}"
DB_USER="${DB_USER:-codex}"
DB_PASSWORD="${DB_PASSWORD:-Codex}"
MYSQL_INIT_COMMAND="${MYSQL_INIT_COMMAND:-SET ROLE ALL}"
SKIP_CREATE_DATABASE="${SKIP_CREATE_DATABASE:-false}"
BACKEND_PORT="${BACKEND_PORT:-8080}"
FRONTEND_PORT="${FRONTEND_PORT:-5173}"
SKIP_BUILD="${SKIP_BUILD:-false}"
RESET_DB="${RESET_DB:-false}"

need_cmd() {
  if ! command -v "$1" >/dev/null 2>&1; then
    echo "Missing command: $1" >&2
    exit 1
  fi
}

need_cmd mysql
need_cmd java

database_exists() {
  local result
  result="$(mysql --default-character-set=utf8mb4 -h"$DB_HOST" -P"$DB_PORT" -u"$DB_USER" -p"$DB_PASSWORD" --init-command="$MYSQL_INIT_COMMAND" -N -B \
    -e "SELECT SCHEMA_NAME FROM INFORMATION_SCHEMA.SCHEMATA WHERE SCHEMA_NAME='course_selection';" 2>/dev/null || true)"
  [[ "$result" == "course_selection" ]]
}

initialize_database() {
  echo "Initializing MySQL database ..."
  if [[ "$SKIP_CREATE_DATABASE" != "true" ]]; then
    mysql --default-character-set=utf8mb4 -h"$DB_HOST" -P"$DB_PORT" -u"$DB_USER" -p"$DB_PASSWORD" --init-command="$MYSQL_INIT_COMMAND" \
      -e "CREATE DATABASE IF NOT EXISTS course_selection DEFAULT CHARACTER SET utf8mb4 DEFAULT COLLATE utf8mb4_0900_ai_ci"
  fi
  mysql --default-character-set=utf8mb4 -h"$DB_HOST" -P"$DB_PORT" -u"$DB_USER" -p"$DB_PASSWORD" --init-command="$MYSQL_INIT_COMMAND" < "$ROOT/database/schema.sql"
  mysql --default-character-set=utf8mb4 -h"$DB_HOST" -P"$DB_PORT" -u"$DB_USER" -p"$DB_PASSWORD" --init-command="$MYSQL_INIT_COMMAND" < "$ROOT/database/seed.sql"
}

if [[ "$RESET_DB" == "true" ]]; then
  echo "RESET_DB=true. Reinitializing course_selection ..."
  initialize_database
elif database_exists; then
  echo "Database course_selection already exists. Keeping existing data."
else
  echo "Database course_selection not found."
  initialize_database
fi

if [[ "$SKIP_BUILD" != "true" ]]; then
  need_cmd mvn
  need_cmd npm
  echo "Building backend ..."
  (cd "$BACKEND" && mvn -q -DskipTests package)
  echo "Building frontend ..."
  (cd "$FRONTEND" && npm install && npm run build)
fi

JAR="$(ls "$BACKEND"/target/student-course-selection-*.jar | head -n 1)"
if [[ ! -f "$JAR" ]]; then
  echo "Backend jar not found. Build first or set SKIP_BUILD=false." >&2
  exit 1
fi

if [[ -f "$LOG_DIR/backend.pid" ]]; then
  kill "$(cat "$LOG_DIR/backend.pid")" >/dev/null 2>&1 || true
fi
if [[ -f "$LOG_DIR/frontend.pid" ]]; then
  kill "$(cat "$LOG_DIR/frontend.pid")" >/dev/null 2>&1 || true
fi

echo "Starting backend ..."
SERVER_PORT="$BACKEND_PORT" \
DB_URL="jdbc:mysql://${DB_HOST}:${DB_PORT}/course_selection?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useSSL=false" \
DB_USERNAME="$DB_USER" \
DB_PASSWORD="$DB_PASSWORD" \
nohup java -jar "$JAR" > "$LOG_DIR/backend.log" 2>&1 &
echo $! > "$LOG_DIR/backend.pid"

need_cmd npm
echo "Starting frontend preview ..."
(cd "$FRONTEND" && nohup npm run preview -- --host 0.0.0.0 --port "$FRONTEND_PORT" > "$LOG_DIR/frontend.log" 2>&1 & echo $! > "$LOG_DIR/frontend.pid")

echo "Backend:  http://0.0.0.0:${BACKEND_PORT}"
echo "Frontend: http://0.0.0.0:${FRONTEND_PORT}"
echo "Logs:     $LOG_DIR"
echo "Demo accounts: admin/admin123, 202400101001/Sztu@101001, 00001/Sztu@000001"
