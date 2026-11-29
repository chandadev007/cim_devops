#!/usr/bin/env bash
# Run on each WORKER node.
# Usage: ./join-worker.sh <worker-token> <leader-private-ip>
# Get the token on the leader with:  docker swarm join-token worker -q
set -euo pipefail
TOKEN="${1:?Usage: $0 <worker-token> <leader-private-ip>}"
LEADER="${2:?Usage: $0 <worker-token> <leader-private-ip>}"

docker swarm join --token "$TOKEN" "${LEADER}:2377"
