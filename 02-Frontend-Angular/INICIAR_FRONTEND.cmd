@echo off
cd /d "%~dp0"
where node >nul 2>&1
if errorlevel 1 (
 echo No se encontro Node.js. Instala Node.js compatible con Angular 21.
 pause
 exit /b 1
)
if not exist "node_modules" (
 echo Instalando dependencias Angular por primera vez...
 call npm.cmd install
 if errorlevel 1 (echo Fallo npm install. & pause & exit /b 1)
)
call npm.cmd start
pause
