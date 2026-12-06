@echo off
setlocal
cd /d "%~dp0"
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0Theme.ps1" -Action Install %*
if errorlevel 1 echo Installation fehlgeschlagen. Bitte die Meldung oben beachten.
pause
