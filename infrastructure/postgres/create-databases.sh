#!/usr/bin/env bash
# Creates the 4 service databases + owner users (prefixed, default "mom_") in your EXISTING Postgres container.
# Safe to re-run.   usage: ./create-databases.sh [container-name]
set -euo pipefail
CONTAINER=${1:-my-postgres}
PGUSER=${PGUSER:-cyprian}
set -a; source "$(dirname "$0")/../../.env"; set +a
P="${DB_PREFIX:-mom_}"

create_db() {  # $1=name (without prefix)  $2=password
  local db="${P}$1_db" usr="${P}$1_user"
  docker exec -i "$CONTAINER" psql -v ON_ERROR_STOP=1 -U "$PGUSER" -d postgres <<SQL
SELECT 'CREATE ROLE $usr LOGIN PASSWORD ''$2''' WHERE NOT EXISTS (SELECT FROM pg_roles WHERE rolname='$usr')\gexec
SELECT 'CREATE DATABASE $db OWNER $usr' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname='$db')\gexec
REVOKE ALL ON DATABASE $db FROM PUBLIC;
SQL
}
create_db catalog      "$CATALOG_DB_PASSWORD"
create_db inventory    "$INVENTORY_DB_PASSWORD"
create_db order        "$ORDER_DB_PASSWORD"
create_db notification "$NOTIFICATION_DB_PASSWORD"
echo "Databases ready (prefix: ${P})."
