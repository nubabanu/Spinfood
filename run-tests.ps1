# Compile and run the JUnit 5 tests. Requires JDK 21 or newer in JAVA_HOME.
# GUITest.java is entirely commented out and is not compiled.
# Error Prone fails the compile on a self-assignment (this.cancelled = cancelled)
# and on an unused local variable.
$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot
if (-not $env:JAVA_HOME) { throw 'Set JAVA_HOME to a JDK 21 or newer.' }
$javac = Join-Path $env:JAVA_HOME 'bin\javac.exe'
$java = Join-Path $env:JAVA_HOME 'bin\java.exe'
if (-not (Test-Path $javac)) { throw "javac not found at $javac" }

function Get-ToolJar($relativePath, $url) {
    $jar = Join-Path $root $relativePath
    if (-not (Test-Path $jar)) {
        New-Item -ItemType Directory -Force -Path (Split-Path $jar) | Out-Null
        $tmpJar = "$jar.tmp.$PID"
        try {
            curl.exe -fsSL -o $tmpJar $url
            if ($LASTEXITCODE -ne 0) { throw "Could not download $url" }
            Move-Item -Force -Path $tmpJar -Destination $jar
        } finally {
            if (Test-Path $tmpJar) { Remove-Item -Force $tmpJar }
        }
    }
    return $jar
}

$junitJar = Get-ToolJar '.junit\junit-platform-console-standalone-1.11.4.jar' 'https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar'
$epJar = Get-ToolJar '.tools\error_prone_core-2.53.0-with-dependencies.jar' 'https://repo1.maven.org/maven2/com/google/errorprone/error_prone_core/2.53.0/error_prone_core-2.53.0-with-dependencies.jar'

$mainOut = Join-Path $root 'out\main'
$testOut = Join-Path $root 'out\test'
if (Test-Path (Join-Path $root 'out')) { Remove-Item -Recurse -Force (Join-Path $root 'out') }
New-Item -ItemType Directory -Force -Path $mainOut, $testOut | Out-Null

function Invoke-SpinfoodJavac($outDir, $classPath, $files) {
    $javacArgs = @(
        '-J--add-exports=jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED',
        '-J--add-exports=jdk.compiler/com.sun.tools.javac.file=ALL-UNNAMED',
        '-J--add-exports=jdk.compiler/com.sun.tools.javac.main=ALL-UNNAMED',
        '-J--add-exports=jdk.compiler/com.sun.tools.javac.model=ALL-UNNAMED',
        '-J--add-exports=jdk.compiler/com.sun.tools.javac.parser=ALL-UNNAMED',
        '-J--add-exports=jdk.compiler/com.sun.tools.javac.processing=ALL-UNNAMED',
        '-J--add-exports=jdk.compiler/com.sun.tools.javac.tree=ALL-UNNAMED',
        '-J--add-exports=jdk.compiler/com.sun.tools.javac.util=ALL-UNNAMED',
        '-J--add-exports=jdk.compiler/com.sun.tools.javac.code=ALL-UNNAMED',
        '-J--add-exports=jdk.compiler/com.sun.tools.javac.comp=ALL-UNNAMED',
        '-J--add-opens=jdk.compiler/com.sun.tools.javac.code=ALL-UNNAMED',
        '-J--add-opens=jdk.compiler/com.sun.tools.javac.comp=ALL-UNNAMED',
        '-XDcompilePolicy=simple',
        '--should-stop=ifError=FLOW',
        '-XDaddTypeAnnotationsToSymbol=true',
        '-processorpath', $epJar,
        '-Xplugin:ErrorProne -XepDisableAllChecks -Xep:SelfAssignment:ERROR -Xep:UnusedVariable:ERROR',
        '--release', '21',
        '-encoding', 'UTF-8',
        '-d', $outDir
    )
    if ($classPath) {
        $javacArgs += @('-cp', $classPath)
    }
    & $javac @javacArgs @files
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
}

$src = @(Get-ChildItem -Recurse (Join-Path $root 'src') -Filter *.java | ForEach-Object FullName)
Invoke-SpinfoodJavac $mainOut $null $src

$tests = @(Get-ChildItem -Recurse (Join-Path $root 'Test') -Filter *.java |
    Where-Object { $_.Name -ne 'GUITest.java' } |
    ForEach-Object FullName)
Invoke-SpinfoodJavac $testOut "$mainOut;$junitJar" $tests

Push-Location $root
try {
    & $java -jar $junitJar -cp "$mainOut;$testOut" --scan-class-path $testOut
    exit $LASTEXITCODE
} finally {
    Pop-Location
}
