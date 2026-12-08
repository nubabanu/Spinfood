#!/bin/sh
# Compile and run the JUnit 5 tests. Requires JDK 21 or newer in JAVA_HOME.
# GUITest.java is entirely commented out and is not compiled.
# Error Prone fails the compile on a self-assignment (this.cancelled = cancelled)
# and on an unused local variable.
set -eu
root=$(CDPATH= cd -- "$(dirname "$0")" && pwd)
if [ -z "${JAVA_HOME:-}" ]; then
  echo 'Set JAVA_HOME to a JDK 21 or newer.' >&2
  exit 1
fi
javac=$JAVA_HOME/bin/javac
java=$JAVA_HOME/bin/java

download() {
  dest=$1
  url=$2
  mkdir -p "$(dirname "$dest")"
  if [ -f "$dest" ]; then
    return 0
  fi
  tmp="$dest.tmp.$$"
  trap 'rm -f "$tmp"' EXIT
  curl -fsSL -o "$tmp" "$url"
  mv -f "$tmp" "$dest"
  trap - EXIT
}

junit_jar=$root/.junit/junit-platform-console-standalone-1.11.4.jar
ep_jar=$root/.tools/error_prone_core-2.53.0-with-dependencies.jar
download "$junit_jar" 'https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar'
download "$ep_jar" 'https://repo1.maven.org/maven2/com/google/errorprone/error_prone_core/2.53.0/error_prone_core-2.53.0-with-dependencies.jar'

compile() {
  out_dir=$1
  class_path=$2
  list_file=$3
  set -- \
    -J--add-exports=jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED \
    -J--add-exports=jdk.compiler/com.sun.tools.javac.file=ALL-UNNAMED \
    -J--add-exports=jdk.compiler/com.sun.tools.javac.main=ALL-UNNAMED \
    -J--add-exports=jdk.compiler/com.sun.tools.javac.model=ALL-UNNAMED \
    -J--add-exports=jdk.compiler/com.sun.tools.javac.parser=ALL-UNNAMED \
    -J--add-exports=jdk.compiler/com.sun.tools.javac.processing=ALL-UNNAMED \
    -J--add-exports=jdk.compiler/com.sun.tools.javac.tree=ALL-UNNAMED \
    -J--add-exports=jdk.compiler/com.sun.tools.javac.util=ALL-UNNAMED \
    -J--add-exports=jdk.compiler/com.sun.tools.javac.code=ALL-UNNAMED \
    -J--add-exports=jdk.compiler/com.sun.tools.javac.comp=ALL-UNNAMED \
    -J--add-opens=jdk.compiler/com.sun.tools.javac.code=ALL-UNNAMED \
    -J--add-opens=jdk.compiler/com.sun.tools.javac.comp=ALL-UNNAMED \
    -XDcompilePolicy=simple \
    --should-stop=ifError=FLOW \
    -XDaddTypeAnnotationsToSymbol=true \
    -processorpath "$ep_jar" \
    "-Xplugin:ErrorProne -XepDisableAllChecks -Xep:SelfAssignment:ERROR -Xep:UnusedVariable:ERROR" \
    --release 21 \
    -encoding UTF-8 \
    -d "$out_dir"
  if [ -n "$class_path" ]; then
    set -- "$@" -cp "$class_path"
  fi
  "$javac" "$@" "@$list_file"
}

cd "$root"
rm -rf out
mkdir -p out/main out/test
find src -name '*.java' -print | sed 's/\\/\\\\/g; s/"/\\"/g; s/^/"/; s/$/"/' > out/sources.txt
compile "$root/out/main" "" "$root/out/sources.txt"
find Test -name '*.java' ! -name 'GUITest.java' -print | sed 's/\\/\\\\/g; s/"/\\"/g; s/^/"/; s/$/"/' > out/tests.txt
compile "$root/out/test" "$root/out/main:$junit_jar" "$root/out/tests.txt"
"$java" -jar "$junit_jar" -cp "$root/out/main:$root/out/test" --scan-class-path "$root/out/test"
