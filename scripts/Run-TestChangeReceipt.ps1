param(
    [Parameter(Mandatory)][ValidateSet('Capture','Identify','Verify')][string]$Mode,
    [string]$Base,
    [string]$Controls,
    [string]$Archive,
    [string]$Work,
    [string]$RunMetadata,
    [string]$ExpectedRun,
    [string]$Classpath
)

$ErrorActionPreference = 'Stop'
$root = (Get-Item -LiteralPath (Join-Path $PSScriptRoot '..')).FullName
$workflow = '.github/workflows/test-change-review.yml'
$producerProperty = 'atf.governance.testChanges.producerRun'
$gateTest = 'com.atf.governance.ProtectedTestChangesIT'
$oid = '^[a-f0-9]{40}(?:[a-f0-9]{24})?$'

function Require([bool]$Condition, [string]$Message) {
    if (!$Condition) { throw "TEST-CHANGE-ORIGIN: $Message" }
}

function Read-Origin {
    $run = Get-Content -Raw -LiteralPath $RunMetadata | ConvertFrom-Json
    Require ($ExpectedRun -cmatch '^[1-9][0-9]*$' -and [string]$run.id -ceq $ExpectedRun) 'The selected producer run does not match the run metadata.'
    Require ($run.repository.full_name -ieq $env:GITHUB_REPOSITORY -and
        $run.head_repository.full_name -ieq $env:GITHUB_REPOSITORY -and $env:GITHUB_REPOSITORY) 'Use a producer run from this repository.'
    Require ($run.path -ceq $workflow -and $run.event -ceq 'workflow_dispatch' -and
        $run.status -ceq 'completed' -and $run.conclusion -ceq 'success') 'Use a successful run of the protected-change workflow.'
    Require ([string]$run.run_attempt -cmatch '^[1-9][0-9]*$' -and $run.head_sha -cmatch $oid) 'The producer attempt or source commit is missing.'
    [ordered]@{
        repository = $env:GITHUB_REPOSITORY
        workflow = $workflow
        run = [string]$run.id
        attempt = [string]$run.run_attempt
        head = [string]$run.head_sha
    }
}

function Read-ReceiptScope([string]$Directory) {
    $file = Join-Path $Directory 'scope.properties'
    Require ((Get-Item -LiteralPath $file).Length -le 4096) 'The native scope is too large.'
    Get-Content -Raw -LiteralPath $file | ConvertFrom-StringData
}

function Assert-Originals([string]$Directory, [string]$Producer) {
    $files = @(Get-ChildItem -LiteralPath $Directory -File)
    Require ((Test-Path -LiteralPath (Join-Path $Directory 'receipt.properties') -PathType Leaf) -and
        @($files | Where-Object Name -match '^passing-[0-9]{4}\.xml$').Count -gt 0 -and
        @($files | Where-Object Name -match '^rejected-[0-9]{4}\.xml$').Count -gt 0) 'Restore the original passing and rejected reports.'
    $settings = [System.Xml.XmlReaderSettings]::new()
    $settings.DtdProcessing = [System.Xml.DtdProcessing]::Prohibit
    $settings.XmlResolver = $null
    $settings.MaxCharactersInDocument = 16MB
    foreach ($file in $files | Where-Object Extension -eq '.xml') {
        $reader = [System.Xml.XmlReader]::Create($file.FullName, $settings)
        try {
            $document = [System.Xml.XmlDocument]::new()
            $document.Load($reader)
            $properties = $document.SelectNodes("/testsuite/properties/property[@name='$producerProperty']")
            Require ($properties.Count -eq 1 -and $properties.Item(0).GetAttribute('value') -ceq $Producer) 'An original Surefire report belongs to another run or attempt.'
        } finally {
            $reader.Dispose()
        }
    }
}

function Assert-Archive($Origin) {
    $manifest = Get-Content -Raw -LiteralPath (Join-Path $Archive 'origin.json') | ConvertFrom-Json
    foreach ($key in $Origin.Keys) {
        Require ([string]$manifest.$key -ceq $Origin[$key]) 'The receipt archive belongs to another producer run, attempt or source.'
    }
    $declared = @($manifest.receipts)
    $found = @(Get-ChildItem -LiteralPath $Archive -Force | Where-Object Name -cne 'origin.json')
    Require ($declared.Count -gt 0 -and $declared.Count -eq $found.Count -and
        !(Compare-Object @($declared | Sort-Object) @($found.Name | Sort-Object) -CaseSensitive)) 'Restore exactly the declared native receipt directories.'
    $seen = [System.Collections.Generic.HashSet[string]]::new([StringComparer]::Ordinal)
    foreach ($receipt in $found) {
        Require ($receipt.PSIsContainer -and $receipt.Name -cmatch '^[a-f0-9]{64}$' -and !$receipt.LinkType) 'Use a native receipt directory.'
        $scope = Read-ReceiptScope $receipt.FullName
        Require ($scope.head -ceq $Origin.head -and $scope.base -ceq $Base -and
            $scope.controlId -cmatch '^[A-Z][A-Z0-9-]{3,79}$' -and $seen.Add($scope.controlId)) 'The native scope must match the producer commit and reviewed base.'
        Assert-Originals $receipt.FullName "$($Origin.run)/$($Origin.attempt)"
    }
}

if ($Mode -eq 'Identify') {
    $origin = Read-Origin
    "test-change-receipts-$($origin.attempt)"
    return
}

Require ($Base -cmatch $oid) 'Use the exact reviewed ancestor.'
if ($Mode -eq 'Verify') {
    Assert-Archive (Read-Origin)
    'TEST-CHANGE-ORIGIN-ACCEPTED'
    return
}

$id = $env:GITHUB_RUN_ID
$attempt = $env:GITHUB_RUN_ATTEMPT
$head = & git -C $root rev-parse --verify HEAD
Require ($LASTEXITCODE -eq 0 -and $head -cmatch $oid -and $head -ceq $env:GITHUB_SHA) 'Qualify the checked-out producer commit.'
Require ($id -cmatch '^[1-9][0-9]*$' -and $attempt -cmatch '^[1-9][0-9]*$' -and
    $env:GITHUB_REPOSITORY -and $env:GITHUB_EVENT_NAME -ceq 'workflow_dispatch' -and
    ([string]$env:GITHUB_WORKFLOW_REF).StartsWith("$env:GITHUB_REPOSITORY/$workflow@", [StringComparison]::Ordinal)) 'Qualify inside the protected-change producer workflow.'
$ids = @($Controls -csplit ',')
Require (@($ids | Where-Object { $_ -cnotmatch '^[A-Z][A-Z0-9-]{3,79}$' }).Count -eq 0 -and
    @($ids | Sort-Object -Unique).Count -eq $ids.Count) 'Supply distinct approved control IDs.'
foreach ($path in @($Work, $Archive)) {
    Require ([IO.Path]::IsPathFullyQualified($path) -and !(Test-Path -LiteralPath $path) -and
        [IO.Path]::GetRelativePath($root, $path).StartsWith('..' + [IO.Path]::DirectorySeparatorChar)) 'Use fresh evidence directories outside the checkout.'
}
New-Item -ItemType Directory -Path $Work, $Archive | Out-Null
$origin = [ordered]@{ repository = $env:GITHUB_REPOSITORY; workflow = $workflow; run = $id; attempt = $attempt; head = $head }
$origin.receipts = @()

function Invoke-ReceiptCli([string[]]$Arguments) {
    $receiptCommand = Join-Path $root 'atf-governance/src/main/java/com/atf/governance/changes/TestChangeReceipt.java'
    $result = & java -cp $Classpath $receiptCommand @Arguments
    if ($LASTEXITCODE) { throw 'The native receipt command failed.' }
    $result
}

Push-Location -LiteralPath $root
try {
    if (!$Classpath) {
        $classpathFile = Join-Path $Work 'classpath.txt'
        & mvn -B -ntp '-Dmaven.test.skip=true' install
        if ($LASTEXITCODE) { throw 'Could not build the native evidence owner.' }
        & mvn -B -ntp -pl atf-governance 'org.apache.maven.plugins:maven-dependency-plugin:3.8.1:build-classpath' "-Dmdep.outputFile=$classpathFile"
        if ($LASTEXITCODE) { throw 'Could not resolve the Governance Kit runtime.' }
        $Classpath = [IO.File]::ReadAllText($classpathFile).Trim()
    }

    foreach ($control in $ids) {
        $dir = (New-Item -ItemType Directory -Path (Join-Path $Work $control)).FullName
        $scope = Join-Path $dir 'scope.properties'
        $passing = Join-Path $dir 'passing'
        $rejected = Join-Path $dir 'rejected'
        $native = @($root, $Base, 'docs/feedback', 'docs/governance/ATF_Test_Changes_Baseline.md',
            'atf-governance/contracts/test-change-paths.txt', $Archive, $control, $scope)
        $plan = @(Invoke-ReceiptCli @('plan', $root, $control))
        $ownerFile = Join-Path $root $plan[0]
        $original = [IO.File]::ReadAllBytes($ownerFile)
        $source = [IO.File]::ReadAllText($ownerFile)
        $status = [regex]::new('(?m)^([ \t]*- id: ' + [regex]::Escape($control) + '[ \t]*\r?\n[ \t]*status: )ACTIVE(?=[ \t]*\r?$)')
        Require ($status.Matches($source).Count -eq 1) 'Keep the approved status immediately after its control identifier.'
        $stamp = Invoke-ReceiptCli (@('prepare') + $native)
        $evidence = @("-Datf.governance.testChanges.baseRef=$Base", "-Datf.governance.testChanges.runStamp=$stamp",
            "-D$producerProperty=$id/$attempt")
        try {
            [IO.File]::WriteAllText($ownerFile, $status.Replace($source, '$1DRAFT'))
            & mvn -B -ntp -pl atf-governance "-Dtest=$gateTest" @evidence "-Datf.governance.reportsDirectory=$rejected" test
            Require ($LASTEXITCODE -eq 1) 'The DRAFT selection must exercise the native refusal.'
        } finally {
            [IO.File]::WriteAllBytes($ownerFile, $original)
        }
        $selection = @($plan | Select-Object -Skip 1)
        & mvn -B -ntp @selection @evidence "-Datf.native.reportsDirectory=$passing" `
            "-Datf.governance.reportsDirectory=$passing" test
        Require ($LASTEXITCODE -eq 0) 'The approved native selection must pass.'
        $receipt = Invoke-ReceiptCli (@('record') + $native + @($passing, $rejected))
        Require ($receipt -cmatch '^[a-f0-9]{64}$') 'The Governance Kit did not record a receipt.'
        $origin.receipts += $receipt
    }

    $origin | ConvertTo-Json | Set-Content -LiteralPath (Join-Path $Archive 'origin.json') -Encoding utf8
    Assert-Archive ([ordered]@{ repository = $origin.repository; workflow = $workflow; run = $id; attempt = $attempt; head = $head })
    'TEST-CHANGE-ORIGIN-CAPTURED'
} finally {
    Pop-Location
}
