#!/bin/sh
set -eu
: "${MONGODB_URI:?Configure MONGODB_URI}"
port="${PORT:-8080}"
case "$port" in *[!0-9]*|'') echo "PORT inválida" >&2; exit 1;; esac
sed -i "s/port=\"8080\"/port=\"$port\"/" "$CATALINA_HOME/conf/server.xml"
exec catalina.sh run
