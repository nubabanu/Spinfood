# Compile and run the JUnit 5 tests. Requires JDK 21 or newer in JAVA_HOME.
# GUITest.java is entirely commented out and is not compiled.
$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot
if (-not $env:JAVA_HOME) { throw 'Set JAVA_HOME to a JDK 21 or newer.' }
$javac = Join-Path $env:JAVA_HOME 'bin\javac.exe'
$java = Join-Path $env:JAVA_HOME 'bin\java.exe'
if (-not (Test-Path $javac)) { throw "javac not found at $javac" }

$jar = Join-Path $root '.junit\junit-platform-console-standalone-1.11.4.jar'
if (-not (Test-Path $jar)) {
    New-Item -ItemType Directory -Force -Path (Split-Path $jar) | Out-Null
    $tmpJar = "$jar.tmp.$PID"
    try {
        curl.exe -fsSL -o $tmpJar 'https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar'
        if ($LASTEXITCODE -ne 0) { throw 'Could not download the JUnit console.' }
        Move-Item -Force -Path $tmpJar -Destination $jar
    } finally {
        if (Test-Path $tmpJar) { Remove-Item -Force $tmpJar }
    }
}

$main = Join-Path $root 'out\main'
$test = Join-Path $root 'out\test'
if (Test-Path (Join-Path $root 'out')) { Remove-Item -Recurse -Force (Join-Path $root 'out') }
New-Item -ItemType Directory -Force -Path $main, $test | Out-Null

$src = @(Get-ChildItem -Recurse (Join-Path $root 'src') -Filter *.java | ForEach-Object FullName)
& $javac --release 21 -encoding UTF-8 -d $main $src
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$tests = @(Get-ChildItem -Recurse (Join-Path $root 'Test') -Filter *.java |
    Where-Object { $_.Name -ne 'GUITest.java' } |
    ForEach-Object FullName)
& $javac --release 21 -encoding UTF-8 -cp "$main;$jar" -d $test $tests
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Push-Location $root
try {
    & $java -jar $jar -cp "$main;$test" --scan-class-path $test
    exit $LASTEXITCODE
} finally {
    Pop-Location
}
