# Padaria Fidelidade - Sistema de Gestão

Sistema de gestão para padaria com programa de fidelidade desenvolvido em Java com interface Swing e banco PostgreSQL.

## ⚡ Setup Rápido com Docker (Recomendado)

**Pré-requisito:** Apenas Docker instalado

```bash
# 1. Criar container PostgreSQL
docker run --name postgres-padaria -e POSTGRES_PASSWORD=postgres -p 5432:5432 -d postgres:13

# 2. Configurar banco e tabelas
setup-database-docker.bat

# 3. Executar sistema
run-system.bat
```

**📖 Para instruções detalhadas, veja:** `README-PROFESSOR.md` ou `DOCKER-POSTGRESQL.md`

---

## 🏗️ Tecnologias Utilizadas

- **Java 17** - Linguagem de programação
- **Maven** - Gerenciamento de dependências e build
- **PostgreSQL** - Banco de dados relacional
- **JDBC** - Conexão com banco de dados
- **Swing** - Interface gráfica
- **Padrão MVC** - Arquitetura Model-View-Controller

## 📋 Funcionalidades

### 🎯 Programa de Fidelidade
- **1 ponto a cada R$ 10,00** em compras pagas
- Produtos resgatáveis com pontos acumulados
- Controle automático de estoque e pontos

### 📊 Gestão de Produtos
- Cadastro, edição e exclusão de produtos
- Controle de estoque
- Definição de produtos resgatáveis com custo em pontos
- Categorização por tipo

### 👥 Gestão de Clientes
- Cadastro de clientes com CPF único
- Acompanhamento de pontos de fidelidade
- Histórico automático de acúmulo de pontos

### 💰 Sistema de Vendas
- Registro de vendas com múltiplos produtos
- Validação de estoque
- Atualização automática de pontos para vendas pagas
- Cálculo automático de totais

### 🎁 Resgate de Pontos
- Interface para troca de pontos por produtos
- Validação de saldo e disponibilidade
- Atualização automática de estoque e pontos

## 🚀 Como Executar

### Pré-requisitos

1. **Java 17** ou superior instalado
2. **Maven** instalado
3. **PostgreSQL** instalado e rodando
4. Banco de dados `padaria` criado

### Passo a Passo

1. **Clone ou baixe o projeto**
   ```bash
   cd padaria-fidelidade
   ```

2. **Configure o banco de dados**
   - Crie o banco `padaria` no PostgreSQL:
     ```sql
     CREATE DATABASE padaria;
     ```
   - Execute o script `schema.sql` no banco criado
   - Configure as credenciais em `src/main/resources/application.properties`

3. **Compile o projeto**
   ```bash
   mvn clean compile
   ```

4. **Teste a conexão (opcional)**
   ```bash
   mvn exec:java -Dexec.mainClass="br.com.padaria.MainTest"
   ```

5. **Execute o sistema principal**
   ```bash
   mvn exec:java -Dexec.mainClass="br.com.padaria.view.MainView"
   ```

## 📁 Estrutura do Projeto

```
src/main/java/br/com/padaria/
├── model/              # Entidades do sistema
│   ├── Client.java     # Cliente
│   ├── Product.java    # Produto  
│   ├── Sale.java       # Venda
│   └── SaleItem.java   # Item da venda
├── dao/                # Acesso a dados
│   ├── DBConnection.java
│   ├── ClientDAO.java
│   ├── ProductDAO.java
│   └── SaleDAO.java
├── service/            # Regras de negócio
│   ├── PointsService.java
│   └── SaleService.java
├── controller/         # Controladores MVC
│   ├── ClientController.java
│   ├── ProductController.java
│   ├── SaleController.java
│   └── RedeemController.java
├── view/               # Interface Swing
│   ├── MainView.java   # Tela principal
│   ├── ClientView.java # CRUD clientes
│   ├── ProductView.java # CRUD produtos
│   ├── SaleView.java   # Registrar vendas
│   └── RedeemView.java # Trocar pontos
└── MainTest.java       # Teste básico
```

## 🎮 Como Usar

### 1. Cadastro Inicial
- Abra o sistema pela tela principal
- Vá em **Cadastros > Produtos** para adicionar produtos
- Vá em **Cadastros > Clientes** para adicionar clientes

### 2. Configurar Produtos Resgatáveis
- Na tela de produtos, marque produtos como "Resgatável"
- Defina o custo em pontos para cada produto resgatável

### 3. Registrar Vendas
- Vá em **Operações > Registrar Venda**
- Selecione cliente e produtos
- Marque como "paga" para acumular pontos
- Finalize a venda

### 4. Resgatar Pontos
- Vá em **Operações > Trocar Pontos**
- Selecione cliente e produto resgatável
- Confirme o resgate

## 🔧 Configuração do Banco

O arquivo `src/main/resources/application.properties` contém as configurações:

```properties
db.url=jdbc:postgresql://localhost:5432/padaria
db.user=seu_usuario
db.password=sua_senha
```

## 📊 Regras de Negócio

### Pontos de Fidelidade
- Acúmulo: 1 ponto para cada R$ 10,00 (valor floor)
- Apenas vendas **pagas** acumulam pontos
- Pontos são creditados automaticamente na finalização da venda

### Resgate de Pontos
- Apenas produtos marcados como "resgatáveis"
- Produtos devem ter estoque disponível
- Cliente deve ter pontos suficientes
- Estoque e pontos são atualizados automaticamente

### Controle de Estoque
- Estoque é reduzido automaticamente nas vendas
- Validação de disponibilidade antes da venda
- Produtos sem estoque não aparecem no resgate

## 🐛 Solução de Problemas

### Erro de Conexão com Banco
- Verifique se o PostgreSQL está rodando
- Confirme as credenciais em `application.properties`
- Certifique-se de que o banco `padaria` existe

### Erro "Classe não encontrada"
- Execute `mvn clean compile` antes de rodar
- Verifique se o Java 17+ está instalado

### Interface não abre
- Verifique se há ambiente gráfico disponível
- Em servidores, pode ser necessário configurar X11

## 👨‍💻 Desenvolvimento

Este projeto utiliza o padrão MVC (Model-View-Controller):

- **Model**: Entidades de negócio (Client, Product, Sale, SaleItem)
- **View**: Interface Swing (MainView, ProductView, etc.)
- **Controller**: Lógica de controle e validação
- **DAO**: Acesso aos dados do PostgreSQL
- **Service**: Regras de negócio e operações complexas

O sistema é totalmente funcional e pronto para demonstração em apresentações acadêmicas ou comerciais.
