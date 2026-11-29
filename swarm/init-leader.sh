#!/usr/bin/env bash
# Run on the Swarm LEADER (manager) node.
# Usage: ./init-leader.sh <leader-private-ip>      e.g. ./init-leader.sh 10.0.0.110
set -euo pipefail
ADVERTISE_ADDR="${1:?Usage: $0 <leader-private-ip>}"

if docker info --format '{{.Swarm.LocalNodeState}}' | grep -q active; then
  echo "This node is already part of a swarm."
else
  docker swarm init --advertise-addr "$ADVERTISE_ADDR"
fi

echo
echo "== Command for WORKER nodes =="
docker swarm join-token worker
echo "== Command for extra MANAGER nodes =="
docker swarm join-token manager
