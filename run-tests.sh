#!/bin/sh
# Compile and run the JUnit 5 tests. Requires JDK 21 or newer in JAVA_HOME.
# GUITest.java is entirely commented out and is not compiled.
set -eu
root=$(CDPATH= cd -- "$(dirname "$0")" && pwd)
if [ -z "${JAVA_HOME:-}" ]; then
  echo 'Set JAVA_HOME to a JDK 21 or newer.' >&2
  exit 1
fi
javac=$JAVA_HOME/bin/javac
java=$JAVA_HOME/bin/java
jar=$root/.junit/junit-platform-console-standalone-1.11.4.jar
mkdir -p "$root/.junit"
if [ ! -f "$jar" ]; then
  curl -fsSL -o "$jar" 'https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar'
fi
rm -rf "$root/out"
mkdir -p "$root/out/main" "$root/out/test"
find "$root/src" -name '*.java' > "$root/out/sources.txt"
"$javac" --release 21 -encoding UTF-8 -d "$root/out/main" @"$root/out/sources.txt"
find "$root/Test" -name '*.java' ! -name 'GUITest.java' > "$root/out/tests.txt"
"$javac" --release 21 -encoding UTF-8 -cp "$root/out/main:$jar" -d "$root/out/test" @"$root/out/tests.txt"
cd "$root"
"$java" -jar "$jar" -cp "$root/out/main:$root/out/test" --scan-class-path "$root/out/test"
