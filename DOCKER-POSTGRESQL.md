# 🐳 PostgreSQL com Docker - Guia Completo

## ⚡ Setup Ultra Rápido (Para Professores/Avaliação)

### Comando Único - Criar Container PostgreSQL
```bash
docker run --name postgres-padaria -e POSTGRES_PASSWORD=postgres -p 5432:5432 -d postgres:13
```

**Este comando:**
- Baixa a imagem PostgreSQL 13
- Cria container chamado `postgres-padaria`  
- Define senha `postgres` para o usuário `postgres`
- Expõe a porta 5432 (padrão PostgreSQL)
- Roda em background (-d)

### Após criar o container:
```bash
# 1. Executar setup automático (cria banco + tabelas)
setup-database-docker.bat

# 2. Testar conexão
test-connection-docker.bat  

# 3. Executar sistema
run-system.bat
```

---

## 🚀 Setup Detalhado

### 1. Execute o setup automático
```bash
setup-database-docker.bat
```

### 2. Teste a conexão  
```bash
test-connection-docker.bat
```

### 3. Execute o sistema
```bash
run-system.bat
```

## 🐳 Comandos Docker Úteis

### Gerenciar Container
```bash
# Ver containers rodando
docker ps

# Iniciar container (se parou)
docker start postgres-padaria

# Parar container
docker stop postgres-padaria

# Ver logs
docker logs postgres-padaria

# Remover container (cuidado - perde dados!)
docker rm postgres-padaria
```

### Executar SQL no Container
```bash
# Conectar ao PostgreSQL
docker exec -it postgres-padaria psql -U postgres -d padaria

# Executar comando SQL direto
docker exec -it postgres-padaria psql -U postgres -d padaria -c "SELECT * FROM client;"

# Executar arquivo SQL
docker cp meu-script.sql postgres-padaria:/script.sql
docker exec -it postgres-padaria psql -U postgres -d padaria -f /script.sql
```

## 📊 Comandos SQL Úteis

### Ver dados
```bash
# Ver produtos
docker exec -it postgres-padaria psql -U postgres -d padaria -c "SELECT * FROM product;"

# Ver clientes 
docker exec -it postgres-padaria psql -U postgres -d padaria -c "SELECT * FROM client;"

# Ver vendas
docker exec -it postgres-padaria psql -U postgres -d padaria -c "SELECT * FROM sale;"
```

### Limpar dados (para testes)
```bash
# Apagar vendas
docker exec -it postgres-padaria psql -U postgres -d padaria -c "DELETE FROM sale_item; DELETE FROM sale;"

# Resetar pontos dos clientes
docker exec -it postgres-padaria psql -U postgres -d padaria -c "UPDATE client SET points = 0;"

# Resetar estoque
docker exec -it postgres-padaria psql -U postgres -d padaria -c "UPDATE product SET stock = 100;"
```

## 🔧 Configuração do Projeto

Seu arquivo `application.properties` deve estar assim:
```properties
db.url=jdbc:postgresql://localhost:5432/padaria
db.user=postgres
db.password=postgres
```

## 🚨 Solução de Problemas

### ❌ "Connection refused"
```bash
# Verificar se container está rodando
docker ps

# Se não estiver, iniciar
docker start postgres-padaria

# Se não existir, criar novamente
docker run --name postgres-padaria -e POSTGRES_PASSWORD=postgres -p 5432:5432 -d postgres:13
```

### ❌ "Container already exists"
```bash
# Remover container existente
docker rm postgres-padaria

# Ou apenas iniciar o existente
docker start postgres-padaria
```

### ❌ "Port 5432 already in use"
```bash
# Ver o que está usando a porta
netstat -an | findstr 5432

# Usar porta diferente (mude também no application.properties)
docker run --name postgres-padaria -e POSTGRES_PASSWORD=postgres -p 5433:5432 -d postgres:13
```

## 🎯 Fluxo Completo

### Primeira vez
1. `setup-database-docker.bat` - Cria container e banco
2. `test-connection-docker.bat` - Testa conexão
3. `run-system.bat` - Executa aplicação

### Próximas vezes
1. `docker start postgres-padaria` - Inicia container
2. `run-system.bat` - Executa aplicação

### Backup dos dados (opcional)
```bash
# Fazer backup
docker exec postgres-padaria pg_dump -U postgres padaria > backup-padaria.sql

# Restaurar backup  
docker exec -i postgres-padaria psql -U postgres -d padaria < backup-padaria.sql
```

## ✅ Vantagens do Docker

- ✅ Não precisa instalar PostgreSQL no sistema
- ✅ Fácil de remover/recriar 
- ✅ Isolado do sistema
- ✅ Mesma versão em qualquer máquina
- ✅ Fácil de fazer backup

**Dica**: Mantenha o container `postgres-padaria` sempre rodando enquanto desenvolve!

---

## 🎓 INSTRUÇÕES PARA PROFESSOR/AVALIAÇÃO

### ✨ Método Mais Simples (Recomendado)

**Pré-requisitos:** Apenas Docker instalado

**Passo a Passo:**
```bash
# 1. Criar container PostgreSQL (executa uma vez)
docker run --name postgres-padaria -e POSTGRES_PASSWORD=postgres -p 5432:5432 -d postgres:13

# 2. Configurar banco e tabelas
setup-database-docker.bat

# 3. Executar sistema
run-system.bat
```

### 🔍 Verificação Rápida
```bash
# Verificar se container está rodando
docker ps

# Ver dados no banco
docker exec -it postgres-padaria psql -U postgres -d padaria -c "SELECT * FROM product LIMIT 3;"
```

### 🧹 Limpeza (Opcional)
```bash
# Parar e remover container
docker stop postgres-padaria
docker rm postgres-padaria
```

### ⚠️ Importante
- **Não é necessário instalar PostgreSQL** no sistema
- Container PostgreSQL roda **isolado** via Docker
- Dados ficam **apenas no container** (remove container = perde dados)
- Sistema funciona **igual** independente do ambiente
