[CmdletBinding()]
param([string]$JavacPath = 'javac.exe')
$ErrorActionPreference = 'Stop'
New-Item -ItemType Directory -Path (Join-Path $PSScriptRoot 'tools') -Force | Out-Null
& $JavacPath '--release' '8' '-Xlint:-options' '-d' (Join-Path $PSScriptRoot 'tools') (Join-Path $PSScriptRoot 'src\Compat.java') (Join-Path $PSScriptRoot 'src\RecolorTheme.java') (Join-Path $PSScriptRoot 'src\ProgressColor.java')
if ($LASTEXITCODE -ne 0) { throw 'Java-Build fehlgeschlagen.' }
Write-Host 'Hilfsklassen fuer Java 8 erstellt.'
