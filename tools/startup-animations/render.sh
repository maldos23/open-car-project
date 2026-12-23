#!/usr/bin/env bash
# Renders every brand with HyperFrames and installs the videos and their settings thumbnails in the app.
# Needs Node, ffmpeg and Python with Pillow. Usage: ./render.sh [brand...]   (all brands by default)
set -euo pipefail
cd "$(dirname "$0")"
res=../../app/src/main/res
mkdir -p renders "$res/raw" "$res/drawable-nodpi"
brands=("$@")
[ ${#brands[@]} -gt 0 ] || brands=(kia kia_gt_line jeep chevrolet ford toyota nissan suzuki honda)
for b in "${brands[@]}"; do
  npx --yes hyperframes@0.10.63 render . --variables "{\"brand\":\"$b\"}" -o "renders/$b.mp4" --quiet
  cp "renders/$b.mp4" "$res/raw/startup_$b.mp4"
  ffmpeg -v error -y -ss 3.5 -i "renders/$b.mp4" -frames:v 1 -vf "crop=1440:720:240:180,scale=384:-1" "renders/$b.png"
  python3 -c "import sys; from PIL import Image; Image.open(sys.argv[1]).convert('RGB').save(sys.argv[2], quality=85)" \
    "renders/$b.png" "$res/drawable-nodpi/startup_$b.webp"
done
