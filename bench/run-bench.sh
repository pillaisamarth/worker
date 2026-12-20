#!/usr/bin/env bash
set -euo pipefail

APP_PID=""
cleanup() {
  echo "Stopping app and deleting test database..."
  [[ -n "$APP_PID" ]] && kill "$APP_PID" 2>/dev/null || true
  docker compose -f compose.bench.yml down -v
}
trap cleanup EXIT

echo "1. Starting Postgres + Prometheus..."
docker compose -f compose.bench.yml up -d --wait

echo "2. Seeding tasks..."
docker compose -f compose.bench.yml exec -T postgres \
  psql -U bench -d benchdb < bench/seed.sql

TOTAL=$(docker compose -f compose.bench.yml exec -T postgres \
  psql -U bench -d benchdb -tAc "SELECT count(*) FROM task WHERE status = 'PENDING';")
echo "Seeded $TOTAL pending tasks."

echo "3. Building and starting Spring Boot (benchmark profile)..."
./mvnw -q package -DskipTests
START_TIME=$(date +%s)
java -jar -Dspring.profiles.active=benchmark target/*.jar &
APP_PID=$!

echo "4. Draining queue... Open http://localhost:9090 to watch live metrics."
while true; do
  REMAINING=$(docker compose -f compose.bench.yml exec -T postgres \
    psql -U bench -d benchdb -tAc "SELECT count(*) FROM task WHERE status = 'PENDING';")
  echo "Remaining pending tasks: $REMAINING"
  if [[ "$REMAINING" -eq 0 ]]; then
    break
  fi
  sleep 2
done

END_TIME=$(date +%s)
ELAPSED=$((END_TIME - START_TIME))
RATE=$((TOTAL / (ELAPSED > 0 ? ELAPSED : 1)))

echo "--------------------------------------"
echo "Drained $TOTAL tasks in ${ELAPSED}s (~${RATE} tasks/sec)"
echo "--------------------------------------"

read -rp "Press Enter to clear the table and destroy the test DB (Prometheus is still up at :9090)..."