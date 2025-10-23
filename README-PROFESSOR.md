# 🎓 Padaria Fidelidade - Instruções para Professor

## ⚡ Setup Rápido com Docker (3 comandos)

**Pré-requisito:** Apenas Docker instalado

### 1. Criar container PostgreSQL
```bash
docker run --name postgres-padaria -e POSTGRES_PASSWORD=postgres -p 5432:5432 -d postgres:13
```

### 2. Configurar banco e dados
```bash
setup-database-docker.bat
```

### 3. Executar sistema
```bash
run-system.bat
```

**Pronto! Sistema rodando em**: http://localhost (interface Swing será aberta)

---

## 🎯 O que o Sistema Faz

### Funcionalidades Implementadas
- ✅ **CRUD de Produtos** (com produtos resgatáveis)
- ✅ **CRUD de Clientes** (controle de pontos)
- ✅ **Sistema de Vendas** (atualiza estoque e pontos)
- ✅ **Resgate de Pontos** (troca pontos por produtos)
- ✅ **Histórico de Compras** (consulta compras por cliente)
- ✅ **Programa de Fidelidade** (1 ponto = R$ 10,00)

### Padrão MVC Implementado
- **Model**: `src/main/java/br/com/padaria/model/`
- **View**: `src/main/java/br/com/padaria/view/`
- **Controller**: `src/main/java/br/com/padaria/controller/`
- **DAO**: `src/main/java/br/com/padaria/dao/`
- **Service**: `src/main/java/br/com/padaria/service/`

---

## 🧪 Como Testar

### Teste 1: CRUD de Produtos
1. Abra o sistema
2. Vá em **Cadastros > Produtos**
3. Adicione produtos (marque alguns como "resgatáveis")

### Teste 2: CRUD de Clientes  
1. Vá em **Cadastros > Clientes**
2. Adicione clientes com CPF

### Teste 3: Sistema de Vendas
1. Vá em **Operações > Registrar Venda**
2. Selecione cliente e produtos
3. Marque como "paga" → pontos acumulam automaticamente

### Teste 4: Resgate de Pontos
1. Vá em **Operações > Trocar Pontos**
2. Selecione cliente (com pontos) e produto resgatável
3. Confirme resgate → pontos são debitados, estoque atualizado

### Teste 5: Histórico de Compras
1. Vá em **Relatórios > Histórico de Compras**
2. Selecione um cliente da lista à esquerda
3. Veja histórico de compras, estatísticas e detalhes
4. Clique em uma venda para ver os itens comprados

---

## 💾 Verificar Dados no Banco

```bash
# Ver produtos cadastrados
docker exec -it postgres-padaria psql -U postgres -d padaria -c "SELECT id, name, price, redeemable FROM product;"

# Ver clientes e pontos
docker exec -it postgres-padaria psql -U postgres -d padaria -c "SELECT id, name, cpf, points FROM client;"

# Ver vendas realizadas
docker exec -it postgres-padaria psql -U postgres -d padaria -c "SELECT s.id, c.name, s.total, s.paid FROM sale s JOIN client c ON s.client_id = c.id;"
```

---

## 🔧 Tecnologias Utilizadas

- **Java 17** + Maven
- **PostgreSQL** (via Docker)
- **JDBC** (conexão direta)
- **Swing** (interface gráfica)
- **Padrão MVC** completo

---

## 🚨 Solução de Problemas

### Se der erro de conexão:
```bash
# Verificar se container está rodando
docker ps

# Se não estiver, iniciar
docker start postgres-padaria
```

### Para recriar do zero:
```bash
docker stop postgres-padaria
docker rm postgres-padaria
# Depois execute novamente o comando do passo 1
```

---

## ✅ Critérios Atendidos

- ✅ **Programação Orientada a Objetos** (Classes, herança, encapsulamento)
- ✅ **Padrão MVC** (Separação clara de responsabilidades)
- ✅ **Banco de Dados Relacional** (PostgreSQL com relacionamentos)
- ✅ **Interface Gráfica** (Swing com múltiplas telas)
- ✅ **CRUD Completo** (Create, Read, Update, Delete)
- ✅ **Regras de Negócio** (Programa de fidelidade)
- ✅ **Tratamento de Exceções** (Validações e error handling)
- ✅ **Transações** (Vendas atualizam múltiplas tabelas atomicamente)

**Sistema completo e funcional pronto para avaliação!** 🎯

