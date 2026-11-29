#!/usr/bin/env bash
# Manual deploy / rollback on the Swarm LEADER (Jenkins normally does this).
# Usage: ./deploy.sh <image-tag> [stack-name] [port] [replicas]
#   ./deploy.sh 42-a1b2c3d                 -> production stack "cim" on 8091
#   ./deploy.sh develop-17 cim-staging 8092 1
set -euo pipefail
export IMAGE_NAME="${IMAGE_NAME:-ghcr.io/chandadev007/cim-backend}"
export IMAGE_TAG="${1:?Usage: $0 <image-tag> [stack] [port] [replicas]}"
STACK="${2:-cim}"
export PUBLISHED_PORT="${3:-8091}"
export REPLICAS="${4:-2}"

cd "$(dirname "$0")/.."
docker stack deploy --with-registry-auth -c docker-stack.yml "$STACK"
docker stack services "$STACK"
echo "Rollback the service if needed:  docker service rollback ${STACK}_cim-backend"
