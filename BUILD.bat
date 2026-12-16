@echo off
cd /d "%~dp0"
call gradlew.bat build
if errorlevel 1 (
  echo.
  echo Build fehlgeschlagen. Bitte die komplette Ausgabe kopieren.
) else (
  echo.
  echo Fertig. Die Mod liegt in build\libs
  explorer build\libs
)
pause
