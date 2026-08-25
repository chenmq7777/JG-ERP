$projectRoot = Resolve-Path "$PSScriptRoot/.."
$mainOutput = Join-Path $projectRoot "out/main"
$testOutput = Join-Path $projectRoot "out/test"

New-Item -ItemType Directory -Force $mainOutput | Out-Null
New-Item -ItemType Directory -Force $testOutput | Out-Null

$corePaths = @(
    (Join-Path $projectRoot "src/main/java/com/textile/erp/shared"),
    (Join-Path $projectRoot "src/main/java/com/textile/erp/domain"),
    (Join-Path $projectRoot "src/main/java/com/textile/erp/application")
)

$mainSources = foreach ($path in $corePaths) {
    if (Test-Path $path) {
        Get-ChildItem -Path $path -Recurse -Filter "*.java" | Select-Object -ExpandProperty FullName
    }
}
if ($mainSources.Count -gt 0) {
    & javac -encoding UTF-8 -d $mainOutput $mainSources
    if ($LASTEXITCODE -ne 0) {
        exit $LASTEXITCODE
    }
}

$testSources = @(
    Join-Path $projectRoot "src/test/java/com/textile/erp/TextileErpWorkflowTest.java"
)
& javac -encoding UTF-8 -cp $mainOutput -d $testOutput $testSources
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

& java -cp "$mainOutput;$testOutput" com.textile.erp.TextileErpWorkflowTest
exit $LASTEXITCODE
