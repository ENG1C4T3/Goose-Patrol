#!/usr/bin/env bash
set -euo pipefail

# Artifact source and website output directories
src=${1:-artifacts}
out=${2:-build/site}

# Create a clean website output directory
mkdir -p "$(dirname "$out")"
mkdir "$out"
cp -R website/. "$out/"

# Copy a report after verifying its entry file
copy_report() {
  test -s "$1/$3" || {
    echo "Missing report: $1/$3" >&2
    exit 1
  }

  mkdir -p "$out/$2"
  cp -R "$1/." "$out/$2/"
}

# Testing and documentation reports
tests="$src/test-reports"
style="$src/checkstyle-reports"

copy_report "$tests/tests/test" testing/assessment2/junit index.html
copy_report "$tests/cucumber" testing/assessment2/cucumber index.html
copy_report "$tests/jacoco/test/html" testing/assessment2/jacoco index.html
copy_report "$src/javadoc" javadocs/assessment2 index.html

# Checkstyle reports
for module in core lwjgl3; do
  copy_report "$style/$module/build/reports/checkstyle" \
    "checkstyle/assessment2/$module" main.html
done

test -s "$out/checkstyle/assessment2/core/test.html"

# Game downloads
downloads="$out/downloads/assessment2"
mkdir -p "$downloads"

cp "$src/game-jar/GoosePatrol-1.0.0.jar" "$downloads/"

for platform in winX64 linuxX64 macM1 macX64; do
  cp "$src/game-$platform/GoosePatrol-$platform.zip" "$downloads/"
done
