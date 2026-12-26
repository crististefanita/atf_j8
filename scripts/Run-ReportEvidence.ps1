param(
    [Parameter(Mandatory)][ValidateSet('component','e2e')][string]$Kind,
    [ValidateSet('playwright','selenium')][string]$Engine = 'playwright',
    [string]$BrowserBinary,
    [string]$DriverBinary,
    [ValidateRange(1,180)][int]$TimeoutSeconds = 40,
    [switch]$Offline
)

$ErrorActionPreference = 'Stop'
$Kind = $Kind.ToLowerInvariant()
$Engine = $Engine.ToLowerInvariant()
$root = (Get-Item -LiteralPath (Join-Path $PSScriptRoot '..')).FullName
if ($Kind -eq 'component' -and ($Engine -ne 'playwright' -or $BrowserBinary -or $DriverBinary)) {
    throw 'The component probe uses a simulated browser exchange. Choose browser options for e2e.'
}
$module = 'atf-reporting'
$selector = 'com.atf.reporting.BrowserApiReportTest#failedCheckpointRetainsItsCapturedApiAndFinalNetworkInspector'
if ($Kind -eq 'e2e') {
    $module = 'atf-shop'
    $selector = 'com.atf.shop.ui.ShopPurchaseUiIT#configuredGuestCanCompletePurchase'
}

function Get-RunRevision {
    $changes = @(git -C $root status --porcelain=v1 --untracked-files=normal)
    if ($LASTEXITCODE -or $changes.Count) { throw 'Use an isolated checkout with all evidence inputs committed.' }
    $revision = git -C $root rev-parse --verify HEAD
    if ($LASTEXITCODE -or $revision -cnotmatch '^[a-f0-9]{40}$') { throw 'Cannot identify the run source.' }
    return $revision
}

function Assert-OrdinaryDirectory([string]$Path) {
    $item = Get-Item -LiteralPath $Path -Force
    if (!$item.PSIsContainer -or ($item.Attributes -band [IO.FileAttributes]::ReparsePoint)) {
        throw "Expected an ordinary evidence directory at $Path."
    }
}

function Remove-PublishedRunScratch([string]$Path) {
    foreach ($attempt in 1..6) {
        try {
            [IO.Directory]::Delete($Path, $true)
            return
        } catch [IO.DirectoryNotFoundException] {
            return
        } catch [IO.IOException] {
            $sharingError = ($_.Exception.HResult -band 0xffff) -in 32, 33
            if (!$sharingError -or $attempt -eq 6) { break }
            Start-Sleep -Milliseconds 250
        } catch [UnauthorizedAccessException] {
            break
        }
    }
    Write-Warning "Evidence was published. Scratch remains at '$Path'. Close any open logs before removing it." -WarningAction Continue
}

$revision = Get-RunRevision
$execution = [Guid]::NewGuid().ToString('N')
$runRoot = Join-Path $root 'artifacts/runs'
Assert-OrdinaryDirectory (Join-Path $root 'artifacts')
[void][IO.Directory]::CreateDirectory($runRoot)
Assert-OrdinaryDirectory $runRoot
$working = Join-Path $runRoot "$execution.partial"
New-Item -ItemType Directory -Path $working | Out-Null
$published = Join-Path $runRoot $execution
$sealed = Join-Path $working 'sealed'
$reports = Join-Path $working 'extent'
$native = Join-Path $working 'native'
$options = @('-B', '-ntp')
if ($Offline) { $options += '-o' }

Push-Location $root
try {
    & mvn @options -pl "$module,atf-governance" -am '-DskipTests' clean install *> (Join-Path $working 'build.log')
    if ($LASTEXITCODE) { throw "Build failed. Read $working/build.log." }
    $settings = @("-Dtest=$selector", "-Datf.native.reportsDirectory=$native",
        "-Datf.evidence.sourceRevision=$revision", "-Datf.evidence.executionId=$execution")
    if ($Kind -eq 'component') {
        $settings += "-Datf.component.evidenceDirectory=$reports"
    } else {
        $settings += @('-Pui', "-Dreports.directory=$reports", "-Dui.engine=$Engine", "-Dui.timeout.seconds=$TimeoutSeconds")
        if ($BrowserBinary) { $settings += "-Dui.browser.binary=$BrowserBinary" }
        if ($DriverBinary) { $settings += "-Dui.driver.binary=$DriverBinary" }
    }
    & mvn @options -pl $module @settings test *> (Join-Path $working 'test.log')
    if ($LASTEXITCODE) { throw "Native selection failed. Read $working/test.log." }
    if ((Get-RunRevision) -cne $revision) { throw 'Source changed during the execution.' }

    $extent = @(Get-ChildItem -LiteralPath $reports -Filter 'extent-report.html' -File -Recurse)
    if ($extent.Count -ne 1) { throw 'Expected one original Extent report for this selection.' }
    $nativeClass = ($selector -split '#', 2)[0]
    New-Item -ItemType Directory -Path $sealed | Out-Null
    Copy-Item -LiteralPath $extent[0].FullName -Destination (Join-Path $sealed 'extent-report.html')
    Copy-Item -LiteralPath (Join-Path $extent[0].DirectoryName 'audit.json') -Destination (Join-Path $sealed 'audit.json')
    Copy-Item -LiteralPath (Join-Path $native "TEST-$nativeClass.xml") -Destination (Join-Path $sealed 'junit.xml')
    $originals = [ordered]@{}
    foreach ($file in 'extent-report.html','audit.json','junit.xml') {
        $originals[$file] = (Get-FileHash -LiteralPath (Join-Path $sealed $file) -Algorithm SHA256).Hash.ToLowerInvariant()
    }
    $receipt = [ordered]@{ schemaVersion = 1; kind = $Kind; engine = $Engine;
        sourceRevision = $revision; executionId = $execution; selector = $selector; originals = $originals }
    if ($Kind -eq 'e2e') {
        $audit = Get-Content -Raw -LiteralPath (Join-Path $sealed 'audit.json') | ConvertFrom-Json
        if (!$audit.reportingOrigin) { throw 'The Shop JVM did not retain the observed Reporting JAR.' }
        $receipt.schemaVersion = 2
        $receipt.reportingOrigin = $audit.reportingOrigin
    }
    [IO.File]::WriteAllText((Join-Path $sealed 'execution.json'), ($receipt | ConvertTo-Json -Depth 4) + [Environment]::NewLine)

    & mvn @options -q -f atf-governance/pom.xml org.codehaus.mojo:exec-maven-plugin:3.5.0:java `
        '-Dexec.mainClass=com.atf.governance.review.GovernanceReview' "-Dexec.args=verify-captured `"$root`" `"$sealed`" --execution $execution" *> (Join-Path $working 'review.log')
    if ($LASTEXITCODE) { throw "Evidence was refused. Read $working/review.log." }
    if ((Get-RunRevision) -cne $revision) { throw 'Source changed during evidence review.' }

    $workingPath = (Resolve-Path -LiteralPath $working).ProviderPath
    if ($workingPath -cne (Join-Path $runRoot "$execution.partial")) { throw 'Unexpected scratch path.' }
    Assert-OrdinaryDirectory $workingPath
    $links = @(Get-ChildItem -LiteralPath $workingPath -Force -Recurse -Attributes ReparsePoint)
    if ($links.Count) { throw 'The run contains linked paths. Keep the diagnostics for inspection.' }
    [IO.Directory]::Move($sealed, $published)
    Remove-PublishedRunScratch $workingPath
    Write-Output $published
} finally {
    Pop-Location
}
