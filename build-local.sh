#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

DEFAULT_JDK="$HOME/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/java/java-runtime-epsilon"

export JAVA_HOME="${SUL_BUILD_JDK:-$DEFAULT_JDK}"
export PATH="$JAVA_HOME/bin:$PATH"

if [[ ! -x "$JAVA_HOME/bin/javac" ]]; then
    echo "ERROR: Build JDK not found: $JAVA_HOME"
    exit 1
fi

echo "=== SulTouchButtons Build ==="
java -version
javac -version

exec ./gradlew --no-daemon "$@"
