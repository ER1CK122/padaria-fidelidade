@echo off
echo =========================================
echo    TESTE DE CONEXAO - DOCKER
echo =========================================
echo.

echo Verificando container PostgreSQL...
docker ps | findstr postgres-padaria >nul
if %ERRORLEVEL% neq 0 (
    echo ERRO: Container PostgreSQL nao esta rodando!
    echo Execute primeiro: setup-database-docker.bat
    pause
    exit /b 1
)

echo Container PostgreSQL OK!
echo.

echo Compilando o projeto...
call mvn clean compile
if %ERRORLEVEL% neq 0 (
    echo ERRO: Falha na compilacao!
    pause
    exit /b 1
)

echo.
echo === 1. TESTANDO CONEXAO BASICA ===
call mvn exec:java -Dexec.mainClass="br.com.padaria.TestConnection"

echo.
echo === 2. TESTANDO SISTEMA COMPLETO ===
call mvn exec:java -Dexec.mainClass="br.com.padaria.MainTest"

echo.
echo === 3. TESTANDO HISTORICO DE COMPRAS ===
call mvn exec:java -Dexec.mainClass="br.com.padaria.TestHistory"

echo.
echo === 3. VERIFICANDO DADOS NO BANCO ===
echo Produtos cadastrados:
docker exec -it postgres-padaria psql -U postgres -d padaria -c "SELECT id, name, price FROM product;"

echo.
echo Clientes cadastrados:
docker exec -it postgres-padaria psql -U postgres -d padaria -c "SELECT id, name, cpf, points FROM client;"

pause
