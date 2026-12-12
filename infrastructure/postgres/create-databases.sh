#!/usr/bin/env bash
# Creates the 4 service databases + owner users inside your EXISTING Postgres container. Safe to re-run.
# usage: ./create-databases.sh <postgres-container-name>     (find it with: docker ps)
set -euo pipefail
CONTAINER=${1:?postgres container name required}
PGUSER=${PGUSER:-postgres}
set -a; source "$(dirname "$0")/../../.env"; set +a

create_db() {  # $1=database  $2=user  $3=password
  docker exec -i "$CONTAINER" psql -v ON_ERROR_STOP=1 -U "$PGUSER" <<SQL
SELECT 'CREATE ROLE $2 LOGIN PASSWORD ''$3''' WHERE NOT EXISTS (SELECT FROM pg_roles WHERE rolname='$2')\gexec
SELECT 'CREATE DATABASE $1 OWNER $2' WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname='$1')\gexec
REVOKE ALL ON DATABASE $1 FROM PUBLIC;
SQL
}
create_db catalog_db      catalog_user      "$CATALOG_DB_PASSWORD"
create_db inventory_db    inventory_user    "$INVENTORY_DB_PASSWORD"
create_db order_db        order_user        "$ORDER_DB_PASSWORD"
create_db notification_db notification_user "$NOTIFICATION_DB_PASSWORD"
echo "Databases ready."
