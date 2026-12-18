#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
for mc in 1.21.1 26.1 1.21.11 1.21.6 1.21.4 1.21 1.21.2 1.21.3 1.21.5 1.21.7 1.21.8 1.21.9 1.21.10 26.1.1 26.1.2; do
    ./gradlew clean build -Pmc="$mc" --project-cache-dir ".gradle/release-$mc" --console=plain
done
