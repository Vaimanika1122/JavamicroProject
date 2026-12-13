#!/bin/sh
cd "$(dirname "$0")" || exit 1
rm -rf out && mkdir -p out
javac -encoding UTF-8 --release 17 -d out $(find src -name '*.java') || exit 1
exec java -cp "out:lib/h2.jar" com.playverse.App .. "${1:-8080}"
