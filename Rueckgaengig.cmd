@echo off
setlocal
cd /d "%~dp0"
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0Theme.ps1" -Action Restore %*
if errorlevel 1 echo Wiederherstellung fehlgeschlagen. Bitte die Meldung oben beachten.
pause
