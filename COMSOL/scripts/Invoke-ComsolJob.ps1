<#
.SYNOPSIS
  Unified, non-duplicative COMSOL 6.4 batch compiler and job runner for ICL_MSBS.
.DESCRIPTION
  Replaces the eight legacy per-campaign Invoke-*Case.ps1 scripts (v4 through v12) with one
  hardened runner featuring:
    1. Exclusive single-job mutex locking (prevents concurrent RAM starvation during 3D LU solves).
    2. Automatic local non-OneDrive SSD scratch routing (C:\Bulk Data - No backup\COMSOL_Scratch).
    3. Guaranteed try/finally cleanup of sleep locks, mutex markers, and stale .status = Running files.
    4. Configurable B-H interpolation override (__BH_INTERP__, defaulting to piecewisecubic).
#>
[CmdletBinding()]
param(
  [Parameter(Mandatory)][ValidatePattern('^[A-Za-z0-9_-]+$')][string]$Campaign,
  [Parameter(Mandatory)][ValidatePattern('^[A-Za-z0-9_-]+$')][string]$Case,
  [string]$Source,
  [string]$InputModel,
  [string]$OutputModel,
  [string]$StudyTag = 'std1',
  [ValidateSet('piecewisecubic', 'linear')][string]$BhInterp = 'piecewisecubic',
  [ValidateRange(0, 256)][int]$Cores = 0,
  [int]$WallLimitSeconds = 0,
  [string]$ScratchRoot,
  [switch]$Graphics,
  [int]$GPU = -1,
  [switch]$AllowConcurrent
)

$ErrorActionPreference = 'Stop'
if ([bool]$Source -eq [bool]$InputModel) {
  throw 'Specify exactly one of -Source (.java) or -InputModel (.mph).'
}

$comsolRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$localCfgPath = Join-Path $comsolRoot 'config\paths.local.json'
$templateCfgPath = Join-Path $comsolRoot 'config\paths.template.json'
$cfgPath = if (Test-Path -LiteralPath $localCfgPath) { $localCfgPath } else { $templateCfgPath }
$cfg = Get-Content -LiteralPath $cfgPath -Raw | ConvertFrom-Json

$binDir = $cfg.comsol_bin_dir
if (!(Test-Path -LiteralPath (Join-Path $binDir 'comsolbatch.exe'))) {
  throw "COMSOL binaries not found at '$binDir'. Override in COMSOL/config/paths.local.json."
}

$scratchBase = if ($ScratchRoot) { $ScratchRoot } else { $cfg.local_scratch_root }
$campaignModelsDir = Join-Path $scratchBase "models\$Campaign"
$campaignExportsDir = Join-Path $scratchBase "exports\$Campaign"
$campaignFiguresDir = Join-Path $scratchBase "figures\$Campaign"
$runTempDir = Join-Path $scratchBase "tmp\$Campaign-$Case-$([guid]::NewGuid().ToString('N').Substring(0,8))"

foreach ($d in @($scratchBase, $campaignModelsDir, $campaignExportsDir, $campaignFiguresDir, $runTempDir)) {
  New-Item -ItemType Directory -Path $d -Force | Out-Null
}
foreach ($sub in @('prefs', 'tmp', 'data', 'config')) {
  New-Item -ItemType Directory -Path (Join-Path $runTempDir $sub) -Force | Out-Null
}

$mutexFile = $cfg.mutex_lock_file
if (!$AllowConcurrent -and (Test-Path -LiteralPath $mutexFile)) {
  $lockInfo = Get-Content -LiteralPath $mutexFile -Raw
  if ($lockInfo -match 'PID=(\d+)') {
    $existingPid = [int]$Matches[1]
    if (Get-Process -Id $existingPid -ErrorAction SilentlyContinue) {
      throw "Another COMSOL job is active ($lockInfo). Wait for completion or pass -AllowConcurrent for tiny utility scripts."
    }
  }
}

$liveLog = Join-Path $campaignExportsDir "${Case}_live.log"
$stderrLog = Join-Path $campaignExportsDir "${Case}_stderr.log"
$launchManifest = Join-Path $campaignExportsDir "${Case}_launch.json"
if (Test-Path -LiteralPath $liveLog) {
  throw "Run log already exists: $liveLog. Choose a distinct -Case ID to preserve audit provenance."
}

$commonArgs = '-migrateprefs off -prefsdir "{0}\prefs" -tmpdir "{0}\tmp" -data "{0}\data" -configuration "{0}\config"' -f $runTempDir

if ($Source) {
  $resolvedSource = (Resolve-Path -LiteralPath $Source).Path
  $sourceName = Split-Path -Leaf $resolvedSource
  $rawJava = Get-Content -LiteralPath $resolvedSource -Raw
  $rawJava = $rawJava.Replace('__COMSOL_ROOT__', $comsolRoot.Replace('\', '/'))
  $rawJava = $rawJava.Replace('__ONEDRIVE_ROOT__', $cfg.onedrive_comsol_data_root.Replace('\', '/'))
  $rawJava = $rawJava.Replace('__MODELS__', $campaignModelsDir.Replace('\', '/'))
  $rawJava = $rawJava.Replace('__EXPORT__', $campaignExportsDir.Replace('\', '/'))
  $rawJava = $rawJava.Replace('__FIGURES__', $campaignFiguresDir.Replace('\', '/'))
  $rawJava = $rawJava.Replace('__CASE__', $Case)
  $rawJava = $rawJava.Replace('__BH_INTERP__', $BhInterp)

  $stagedJava = Join-Path $runTempDir $sourceName
  Set-Content -LiteralPath $stagedJava -Value $rawJava -Encoding utf8

  $compileProc = Start-Process -FilePath (Join-Path $binDir 'comsolcompile.exe') `
    -ArgumentList "$commonArgs `"$stagedJava`"" `
    -WorkingDirectory $runTempDir -WindowStyle Hidden `
    -RedirectStandardOutput "$runTempDir\compile.stdout" `
    -RedirectStandardError "$runTempDir\compile.stderr" -PassThru
  if (!$compileProc.WaitForExit(90000)) {
    Stop-Process -InputObject $compileProc -Force -ErrorAction SilentlyContinue
    throw "comsolcompile timed out after 90 s in $runTempDir"
  }
  $compiledClass = [IO.Path]::ChangeExtension($stagedJava, '.class')
  if (!(Test-Path -LiteralPath $compiledClass)) {
    $errOut = Get-Content -LiteralPath "$runTempDir\compile.stdout", "$runTempDir\compile.stderr" -ErrorAction SilentlyContinue
    throw "comsolcompile failed for ${sourceName}:`n$($errOut -join "`n")"
  }
  $batchInput = $compiledClass
} else {
  $batchInput = (Resolve-Path -LiteralPath $InputModel).Path
  if (!$OutputModel) {
    $OutputModel = Join-Path $campaignModelsDir "${Case}_result.mph"
  }
  if (Test-Path -LiteralPath $OutputModel) {
    throw "Output model already exists: $OutputModel"
  }
}

$batchArgs = '{0} -autosave off -inputfile "{1}" -alivetime 10 -batchlog "{2}\batch.log" -batchlogout' -f $commonArgs, $batchInput, $runTempDir
if ($Cores -gt 0) { $batchArgs = "-np $Cores $batchArgs" }
if ($GPU -ge 0)   { $batchArgs += " -gpuid $GPU" }
if ($Graphics)    { $batchArgs += ' -graphics -3drend sw' }
if ($OutputModel) { $batchArgs += (' -outputfile "{0}" -study {1}' -f $OutputModel, $StudyTag) }

if (!('MsbsKeepAwake' -as [type])) {
  Add-Type -TypeDefinition 'using System.Runtime.InteropServices; public static class MsbsKeepAwake { [DllImport("kernel32.dll")] public static extern uint SetThreadExecutionState(uint flags); }'
}

$awakeHeld = $false
$proc = $null
try {
  $awakeHeld = [MsbsKeepAwake]::SetThreadExecutionState([uint32]2147483649)
  $proc = Start-Process -FilePath (Join-Path $binDir 'comsolbatch.exe') `
    -ArgumentList $batchArgs -WorkingDirectory $runTempDir -WindowStyle Hidden `
    -RedirectStandardOutput $liveLog -RedirectStandardError $stderrLog -PassThru

  $lockPayload = "Campaign=$Campaign Case=$Case PID=$($proc.Id) Started=$(Get-Date -Format o)"
  if (!$AllowConcurrent) {
    Set-Content -LiteralPath $mutexFile -Value $lockPayload -Encoding utf8
  }

  [ordered]@{
    timestamp_utc      = (Get-Date).ToUniversalTime().ToString('o')
    campaign           = $Campaign
    case               = $Case
    pid                = $proc.Id
    source             = $Source
    input_model        = $batchInput
    output_model       = $OutputModel
    bh_interp          = $BhInterp
    cores              = $Cores
    wall_limit_seconds = $WallLimitSeconds
    scratch_temp_dir   = $runTempDir
    arguments          = $batchArgs
  } | ConvertTo-Json -Depth 4 | Set-Content -LiteralPath $launchManifest -Encoding utf8

  Write-Output "Started $Campaign/$Case (PID $($proc.Id)) -> $liveLog"

  if ($WallLimitSeconds -gt 0) {
    if (!$proc.WaitForExit($WallLimitSeconds * 1000)) {
      Stop-Process -InputObject $proc -Force -ErrorAction SilentlyContinue
      Add-Content -LiteralPath $liveLog -Value "`n[Invoke-ComsolJob] Terminated after WallLimitSeconds=$WallLimitSeconds."
      throw "Wall clock limit ($WallLimitSeconds s) exceeded for $Campaign/$Case."
    }
  } else {
    $proc.WaitForExit()
  }
} finally {
  if ($awakeHeld) {
    [void][MsbsKeepAwake]::SetThreadExecutionState([uint32]2147483648)
  }
  if (!$AllowConcurrent -and (Test-Path -LiteralPath $mutexFile)) {
    Remove-Item -LiteralPath $mutexFile -Force -ErrorAction SilentlyContinue
  }
  if ($OutputModel -and (Test-Path -LiteralPath "$OutputModel.status")) {
    $st = Get-Content -LiteralPath "$OutputModel.status" -Raw
    if ($st -match '\bRunning\b' -and ($null -eq $proc -or $proc.HasExited)) {
      $fixed = $st -replace '\bRunning\b', 'Interrupted'
      Set-Content -LiteralPath "$OutputModel.status" -Value $fixed.Trim() -Encoding ascii
    }
  }
  if ((Test-Path -LiteralPath $stderrLog) -and ((Get-Item -LiteralPath $stderrLog).Length -eq 0)) {
    Remove-Item -LiteralPath $stderrLog -Force -ErrorAction SilentlyContinue
  }
}

Get-Content -LiteralPath $liveLog -Tail 15
