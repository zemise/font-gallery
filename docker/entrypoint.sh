#!/usr/bin/env bash
set -euo pipefail

java -jar /app/backend.jar &
exec nginx -g 'daemon off;'
