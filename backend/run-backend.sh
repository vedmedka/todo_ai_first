#!/bin/sh

set -eu

echo "Starting backend baseline on :${PORT:-8080} with AI_PROVIDER=${AI_PROVIDER:-mock}"
exec python /app/backend_server.py
