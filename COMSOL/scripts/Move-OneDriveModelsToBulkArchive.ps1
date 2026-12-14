<#
.SYNOPSIS
  Relocates the 16.1 GB legacy OneDrive ChatGPT\Models binary folder to local non-synced bulk storage.
.DESCRIPTION
  Supports -WhatIf for dry-run inspection before moving any .mph binaries out of Imperial OneDrive.
  Leaves a plain-text provenance manifest in OneDrive ChatGPT\Models explaining where the binaries moved.
#>
[CmdletBinding(SupportsShouldProcess)]
param(
  [string]$SourceModelsDir = "C:\Users\'ej221'\OneDrive - Imperial College London\PhD\21 Design and Procurement\21-2 EM Coils\COMSOL\ChatGPT\Models",
  [string]$DestinationArchiveDir = "C:\Bulk Data - No backup\COMSOL_Archive\ChatGPT_Models_v1_to_v12"
)

$ErrorActionPreference = 'Stop'
if (!(Test-Path -LiteralPath $SourceModelsDir)) {
  throw "Source models directory not found: $SourceModelsDir"
}

$files = Get-ChildItem -LiteralPath $SourceModelsDir -Recurse -File
$totalGb = [math]::Round((($files | Measure-Object Length -Sum).Sum / 1GB), 2)
Write-Output "Found $($files.Count) model files totaling $totalGb GB in OneDrive."

foreach ($file in $files) {
  $rel = $file.FullName.Substring($SourceModelsDir.Length).TrimStart('\', '/')
  $dest = Join-Path $DestinationArchiveDir $rel
  if ($PSCmdlet.ShouldProcess($file.FullName, "Move to $dest")) {
    New-Item -ItemType Directory -Path (Split-Path -Parent $dest) -Force | Out-Null
    Move-Item -LiteralPath $file.FullName -Destination $dest -Force
  }
}

if ($PSCmdlet.ShouldProcess($SourceModelsDir, "Write ARCHIVE_LOCATION.txt manifest")) {
  @(
    "Legacy v1-v12 COMSOL .mph binaries ($totalGb GB) relocated out of OneDrive on $(Get-Date -Format o)."
    "Archive Path: $DestinationArchiveDir"
    "Canonical source builders and summary CSVs are version-controlled in: C:\Bulk Data - No backup\ICL_MSBS_GitHub\COMSOL"
  ) | Set-Content -LiteralPath (Join-Path $SourceModelsDir 'ARCHIVE_LOCATION.txt') -Encoding utf8
}
