#!/usr/bin/env bash
set -euo pipefail

# On branches that already contain the patched sources (e.g. v3) there is nothing
# to overlay. Only the patch-carrying branches ship patched/.
if [ ! -d patched/app ]; then
  echo "no patched/ directory on this branch - sources already patched"
  exit 0
fi

cd patched
while IFS= read -r f; do
  echo "copy $f"
  cp "$f" "../$f"
done < <(find app -type f -name '*.kt' -print)
cd ..
