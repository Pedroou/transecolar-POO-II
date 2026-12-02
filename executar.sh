#!/usr/bin/env bash
# Compila e executa o TransEscolar no Linux/macOS (requer JDK 17+)
set -euo pipefail
cd "$(dirname "$0")"

mkdir -p out
find src -name '*.java' -print0 | xargs -0 javac -encoding UTF-8 -d out -cp lib/h2-2.2.224.jar
exec java -Dfile.encoding=UTF-8 -cp "out:lib/h2-2.2.224.jar" main.Main
