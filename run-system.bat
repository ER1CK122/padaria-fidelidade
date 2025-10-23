@echo off
echo =========================================
echo    PADARIA FIDELIDADE - SISTEMA DE GESTAO
echo =========================================
echo.
echo Compilando o projeto...
call mvn clean compile
if %ERRORLEVEL% neq 0 (
    echo ERRO: Falha na compilacao!
    pause
    exit /b 1
)

echo.
echo Iniciando o sistema...
echo.
call mvn exec:java -Dexec.mainClass="br.com.padaria.view.MainView"

pause
