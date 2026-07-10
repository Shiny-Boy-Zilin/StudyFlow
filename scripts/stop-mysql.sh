#!/bin/sh
set -eu

HOME_DIR="${HOME:-/Users/shiny-boy-zilin}"
MYSQL_HOME="$HOME_DIR/.local/tools/mysql-8.0.46-macos15-arm64"

"$MYSQL_HOME/bin/mysqladmin" --protocol=tcp -h 127.0.0.1 -P 3306 -u root shutdown
echo "Stopped MySQL"
