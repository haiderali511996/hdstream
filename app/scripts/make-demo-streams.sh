#!/usr/bin/env bash
# Builds small looping HLS test channels into public/demo/ so the app has
# something to play without any outside stream. Needs ffmpeg.
set -euo pipefail
cd "$(dirname "$0")/.."
OUT=public/demo
FONT=$(fc-match -f '%{file}' 'DejaVu Sans Mono:bold' 2>/dev/null || true)

make() { # id  source-filter  label  tone-hz
  local id=$1 src=$2 label=$3 hz=$4
  mkdir -p "$OUT/$id"
  rm -f "$OUT/$id"/*
  local text="drawtext=text='${label}':fontcolor=white:fontsize=34:x=32:y=h-72:box=1:boxcolor=black@0.55:boxborderw=12"
  local clock="drawtext=text='%{pts\:hms}':fontcolor=white:fontsize=22:x=w-tw-32:y=32:box=1:boxcolor=black@0.55:boxborderw=8"
  if [ -n "$FONT" ]; then text="$text:fontfile=$FONT"; clock="$clock:fontfile=$FONT"; fi
  ffmpeg -hide_banner -loglevel error -y \
    -f lavfi -i "$src" -f lavfi -i "sine=frequency=${hz}:sample_rate=44100" \
    -t 12 -vf "$text,$clock" -c:v libx264 -preset veryfast -b:v 220k -maxrate 260k -bufsize 520k -g 50 \
    -pix_fmt yuv420p -c:a aac -b:a 48k \
    -f hls -hls_time 4 -hls_playlist_type vod \
    -hls_segment_filename "$OUT/$id/seg_%02d.ts" "$OUT/$id/index.m3u8"
  echo "made $id"
}

make bars     "smptehdbars=size=640x360:rate=25"                        "KESTREL 01 / BARS"     440
make pattern  "testsrc2=size=640x360:rate=25"                           "KESTREL 02 / PATTERN"  523
make fractal  "mandelbrot=size=640x360:rate=25"                         "KESTREL 03 / FRACTAL"  330
make life     "life=size=640x360:rate=25:mold=10:ratio=0.1:death_color=#1b1a17:life_color=#ff5a1f" "KESTREL 04 / LIFE" 262
make gradient "gradients=size=640x360:rate=25:speed=0.02"               "KESTREL 05 / GRADIENT" 392
make cells    "cellauto=size=640x360:rate=25:rule=110"                  "KESTREL 06 / CELLS"    294
