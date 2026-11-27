#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
mkdir -p out
sources=()
while IFS= read -r -d '' source; do
    sources+=("$source")
done < <(find src -name '*.java' -print0)
javac --release 21 -encoding UTF-8 -d out "${sources[@]}"
java -cp out ru.edu.pr06.SelfCheck "$@"
