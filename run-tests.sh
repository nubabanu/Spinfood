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
  tmp_jar="$jar.tmp.$$"
  trap 'rm -f "$tmp_jar"' EXIT
  trap 'rm -f "$tmp_jar"; exit 130' INT
  trap 'rm -f "$tmp_jar"; exit 143' TERM
  trap 'rm -f "$tmp_jar"; exit 129' HUP
  curl -fsSL -o "$tmp_jar" 'https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar'
  mv -f "$tmp_jar" "$jar"
  trap - EXIT HUP INT TERM
fi
cd "$root"
rm -rf out
mkdir -p out/main out/test
find src -name '*.java' -print | sed 's/\\/\\\\/g; s/"/\\"/g; s/^/"/; s/$/"/' > out/sources.txt
"$javac" --release 21 -encoding UTF-8 -d out/main @out/sources.txt
find Test -name '*.java' ! -name 'GUITest.java' -print | sed 's/\\/\\\\/g; s/"/\\"/g; s/^/"/; s/$/"/' > out/tests.txt
"$javac" --release 21 -encoding UTF-8 -cp "out/main:$jar" -d out/test @out/tests.txt
"$java" -jar "$jar" -cp "out/main:out/test" --scan-class-path out/test
