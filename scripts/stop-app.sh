#!/bin/sh
set -eu

PID="$(lsof -ti tcp:8080 || true)"
if [ -z "$PID" ]; then
  echo "StudyFlow is not running on port 8080"
  exit 0
fi

kill "$PID"
echo "Stopped StudyFlow process $PID"
