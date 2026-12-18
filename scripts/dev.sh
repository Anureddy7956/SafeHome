#!/usr/bin/env bash
# Starts Jetty + a Cloudflare tunnel together, prints the public URL,
# and stops both on Ctrl+C. Called by `make dev`.
set -u

PORT="${PORT:-9090}"
CONTEXT="${CONTEXT:-/safehome}"
LOG_DIR="${LOG_DIR:-target/dev-logs}"
TUNNEL_TOKEN="${TUNNEL_TOKEN:-}"
LOCAL_URL="http://localhost:${PORT}"
APP_LOG="${LOG_DIR}/app.log"
TUNNEL_LOG="${LOG_DIR}/tunnel.log"

mkdir -p "$LOG_DIR"
: > "$APP_LOG"; : > "$TUNNEL_LOG"

APP_PID=""; TUNNEL_PID=""
cleanup() {
  trap - INT TERM EXIT
  echo
  echo "Stopping SafeHome and the tunnel..."
  for pid in $TUNNEL_PID $APP_PID; do
    # kill the whole process group (mvn spawns a java child)
    kill -- -"$pid" 2>/dev/null || kill "$pid" 2>/dev/null
  done
  wait 2>/dev/null
  echo "Stopped."
}
trap cleanup INT TERM EXIT

# 1) Start the app (own process group so we can kill mvn + java together)
echo "Starting SafeHome on ${LOCAL_URL}${CONTEXT} ..."
setsid mvn -q -Djetty.http.port="$PORT" jetty:run >"$APP_LOG" 2>&1 &
APP_PID=$!

# Wait for the app to answer (first run downloads dependencies, so allow time)
for i in $(seq 1 180); do
  if curl -s -o /dev/null "${LOCAL_URL}${CONTEXT}/"; then break; fi
  if ! kill -0 "$APP_PID" 2>/dev/null; then
    echo "ERROR: the app failed to start. Last lines of $APP_LOG:"; tail -n 30 "$APP_LOG"; exit 1
  fi
  sleep 1
done
echo "App is up."

# 2) Start the tunnel
echo "Starting Cloudflare tunnel ..."
if [ -z "$TUNNEL_TOKEN" ]; then
  setsid cloudflared tunnel --no-autoupdate --url "$LOCAL_URL" >"$TUNNEL_LOG" 2>&1 &
else
  setsid cloudflared tunnel --no-autoupdate run --token "$TUNNEL_TOKEN" >"$TUNNEL_LOG" 2>&1 &
fi
TUNNEL_PID=$!

PUBLIC_URL=""
if [ -z "$TUNNEL_TOKEN" ]; then
  for i in $(seq 1 60); do
    PUBLIC_URL=$(grep -oE 'https://[a-z0-9-]+\.trycloudflare\.com' "$TUNNEL_LOG" | head -n1)
    [ -n "$PUBLIC_URL" ] && break
    if ! kill -0 "$TUNNEL_PID" 2>/dev/null; then
      echo "ERROR: cloudflared exited. Last lines of $TUNNEL_LOG:"; tail -n 30 "$TUNNEL_LOG"; exit 1
    fi
    sleep 1
  done
fi

LAN_IP=$(hostname -I 2>/dev/null | awk '{print $1}')

echo
echo "=================================================================="
echo "  SafeHome is running"
echo "  Local:     ${LOCAL_URL}${CONTEXT}"
[ -n "$LAN_IP" ] && echo "  Same Wi-Fi: http://${LAN_IP}:${PORT}${CONTEXT}"
if [ -n "$PUBLIC_URL" ]; then
  echo "  Public:    ${PUBLIC_URL}${CONTEXT}   <- open on any device"
elif [ -n "$TUNNEL_TOKEN" ]; then
  echo "  Public:    your named tunnel's hostname + ${CONTEXT}"
else
  echo "  Public:    (URL not detected yet - see $TUNNEL_LOG)"
fi
echo "  Logs:      $APP_LOG , $TUNNEL_LOG"
echo "  Press Ctrl+C to stop both."
echo "=================================================================="
echo

# 3) Stream the app log; exit if either process dies
tail -n 0 -f "$APP_LOG" &
TAIL_PID=$!
while kill -0 "$APP_PID" 2>/dev/null && kill -0 "$TUNNEL_PID" 2>/dev/null; do
  sleep 2
done
kill "$TAIL_PID" 2>/dev/null
echo "A process exited - see logs in $LOG_DIR"
