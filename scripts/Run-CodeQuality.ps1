param(
    [Parameter(Mandatory)][ValidatePattern('^[A-Za-z0-9][A-Za-z0-9_-]*$')][string]$RunId,
    [switch]$Offline
)

$ErrorActionPreference = 'Stop'
$root = (Get-Item -LiteralPath (Join-Path $PSScriptRoot '..')).FullName

function Get-AuditRevision {
    $changes = @(git -C $root status --porcelain=v1 --untracked-files=all)
    if ($LASTEXITCODE -or $changes.Count) {
        throw 'Use an isolated checkout with the complete audit source committed.'
    }
    $revision = git -C $root rev-parse --verify HEAD
    if ($LASTEXITCODE) { throw 'Cannot identify the audited source revision.' }
    return $revision
}

$revision = Get-AuditRevision
$output = Join-Path $root "artifacts/runs/$RunId"
$parent = Split-Path -Parent $output
New-Item -ItemType Directory -Path $parent -Force | Out-Null
foreach ($directory in (Join-Path $root 'artifacts'), $parent) {
    if ((Get-Item -LiteralPath $directory -Force).LinkType) {
        throw 'Use ordinary directories for the quality artifacts.'
    }
}
New-Item -ItemType Directory -Path $output | Out-Null
Set-Content -LiteralPath (Join-Path $output 'source-revision.txt') -Value $revision

$pom = [xml](Get-Content -LiteralPath (Join-Path $root 'pom.xml') -Raw)
$version = $pom.project.properties.'atf.governancekit.version'
$governanceKit = Join-Path $root "lib/atf-governance-kit-$version.jar"
$options = @('-B', '-ntp', '-Pquality-audit', '-DskipTests')
if ($Offline) { $options += '-o' }

Push-Location $root
try {
    & mvn @options clean package spotbugs:spotbugs pmd:pmd pmd:cpd checkstyle:checkstyle *> (Join-Path $output 'maven.log')
    if ($LASTEXITCODE) { throw "Native analysis failed. Read $output/maven.log." }
    if ((Get-AuditRevision) -cne $revision) { throw 'The source changed during native analysis.' }

    & java --class-path $governanceKit (Join-Path $root 'atf-governance/src/main/java/com/atf/governance/quality/CodeQualityEvidence.java') $root $RunId
    if ($LASTEXITCODE) { throw "Audit evidence is incomplete. Read the native reports in $output." }
    if ((Get-AuditRevision) -cne $revision) { throw 'The source changed during evidence collection.' }

    Set-Content -LiteralPath (Join-Path $output 'status.txt') -Value 'COMPLETE'
    Write-Output "Code quality evidence saved to $output"
} finally {
    Pop-Location
}
