#!/usr/bin/env bash
# Serve the ADSA notes on localhost and open them in the browser. Ctrl+C (or kill) stops the server.
# usage: ./start.sh            (port 8765, or the next free one)
#        PORT=9000 ./start.sh
set -euo pipefail

dir="$(cd "$(dirname "$0")" && pwd)"
port="${PORT:-8765}"

# rebuild learn.html so edits in learn/parts show up
python3 "$dir/learn/build.py"

# take the next free port if this one is busy
while python3 -c "import socket,sys; s=socket.socket(); sys.exit(s.connect_ex(('127.0.0.1', $port)) != 0)"; do
  port=$((port + 1))
done

url="http://localhost:$port/learn.html"
python3 -m http.server "$port" --bind 127.0.0.1 --directory "$dir" >/dev/null 2>&1 &
server=$!
trap 'kill "$server" 2>/dev/null; echo; echo "stopped"' EXIT
trap 'exit 0' INT TERM

# wait until it answers, then open the browser
for _ in $(seq 1 50); do
  curl -s -o /dev/null "$url" && break
  sleep 0.1
done
xdg-open "$url" >/dev/null 2>&1 || true

echo "Zero to Exam: $url"
echo "Problem bank: http://localhost:$port/index.html"
echo "Press Ctrl+C to stop (server pid $server)"
wait "$server"
