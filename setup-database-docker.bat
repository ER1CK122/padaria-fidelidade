@echo off
echo ==========================================
echo     SETUP BANCO DE DADOS - DOCKER
echo ==========================================
echo.

echo Verificando se o container PostgreSQL esta rodando...
docker ps | findstr postgres-padaria >nul
if %ERRORLEVEL% neq 0 (
    echo Container nao encontrado. Criando e iniciando...
    docker run --name postgres-padaria -e POSTGRES_PASSWORD=postgres -p 5432:5432 -d postgres:13
    echo Aguardando PostgreSQL inicializar...
    timeout /t 10 >nul
) else (
    echo Container ja esta rodando!
)

echo.
echo Criando banco de dados 'padaria'...
docker exec -it postgres-padaria psql -U postgres -c "CREATE DATABASE padaria;" 2>nul
if %ERRORLEVEL% neq 0 (
    echo Banco 'padaria' ja existe ou foi criado agora!
)

echo.
echo Executando script de tabelas...
docker cp schema.sql postgres-padaria:/schema.sql
docker exec -it postgres-padaria psql -U postgres -d padaria -f /schema.sql

echo.
echo ==========================================
echo     BANCO CONFIGURADO COM SUCESSO!
echo ==========================================
echo.
echo Dados de conexao:
echo - Host: localhost
echo - Porta: 5432
echo - Banco: padaria
echo - Usuario: postgres  
echo - Senha: postgres
echo.
echo Container Docker: postgres-padaria
echo.
pause
