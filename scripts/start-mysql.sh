#!/bin/sh
set -eu

HOME_DIR="${HOME:-/Users/shiny-boy-zilin}"
MYSQL_HOME="$HOME_DIR/.local/tools/mysql-8.0.46-macos15-arm64"
MYSQL_DATA="$HOME_DIR/.local/mysql-data"
MYSQL_RUN="$HOME_DIR/.local/mysql-run"
MYSQL_LOGS="$HOME_DIR/.local/mysql-logs"

mkdir -p "$MYSQL_DATA" "$MYSQL_RUN" "$MYSQL_LOGS"

if "$MYSQL_HOME/bin/mysqladmin" --protocol=tcp -h 127.0.0.1 -P 3306 -u root ping >/dev/null 2>&1; then
  echo "MySQL is already running on 127.0.0.1:3306"
  exit 0
fi

nohup "$MYSQL_HOME/bin/mysqld" \
  --basedir="$MYSQL_HOME" \
  --datadir="$MYSQL_DATA" \
  --port=3306 \
  --bind-address=127.0.0.1 \
  --socket="$MYSQL_RUN/mysql.sock" \
  --pid-file="$MYSQL_RUN/mysql.pid" \
  > "$MYSQL_LOGS/mysql.log" 2>&1 &

echo "Started MySQL. Log: $MYSQL_LOGS/mysql.log"
