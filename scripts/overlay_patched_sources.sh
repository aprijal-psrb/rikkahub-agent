#!/usr/bin/env bash
set -euo pipefail

test -d patched/app || { echo "missing patched/app"; exit 1; }

cd patched
while IFS= read -r f; do
  echo "copy $f"
  cp "$f" "../$f"
done < <(find app -type f -name '*.kt' -print)
cd ..
