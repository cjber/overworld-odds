#!/usr/bin/env bash
# Boots a built Fabric jar on a real dedicated server, so a client-only class reference fails here
# instead of only when a player starts a server.
set -euo pipefail
cd "$(dirname "$0")/.."
jar=${1:?usage: scripts/server-smoke.sh <mod jar> <minecraft version>}
minecraft=${2:?usage: scripts/server-smoke.sh <mod jar> <minecraft version>}
[ -f "$jar" ] || { echo "Mod jar not found: $jar" >&2; exit 1; }
loader=$(sed -n 's/^fabric_loader_version=//p' gradle.properties)
api=$(sed -n 's/^fabric_api_version=//p' "versions/$minecraft/gradle.properties")
parent=${SERVER_SMOKE_DIR:-build/server-smoke}
mkdir -p "$parent"
dir=$(mktemp -d "$parent/run.XXXXXX")
echo "Server smoke directory: $dir"
mkdir -p "$dir/mods"
cp "$jar" "$dir/mods/overworld-odds.jar"
curl -fsSL -o "$dir/mods/fabric-api.jar" \
  "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/$api/fabric-api-$api.jar"
curl -fsSL -o "$dir/server.jar" \
  "https://meta.fabricmc.net/v2/versions/loader/$minecraft/$loader/1.1.2/server/jar"
echo "eula=true" > "$dir/eula.txt"
printf 'online-mode=false\nserver-ip=127.0.0.1\nserver-port=0\nlevel-seed=overworldodds\nspawn-protection=0\n' > "$dir/server.properties"
mkfifo "$dir/console"
exec 3<>"$dir/console"
(cd "$dir" && exec "${JAVA:-java}" -Xmx2G -jar server.jar nogui) <&3 > "$dir/server.log" 2>&1 &
pid=$!
server_reaped=0
server_survived=0
kill_bounded() {
  local sig=$1 ticks=$2
  kill "-$sig" "$pid" 2>/dev/null || true
  local deadline=$((SECONDS + ticks))
  while kill -0 "$pid" 2>/dev/null && (( SECONDS < deadline )); do
    sleep 1
  done
}
stop_server() {
  set +e
  kill_bounded TERM 10
  if kill -0 "$pid" 2>/dev/null; then
    kill_bounded KILL 5
  fi
  if kill -0 "$pid" 2>/dev/null; then
    echo "The dedicated server PID $pid did not exit after KILL." >&2
    server_survived=1
    return 1
  fi
  wait "$pid" 2>/dev/null || true
  server_reaped=1
  return 0
}
cleanup() {
  set +e
  trap '' INT TERM
  trap - EXIT
  if [[ -n ${pid:-} && $server_reaped -eq 0 && $server_survived -eq 0 ]]; then
    stop_server || true
  fi
  exec 3>&- 2>/dev/null || true
}
trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

deadline=$((SECONDS + 600))
until grep -q 'Done (' "$dir/server.log"; do
  if ! kill -0 "$pid" 2>/dev/null || [ "$SECONDS" -ge "$deadline" ]; then
    tail -n 120 "$dir/server.log"
    echo "The dedicated server did not finish starting." >&2
    exit 1
  fi
  sleep 2
done
if ! grep -q 'overworldodds ' "$dir/server.log"; then
  tail -n 120 "$dir/server.log"
  echo "The dedicated server did not load Overworld Odds." >&2
  exit 1
fi
echo stop >&3
stop_deadline=$((SECONDS + 120))
while kill -0 "$pid" 2>/dev/null && (( SECONDS < stop_deadline )); do
  sleep 1
done
status=0
if kill -0 "$pid" 2>/dev/null; then
  if ! stop_server; then
    tail -n 120 "$dir/server.log"
    exit 1
  fi
  status=1
else
  wait "$pid" || status=$?
  server_reaped=1
fi
exec 3>&-
trap - EXIT INT TERM
if [ "$status" -ne 0 ]; then
  tail -n 120 "$dir/server.log"
  echo "The dedicated server exited or stopped with status $status." >&2
  exit 1
fi
if [[ "$minecraft" == 1.21.1 ]] && grep -F -e 'No data fixer registered for overworldodds:' \
    -e 'No data fixer registered for zombie_golem' "$dir/server.log"; then
  echo "Overworld Odds requested a vanilla data fixer for a custom entity." >&2
  exit 1
fi
echo "The dedicated server loaded Overworld Odds and stopped cleanly."
