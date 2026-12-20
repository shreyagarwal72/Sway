#!/usr/bin/env bash
# Usage: scripts/check-pro-boundary.sh <pro-source-dir>
# Fails if a Pro source tree contains a file listed in zenith-derived.txt (same file name)
# or mentions Zenith-derived types by name. A basic guard, not a legal check.
set -euo pipefail
root="$(cd "$(dirname "$0")/.." && pwd)"
pro="${1:-$root/pro}"
[ -d "$pro" ] || { echo "No Pro directory at $pro, nothing to check."; exit 0; }
bad=0
while IFS= read -r line; do
  case "$line" in ''|\#*) continue;; esac
  name="$(basename "$line")"
  if find "$pro" -name "$name" | grep -q .; then
    echo "FAIL: $name is Zenith-derived and must not be in Pro"; bad=1
  fi
done < "$root/zenith-derived.txt"
if grep -rEn "swayArcBounds|scaledStiffness|object PetalSpring" "$pro" >/dev/null 2>&1; then
  echo "FAIL: Pro sources reference or copy Zenith-derived symbols"; bad=1
fi
[ "$bad" -eq 0 ] && echo "OK: no Zenith-derived files found in $pro"
exit "$bad"
