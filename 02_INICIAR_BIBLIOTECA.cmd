@echo off
setlocal
cd /d "%~dp0"
title Biblioteca Escolar - Iniciar sistema
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0herramientas\iniciar.ps1"
if errorlevel 1 (
  echo.
  echo No se pudo completar el inicio. Lee el mensaje anterior.
)
echo.
pause
