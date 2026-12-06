[CmdletBinding()]
param(
    [ValidateSet('Install','Restore')][string]$Action = 'Install',
    [string]$JDownloaderPath,
    [string]$JavaPath
)
$ErrorActionPreference = 'Stop'
Set-StrictMode -Version 2
$utf8 = New-Object System.Text.UTF8Encoding($false)
function Write-JsonFile($Path, $Value) {
    [IO.File]::WriteAllText($Path, ($Value | ConvertTo-Json -Depth 30), $utf8)
}
function Set-Property($Object, $Name, $Value) {
    $Object | Add-Member -NotePropertyName $Name -NotePropertyValue $Value -Force
}
function Read-JsonFile($Path) {
    if (Test-Path -LiteralPath $Path) { return (Get-Content -LiteralPath $Path -Raw | ConvertFrom-Json) }
    return [pscustomobject]@{}
}
function Hash($Path) { return (Get-FileHash -LiteralPath $Path -Algorithm SHA256).Hash }
function Invoke-ThemeTool($Class, $Source, $Destination) {
    & $JavaPath '-Djava.awt.headless=true' '-cp' (Join-Path $PSScriptRoot 'tools') $Class $Source $Destination
    if ($LASTEXITCODE -ne 0) { throw "Theme-Werkzeug fehlgeschlagen: $Class. Es wurden noch keine installierten Dateien geaendert." }
}
function Restore-OptionalFile($Backup, $Destination) {
    if (Test-Path -LiteralPath $Backup) { Copy-Item -LiteralPath $Backup -Destination $Destination -Force }
    elseif (Test-Path -LiteralPath $Destination) { Remove-Item -LiteralPath $Destination }
}
if (-not $JDownloaderPath) {
    $candidates = @(
        (Join-Path $env:LOCALAPPDATA 'JDownloader 2'),
        (Join-Path $env:ProgramFiles 'JDownloader 2'),
        (Join-Path $PSScriptRoot '..\JDownloader 2')
    )
    if (${env:ProgramFiles(x86)}) { $candidates += Join-Path ${env:ProgramFiles(x86)} 'JDownloader 2' }
    $found = @($candidates | Where-Object { Test-Path -LiteralPath (Join-Path $_ 'JDownloader.jar') } | Select-Object -Unique)
    if ($found.Count -eq 1) { $JDownloaderPath = $found[0] }
    else { $JDownloaderPath = (Read-Host 'Pfad zum JDownloader-2-Ordner').Trim('"') }
}
$root = (Resolve-Path -LiteralPath $JDownloaderPath).ProviderPath.TrimEnd('\')
$jdJar = Join-Path $root 'JDownloader.jar'
$themeJar = Join-Path $root 'libs\laf\syntheticaBlackEye.jar'
$lafFile = Join-Path $root 'cfg\laf\SyntheticaBlackEyeLookAndFeel.json'
$guiFile = Join-Path $root 'cfg\org.jdownloader.settings.GraphicalUserInterfaceSettings.json'
$storage = Join-Path $root '.black-pink-theme'
$statePath = Join-Path $storage 'state.json'
if (-not (Test-Path -LiteralPath $jdJar) -or -not (Test-Path -LiteralPath $themeJar)) {
    throw 'Keine unterstuetzte JDownloader-2-Installation: JDownloader.jar oder das Black-Eye-Theme fehlt.'
}
$running = @(Get-CimInstance Win32_Process -Filter "Name = 'JDownloader2.exe' OR Name = 'java.exe' OR Name = 'javaw.exe'" | Where-Object {
    ($_.ExecutablePath -and $_.ExecutablePath.StartsWith($root + '\', [StringComparison]::OrdinalIgnoreCase)) -or
    ($_.CommandLine -and $_.CommandLine.IndexOf($jdJar, [StringComparison]::OrdinalIgnoreCase) -ge 0)
})
if ($running.Count) { throw 'Bitte JDownloader zuerst ueber Datei > Beenden vollstaendig schliessen und das Skript erneut starten.' }
$state = $null
if (Test-Path -LiteralPath $statePath) { $state = Read-JsonFile $statePath }
if ($Action -eq 'Restore') {
    if (-not $state) { throw 'Keine Sicherung dieses Themes in dieser Installation gefunden.' }
    $backup = Join-Path $storage $state.Backup
    # Never restore an old program JAR over a newer JDownloader update.
    foreach ($item in @(@($jdJar,'JDownloader.jar',$state.JdHash), @($themeJar,'syntheticaBlackEye.jar',$state.ThemeHash))) {
        if ((Hash $item[0]) -eq $item[2]) { Copy-Item -LiteralPath (Join-Path $backup $item[1]) -Destination $item[0] -Force }
        else { Write-Host ('Nach einem Update unveraendert belassen: ' + $item[1]) }
    }
    Restore-OptionalFile (Join-Path $backup 'laf-original.json') $lafFile
    $gui = Read-JsonFile $guiFile
    if ($state.HadGuiTheme) { Set-Property $gui 'lookandfeeltheme' $state.OldGuiTheme }
    else { $gui.PSObject.Properties.Remove('lookandfeeltheme') }
    Write-JsonFile $guiFile $gui
    Remove-Item -LiteralPath $statePath
    Write-Host 'Vorherige Darstellung wiederhergestellt. JDownloader kann jetzt gestartet werden.'
    return
}
if (-not $JavaPath) {
    foreach ($candidate in @((Join-Path $root 'jre\bin\java.exe'), (Join-Path $root 'jre_x64\bin\java.exe'), (Join-Path $root 'jre_x86\bin\java.exe'))) {
        if (Test-Path -LiteralPath $candidate) { $JavaPath = $candidate; break }
    }
    if (-not $JavaPath -and $env:JAVA_HOME) { $candidate = Join-Path $env:JAVA_HOME 'bin\java.exe'; if (Test-Path -LiteralPath $candidate) { $JavaPath = $candidate } }
    if (-not $JavaPath) { $JavaPath = (Get-Command java.exe -ErrorAction Stop).Source }
}
$themeSource = $themeJar
$jdSource = $jdJar
$oldGui = Read-JsonFile $guiFile
$hadGuiTheme = $null -ne $oldGui.PSObject.Properties['lookandfeeltheme']
$oldGuiTheme = $null
if ($hadGuiTheme) { $oldGuiTheme = $oldGui.lookandfeeltheme }
$lafSource = $lafFile
if ($state) {
    $previousBackup = Join-Path $storage $state.Backup
    if ((Hash $themeJar) -eq $state.ThemeHash) { $themeSource = Join-Path $previousBackup 'syntheticaBlackEye.jar' }
    if ((Hash $jdJar) -eq $state.JdHash) { $jdSource = Join-Path $previousBackup 'JDownloader.jar' }
    $lafSource = Join-Path $previousBackup 'laf-original.json'
    $hadGuiTheme = $state.HadGuiTheme
    $oldGuiTheme = $state.OldGuiTheme
}
$backupName = 'backup-' + (Get-Date -Format 'yyyyMMdd-HHmmss-fff')
$backup = Join-Path $storage $backupName
New-Item -ItemType Directory -Path $backup -Force | Out-Null
Copy-Item -LiteralPath $themeSource -Destination (Join-Path $backup 'syntheticaBlackEye.jar')
Copy-Item -LiteralPath $jdSource -Destination (Join-Path $backup 'JDownloader.jar')
if (Test-Path -LiteralPath $lafSource) { Copy-Item -LiteralPath $lafSource -Destination (Join-Path $backup 'laf-original.json') }
$newTheme = Join-Path $backup 'theme-new.jar'
$newJd = Join-Path $backup 'jd-new.jar'
Invoke-ThemeTool 'RecolorTheme' (Join-Path $backup 'syntheticaBlackEye.jar') $newTheme
Invoke-ThemeTool 'ProgressColor' (Join-Path $backup 'JDownloader.jar') $newJd
$laf = Read-JsonFile $lafFile
$colors = Read-JsonFile (Join-Path $PSScriptRoot 'colors.json')
foreach ($property in $colors.PSObject.Properties) { Set-Property $laf $property.Name $property.Value }
$gui = Read-JsonFile $guiFile
Set-Property $gui 'lookandfeeltheme' 'BLACK_EYE'
# Capture the immediate state too, so a failed copy can be rolled back.
Copy-Item -LiteralPath $themeJar -Destination (Join-Path $backup 'rollback-theme.jar')
Copy-Item -LiteralPath $jdJar -Destination (Join-Path $backup 'rollback-jd.jar')
if (Test-Path -LiteralPath $lafFile) { Copy-Item -LiteralPath $lafFile -Destination (Join-Path $backup 'rollback-laf.json') }
if (Test-Path -LiteralPath $guiFile) { Copy-Item -LiteralPath $guiFile -Destination (Join-Path $backup 'rollback-gui.json') }
New-Item -ItemType Directory -Path (Split-Path $lafFile) -Force | Out-Null
try {
    Copy-Item -LiteralPath $newTheme -Destination $themeJar -Force
    Copy-Item -LiteralPath $newJd -Destination $jdJar -Force
    Write-JsonFile $lafFile $laf
    Write-JsonFile $guiFile $gui
    $newState = [pscustomobject]@{Version=1;Backup=$backupName;ThemeHash=(Hash $themeJar);JdHash=(Hash $jdJar);HadGuiTheme=$hadGuiTheme;OldGuiTheme=$oldGuiTheme}
    Write-JsonFile $statePath $newState
} catch {
    Copy-Item -LiteralPath (Join-Path $backup 'rollback-theme.jar') -Destination $themeJar -Force
    Copy-Item -LiteralPath (Join-Path $backup 'rollback-jd.jar') -Destination $jdJar -Force
    Restore-OptionalFile (Join-Path $backup 'rollback-laf.json') $lafFile
    Restore-OptionalFile (Join-Path $backup 'rollback-gui.json') $guiFile
    throw
}
foreach ($name in @('theme-new.jar','jd-new.jar','rollback-theme.jar','rollback-jd.jar','rollback-laf.json','rollback-gui.json')) {
    $temporaryFile = Join-Path $backup $name
    if (Test-Path -LiteralPath $temporaryFile) { Remove-Item -LiteralPath $temporaryFile }
}
Write-Host ''
Write-Host 'Black + Pink installiert. Pink: RGB 255, 0, 70 / #FF0046.'
Write-Host ('Sicherung: ' + $backup)
Write-Host 'JDownloader kann jetzt gestartet werden.'
