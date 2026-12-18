#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
mkdir -p run/capture
if [ ! -f run/options.txt ]; then
    cp tools/film-options.txt run/options.txt
fi
cat > run/capture/sound.conf <<CFG
[general]
drivers=wave
channels=stereo
frequency=48000
sample-type=int16
[wave]
file=$PWD/run/capture/world.wav
CFG
export ALSOFT_CONF="$PWD/run/capture/sound.conf"
export ALSOFT_DRIVERS=wave
for route in "$@"; do
    ./gradlew runClient --project-cache-dir .gradle/film-run "-Pfilm=$route" --console=plain > "run/capture/$route.log" 2>&1
    cp run/capture/world.wav "run/capture/$route.wav"
    grep -E 'RECORD|WALK .*Shot|FINISH' "run/capture/$route.log"
done
