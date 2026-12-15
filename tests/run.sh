#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
python3 tests/verify_data.py "$work/fixture.tsv"
javac -encoding UTF-8 --release 17 -d "$work" app/src/main/java/de/waldnavigator/deister/RouteEngine.java tests/RouteEngineTest.java
java -cp "$work" de.waldnavigator.deister.RouteEngineTest "$work/fixture.tsv"
