#!/usr/bin/env bash
# Rebuild docs/screenshots/<feature>-*.png from a fresh world per feature with the mod loaded.
# Usage: scripts/capture.sh [feature...]   (no argument: every feature)
# Runs the client muted on its own Xvfb display and never on the user's desktop.
set -euo pipefail
cd "$(dirname "$0")/.."

all=(ghosts zombie_golems mythic_villages regional_resources retrogen holdfasts)
if [ "$#" -eq 0 ]; then set -- "${all[@]}"; fi

mkdir -p run/config run/screenshots run/logs docs/screenshots
# Mute every sound category in the repo-local client profile.
touch run/options.txt
sed -i '/^soundCategory_/d' run/options.txt
for category in master music record weather block hostile neutral player ambient voice; do
  echo "soundCategory_${category}:0.0" >> run/options.txt
done

pid=
cleanup() {
  set +e
  trap - EXIT INT TERM
  if [ -n "$pid" ]; then
    kill -- -"$pid" 2>/dev/null
    sleep 1
    kill -9 -- -"$pid" 2>/dev/null
    wait "$pid" 2>/dev/null
  fi
}
trap cleanup EXIT INT TERM

for feature in "$@"; do
  prefix=${feature//_/-}
  rm -rf "run/saves/overworldodds-capture-${feature}"
  rm -f run/screenshots/"${prefix}"-*.png
  # Defaults for every setting, with the captured feature on even when it defaults to off.
  printf '{"%s": {"enabled": true}}' "$feature" > run/config/overworldodds.json
  # Xvfb starts from a random display at :400 or above: plain -a races other sessions for :99,
  # and -d can hand back the desktop's own display.
  setsid env OVERWORLDODDS_CAPTURE="$feature" LIBGL_ALWAYS_SOFTWARE=1 SDL_AUDIODRIVER=dummy ALSOFT_DRIVERS=null \
    timeout --signal=TERM --kill-after=15s 1500s \
    xvfb-run -n "$((400 + RANDOM % 400))" -a -s "-screen 0 1600x900x24" nice ./gradlew --no-daemon --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g :fabric:1.21.1:runCaptureClient --console=plain \
    > "run/capture-${feature}.log" 2>&1 &
  pid=$!
  if ! wait "$pid"; then
    # Long enough to keep the thread dump of a client that stalled while stopping.
    tail -n 2000 "run/capture-${feature}.log" >&2
    exit 1
  fi
  pid=
  if grep -q 'Capture failed' "run/capture-${feature}.log" \
    || ! grep -q "Overworld Odds screenshots captured for ${feature}" "run/capture-${feature}.log"; then
    tail -n 2000 "run/capture-${feature}.log" >&2
    echo "Capture run for ${feature} did not finish" >&2
    exit 1
  fi
  shots=(run/screenshots/"${prefix}"-*.png)
  if [ ! -e "${shots[0]}" ]; then
    echo "No screenshots from ${feature}" >&2
    exit 1
  fi
  rm -f docs/screenshots/"${prefix}"-*.png
  mv "${shots[@]}" docs/screenshots/
  echo "Captured ${feature}: ${shots[*]##*/}"
done

python3 - <<'PY'
from pathlib import Path
from PIL import Image, ImageStat
import sys

failed = False
for path in sorted(Path("docs/screenshots").glob("*.png")):
    image = Image.open(path).convert("RGB")
    stat = ImageStat.Stat(image)
    mean = sum(stat.mean) / 3
    spread = max(stat.stddev)
    print(f"{path.name}: {image.width}x{image.height}, mean brightness {mean:.1f}, spread {spread:.1f}")
    if image.width < 1600 or image.height < 900:
        print(f"Rejected {path.name}: expected at least 1600x900", file=sys.stderr)
        failed = True
    # A frame that failed to render is near-black or one flat colour.
    if mean < 20 or spread < 20:
        print(f"Rejected {path.name}: black or blank capture", file=sys.stderr)
        failed = True
sys.exit(1 if failed else 0)
PY
