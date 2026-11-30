@echo off
setlocal
cd /d "%~dp0"
title Biblioteca Escolar - Comprobar equipo
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0herramientas\comprobar.ps1"
echo.
pause
