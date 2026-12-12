#!/usr/bin/env bash
# Builds container images with Jib into your local Docker daemon: mom/<service>:<version> and :latest.
# usage: ./infrastructure/build-images.sh [service ...]     (default: all business services)
#        add INFRA=1 to include discovery-server, config-server, api-gateway
set -euo pipefail
cd "$(dirname "$0")/.."
SERVICES=("$@")
if [ ${#SERVICES[@]} -eq 0 ]; then
  SERVICES=(product-catalog-service inventory-service order-service notification-service)
  [ "${INFRA:-0}" = "1" ] && SERVICES+=(discovery-server config-server api-gateway)
fi
mvn -q -pl common-web -am install -DskipTests          # shared lib must be in the local repo for per-service builds
for svc in "${SERVICES[@]}"; do
  echo "==> $svc"
  mvn -q -Pinfra -pl "$svc" package jib:dockerBuild -DskipTests
done
docker images --format '{{.Repository}}:{{.Tag}}' | grep '^mom/' || true
