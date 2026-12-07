#!/usr/bin/env bash
# 24-hour API crash test for the Garden Simulator.
# Put this file in the project folder (next to pom.xml and garden-config.json).
#   ./run-api.sh          fast test: 24 days of 5 seconds (about 2 minutes)
#   ./run-api.sh full     real test: 24 days of 1 hour (24 hours)
#   ./run-api.sh 1000 24  your own day length in ms and number of days
set -e
cd "$(dirname "$0")"
if [ -x ./mvnw ]; then
  ./mvnw -q compile
elif command -v mvn >/dev/null; then
  mvn -q compile
fi
if [ ! -d target/classes ]; then
  echo "target/classes not found. In IntelliJ choose Build > Build Project, then run this again."
  exit 1
fi
if command -v caffeinate >/dev/null; then
  # macOS: keep the computer awake for the whole run
  caffeinate -i java -cp target/classes com.gardensimulator.gardensimulator.QuickApiTest "$@"
else
  java -cp target/classes com.gardensimulator.gardensimulator.QuickApiTest "$@"
fi
