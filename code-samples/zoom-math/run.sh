#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "$0")"
work=$(mktemp -d)
trap 'rm -rf -- "$work"' EXIT
kotlinc ZoomMath.kt ZoomMathChecks.kt -include-runtime -d "$work/zoom-math.jar"
java -jar "$work/zoom-math.jar"
