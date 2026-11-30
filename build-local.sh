#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

if [[ -n "${SUL_BUILD_JDK:-}" ]]; then
    export JAVA_HOME="$SUL_BUILD_JDK"
fi

if [[ -n "${JAVA_HOME:-}" ]]; then
    export PATH="$JAVA_HOME/bin:$PATH"
fi

echo "=== QMKraft Build ==="
java -version
javac -version

exec ./gradlew --no-daemon "$@"
