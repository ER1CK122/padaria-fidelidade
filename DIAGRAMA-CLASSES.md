# 📊 Diagrama de Classes - Padaria Fidelidade

## 🎯 Estrutura MVC Implementada

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│      VIEW       │    │   CONTROLLER    │    │      MODEL      │
│                 │    │                 │    │                 │
    │  MainView       │◄──►│ ProductController│◄──►│    Product      │
    │  ProductView    │    │ ClientController │    │    Client       │
    │  ClientView     │    │ SaleController   │    │    Sale         │
    │  SaleView       │    │ RedeemController │    │    SaleItem     │
    │  RedeemView     │    │ HistoryController│    │                 │
    │  HistoryView    │    │                 │    │                 │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                                 │                        │
                                 ▼                        ▼
                       ┌─────────────────┐    ┌─────────────────┐
                       │    SERVICE      │    │      DAO        │
                       │                 │    │                 │
                       │  PointsService  │    │   ProductDAO    │
                       │  SaleService    │    │   ClientDAO     │
                       │                 │    │   SaleDAO       │
                       │                 │    │   DBConnection  │
                       └─────────────────┘    └─────────────────┘
```

## 📋 Classes do Model

### Product
```java
class Product {
    - Integer id
    - String name
    - BigDecimal price
    - String type
    - int stock
    - boolean redeemable
    - Integer pointsCost
    
    + getId(): Integer
    + setName(String): void
    + isRedeemable(): boolean
    // ... outros getters/setters
}
```

### Client
```java
class Client {
    - Integer id
    - String name
    - String cpf
    - String phone
    - int points
    
    + getId(): Integer
    + getName(): String
    + getPoints(): int
    + setPoints(int): void
    // ... outros getters/setters
}
```

### Sale
```java
class Sale {
    - Integer id
    - Client client
    - BigDecimal total
    - boolean paid
    - LocalDateTime createdAt
    - List<SaleItem> items
    
    + addItem(SaleItem): void
    + getTotal(): BigDecimal
    + isPaid(): boolean
    // ... outros métodos
}
```

### SaleItem
```java
class SaleItem {
    - Integer id
    - Product product
    - int quantity
    - BigDecimal unitPrice
    
    + getSubtotal(): BigDecimal
    // ... outros getters/setters
}
```

## 🎮 Controllers

### ProductController
```java
class ProductController {
    - ProductDAO productDAO
    
    + addProduct(String, String, BigDecimal, int, boolean, Integer): void
    + listProducts(): List<Product>
    + updateProduct(Product): void
    + deleteProduct(int): void
    + updateStock(int, int): void
}
```

### SaleController  
```java
class SaleController {
    - ClientDAO clientDAO
    - ProductDAO productDAO
    - SaleService saleService
    
    + registrarVenda(Client, List<SaleItem>, boolean): void
    + listarClientes(): List<Client>
    + listarProdutos(): List<Product>
}
```

### HistoryController
```java
class HistoryController {
    - ClientDAO clientDAO
    - SaleDAO saleDAO
    
    + listarClientes(): List<Client>
    + buscarHistoricoCliente(int): List<Sale>
    + buscarHistoricoCompletoCliente(int): List<Sale>
    + calcularEstatisticasCliente(int): ClientStats
    + buscarClientePorId(int): Client
}
```

## 💾 DAOs

### ProductDAO
```java
class ProductDAO {
    + insert(Product): void
    + findAll(): List<Product>
    + findById(int): Product
    + update(Product): void
    + updateStock(int, int): void
    + delete(int): void
}
```

### SaleDAO
```java
class SaleDAO {
    + insert(Sale): void
    + findAll(): List<Sale>
    + findById(int): Sale
    + findByClientId(int): List<Sale>
    + findByClientIdWithItems(int): List<Sale>
    
    // Executa transação completa:
    // - Insere venda
    // - Insere itens
    // - Atualiza estoque
    // - Atualiza pontos (se pago)
    
    // Métodos específicos para histórico:
    // - Busca vendas por cliente
    // - Inclui itens detalhados das vendas
}
```

## 🖥️ Views (Swing)

### MainView
- Menu principal
- Navegação entre telas
- Informações do sistema

### ProductView
- Formulário de cadastro de produtos  
- Tabela de produtos
- Operações CRUD

### ClientView
- Formulário de cadastro de clientes
- Tabela de clientes com pontos
- Operações CRUD

### SaleView
- Seleção de cliente
- Carrinho de produtos
- Finalização de venda

### RedeemView
- Seleção de cliente e produto resgatável
- Validação de pontos
- Confirmação de resgate

### HistoryView
- Lista de clientes (lado esquerdo)
- Histórico de compras do cliente selecionado
- Estatísticas do cliente (total gasto, pontos ganhos)
- Detalhes da venda selecionada (produtos comprados)

## 🔧 Services

### PointsService
```java
class PointsService {
    + calculatePoints(BigDecimal): int      // 1 ponto = R$ 10
    + canRedeem(Client, Product): boolean   // Valida resgate
}
```

### SaleService
```java
class SaleService {
    + registerSale(Sale): void    // Coordena registro de venda
    + listSales(): List<Sale>
}
```

## 🔗 Relacionamentos

```
Client 1────────* Sale
         │
         └────────* Points (acumulados)

Sale 1──────────* SaleItem
         │
         └──────────* Product (via SaleItem)

Product ────────* SaleItem
        │
        └────────* Redeemable Products (pointsCost)
```

## 📊 Banco de Dados

```sql
product (id, name, price, type, stock, redeemable, points_cost)
client (id, name, cpf, phone, points)  
sale (id, client_id, total, paid, created_at)
sale_item (id, sale_id, product_id, quantity, unit_price)
```

**Relacionamentos:**
- `sale.client_id → client.id`
- `sale_item.sale_id → sale.id`  
- `sale_item.product_id → product.id`
