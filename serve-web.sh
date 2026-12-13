#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
WEB_DIR="$SCRIPT_DIR/web"
REQUESTED_PORT="${1:-8080}"

if ! command -v python3 >/dev/null 2>&1; then
  echo "Error: python3 is required to run the local web server." >&2
  exit 1
fi

PORT="$(python3 - "$REQUESTED_PORT" <<'PY'
import socket, sys
start = int(sys.argv[1])
for port in range(start, start + 20):
    with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
        if s.connect_ex(("127.0.0.1", port)) != 0:
            print(port)
            sys.exit(0)
print(start)
PY
)"

LAN_IP="$(python3 - <<'PY'
import socket, subprocess
ip = ""
try:
    with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as s:
        s.connect(("10.255.255.255", 1))
        ip = s.getsockname()[0]
except Exception:
    pass
if not ip or ip.startswith("127."):
    try:
        out = subprocess.check_output(["hostname", "-I"], text=True).strip().split()
        ip = next((x for x in out if "." in x and not x.startswith("127.")), "")
    except Exception:
        ip = ""
print(ip)
PY
)"

echo "=========================================="
echo " StudySprint Web Server (Low RAM)"
echo "=========================================="
echo " Open on this computer:"
echo "   http://localhost:${PORT}"
if [ -n "$LAN_IP" ]; then
  echo ""
  echo " Open on your iPhone (same Wi-Fi):"
  echo "   http://${LAN_IP}:${PORT}"
  echo ""
  echo " iPhone tip: Open in Safari -> Share -> Add to Home Screen"
fi
echo ""
echo " Press Ctrl+C to stop."
echo "=========================================="

exec python3 -m http.server "$PORT" --bind 0.0.0.0 --directory "$WEB_DIR"
