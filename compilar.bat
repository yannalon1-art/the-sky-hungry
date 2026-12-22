@echo off
cd /d "%~dp0"
echo Compilando The Sky Hungry (precisa de JDK 17 e internet)...
call gradlew.bat build
if errorlevel 1 (
  echo.
  echo A compilacao FALHOU. Copie as mensagens de erro acima.
) else (
  echo.
  echo Pronto. O arquivo TheSkyHungry-1.0.0.jar esta em build\libs
)
pause
