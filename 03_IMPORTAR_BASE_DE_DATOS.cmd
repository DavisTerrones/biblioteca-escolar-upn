@echo off
setlocal EnableExtensions
cd /d "%~dp0"
title Biblioteca Escolar - Importar base de datos
set "SQL=%~dp003-Base-de-Datos\db_biblioteca_escolar.sql"
if not exist "%SQL%" (
  echo ERROR: No se encontro el respaldo SQL en 03-Base-de-Datos.
  goto :fin
)
set "MYSQL_EXE="
for %%G in (mysql.exe) do set "MYSQL_EXE=%%~$PATH:G"
if not defined MYSQL_EXE if exist "%ProgramFiles%\MySQL\MySQL Server 8.0\bin\mysql.exe" set "MYSQL_EXE=%ProgramFiles%\MySQL\MySQL Server 8.0\bin\mysql.exe"
if not defined MYSQL_EXE if exist "%ProgramFiles%\MySQL\MySQL Server 8.4\bin\mysql.exe" set "MYSQL_EXE=%ProgramFiles%\MySQL\MySQL Server 8.4\bin\mysql.exe"
if not defined MYSQL_EXE (
  echo ERROR: No se encontro mysql.exe.
  echo Comprueba que MySQL Server y sus herramientas esten instalados.
  goto :fin
)
echo.
echo ATENCION: Este respaldo contiene DROP TABLE IF EXISTS.
echo Si ya existe una base con ese nombre, se sustituiran sus datos.
echo Ejecuta esto SOLO en una instalacion nueva o de prueba.
echo.
set /p CONFIRM=Para continuar, escribe IMPORTAR:
if /I not "%CONFIRM%"=="IMPORTAR" (
  echo Operacion cancelada.
  goto :fin
)
echo.
echo Introduce la contrasena de root de MySQL cuando se solicite.
"%MYSQL_EXE%" --user=root --password --default-character-set=utf8mb4 < "%SQL%"
if errorlevel 1 (
  echo ERROR: Fallo la importacion. Revisa el mensaje de MySQL.
  goto :fin
)
echo.
echo Importacion terminada.
echo IMPORTANTE: Falta crear o configurar el usuario biblioteca_app.
echo Abre README.md y completa el apartado de MySQL.
:fin
echo.
pause
