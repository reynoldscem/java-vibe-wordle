#!/usr/bin/env bash
# Rebuild the Wordle app and (re)start it inside the java_vibe container.
# Usage:  bash wordle-web/dev.sh
set -e

echo "==> building"
docker exec -w /work/wordle-web java_vibe mvn -q -B clean package -DskipTests

echo "==> restarting"
docker exec java_vibe pkill -f 'wordle-web-.*\.jar' 2>/dev/null || true
docker exec -d java_vibe sh -c 'cd /work/wordle-web && java -jar target/wordle-web-0.1.0.jar > /tmp/app.log 2>&1'

for i in $(seq 1 30); do
  if docker exec java_vibe grep -q "Started WordleApplication" /tmp/app.log 2>/dev/null; then
    echo "==> up: http://localhost:8088"; exit 0
  fi
  sleep 1
done
echo "==> did not start in time; check: docker exec java_vibe tail -40 /tmp/app.log"
exit 1
