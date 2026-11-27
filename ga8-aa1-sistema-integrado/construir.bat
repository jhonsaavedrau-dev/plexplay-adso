@echo off
rem Construye el sistema integrado del panel docente de PLEX PLAY:
rem 1) compila el front-end React dentro de backend\src\main\resources\static
rem 2) corre las pruebas y empaqueta todo en un solo JAR ejecutable
setlocal
cd /d "%~dp0frontend" || exit /b 1
call npm ci || exit /b 1
call npm run build || exit /b 1
cd /d "%~dp0backend" || exit /b 1
call mvn -B package || exit /b 1
echo.
echo Listo: backend\target\plexplay-panel-docente-1.0.0.jar
echo Ejecutar con: java -jar backend\target\plexplay-panel-docente-1.0.0.jar
