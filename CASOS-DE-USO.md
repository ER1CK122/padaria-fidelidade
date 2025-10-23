# 📋 Casos de Uso - Padaria Fidelidade

## 👥 Atores

- **Funcionário da Padaria** (usuário principal do sistema)
- **Sistema de Banco de Dados** (ator secundário)

## 🎯 Diagrama de Casos de Uso

```
                    SISTEMA PADARIA FIDELIDADE
    
    ┌─────────────────────────────────────────────────────────────┐
    │                                                             │
    │  ┌──────────────────┐    ┌──────────────────┐              │
    │  │ Gerenciar        │    │ Gerenciar        │              │
    │  │ Produtos         │    │ Clientes         │              │
    │  └──────────────────┘    └──────────────────┘              │
    │           │                        │                       │
    │           │                        │                       │
    │  ┌────────▼────────┐    ┌─────────▼────────┐              │
    │  │ Cadastrar       │    │ Cadastrar        │              │
    │  │ Produto         │    │ Cliente          │              │
    │  └─────────────────┘    └──────────────────┘              │
    │                                                             │
    │  ┌─────────────────┐    ┌──────────────────┐              │
    │  │ Editar          │    │ Consultar        │              │
    │  │ Produto         │    │ Pontos Cliente   │              │
    │  └─────────────────┘    └──────────────────┘              │
    │                                                             │
    │           ┌──────────────────┐                             │
    │           │ Registrar        │                             │
    │           │ Venda            │                             │
    │           └────────┬─────────┘                             │
    │                    │                                       │
┌───┴──┐        ┌────────▼────────┐    ┌──────────────────┐     │
│Func. │◄──────►│ Processar       │◄──►│ Atualizar        │     │
│Padaria│        │ Pagamento       │    │ Estoque          │     │
└───┬──┘        └─────────────────┘    └──────────────────┘     │
    │                    │                                       │
    │           ┌────────▼────────┐    ┌──────────────────┐     │
    │           │ Acumular        │    │ Resgatar         │     │
    │           │ Pontos          │    │ Pontos           │     │
    │           └─────────────────┘    └────────┬─────────┘     │
    │                                           │               │
    │                              ┌────────────▼────────┐      │
    │                              │ Validar Pontos      │      │
    │                              │ Disponíveis         │      │
    │                              └─────────────────────┘      │
    │                                                           │
    └───────────────────────────────────────────────────────────┘
                                    │
                           ┌────────▼────────┐
                           │ Sistema Banco   │
                           │ PostgreSQL      │
                           └─────────────────┘
```

## 📚 Especificação dos Casos de Uso

### UC01 - Gerenciar Produtos
**Ator:** Funcionário da Padaria  
**Objetivo:** Manter cadastro de produtos da padaria  
**Fluxo Principal:**
1. Funcionário acessa tela de produtos
2. Sistema exibe lista de produtos cadastrados  
3. Funcionário pode:
   - Adicionar novo produto
   - Editar produto existente
   - Excluir produto
   - Atualizar estoque

**Campos do Produto:**
- Nome, preço, tipo, estoque, resgatável, custo em pontos

### UC02 - Gerenciar Clientes  
**Ator:** Funcionário da Padaria
**Objetivo:** Manter cadastro de clientes e controlar pontos
**Fluxo Principal:**
1. Funcionário acessa tela de clientes
2. Sistema exibe lista com pontos acumulados
3. Funcionário pode:
   - Cadastrar novo cliente (nome, CPF, telefone)
   - Editar dados do cliente
   - Consultar pontos acumulados

### UC03 - Registrar Venda
**Ator:** Funcionário da Padaria  
**Objetivo:** Processar venda e acumular pontos
**Fluxo Principal:**
1. Funcionário seleciona cliente
2. Adiciona produtos ao carrinho (múltiplos produtos)
3. Sistema calcula total da venda
4. Funcionário marca se venda é paga
5. Sistema:
   - Registra a venda
   - Atualiza estoque dos produtos
   - **SE venda paga:** Acumula pontos (1 ponto = R$ 10,00)

**Regra:** Pontos só são creditados para vendas pagas

### UC04 - Resgatar Pontos
**Ator:** Funcionário da Padaria
**Objetivo:** Permitir troca de pontos por produtos
**Fluxo Principal:**
1. Funcionário seleciona cliente
2. Sistema exibe produtos resgatáveis disponíveis
3. Funcionário seleciona produto para resgate
4. Sistema valida:
   - Cliente tem pontos suficientes
   - Produto tem estoque disponível
   - Produto é marcado como resgatável
5. **SE validações OK:** Sistema executa resgate:
   - Debita pontos do cliente
   - Reduz estoque do produto
   - Registra a operação

**Regras:**
- Apenas produtos marcados como "resgatáveis"
- Cliente deve ter pontos ≥ custo do produto
- Produto deve ter estoque > 0

### UC05 - Acumular Pontos (Interno)
**Ator:** Sistema
**Objetivo:** Calcular e creditarpontos automaticamente
**Fluxo:**
1. Venda é registrada como "paga"
2. Sistema calcula pontos: `floor(valor_total ÷ 10)`
3. Sistema atualiza saldo de pontos do cliente

### UC06 - Atualizar Estoque (Interno)  
**Ator:** Sistema
**Objetivo:** Manter controle automático de estoque
**Fluxo:**
1. **Na venda:** Reduz estoque pelos produtos vendidos
2. **No resgate:** Reduz estoque pelo produto resgatado
3. Sistema valida estoque antes de operações

## 🔄 Fluxos Alternativos

### UC03A - Venda Não Paga
**Fluxo:** Quando venda não é marcada como paga
- Sistema registra venda normalmente
- Atualiza estoque
- **NÃO acumula pontos** para o cliente

### UC04A - Pontos Insuficientes
**Fluxo:** Cliente não tem pontos para resgate
- Sistema exibe mensagem de erro
- Mostra pontos disponíveis vs necessários
- Cancela operação de resgate

### UC04B - Produto Sem Estoque
**Fluxo:** Produto resgatável sem estoque
- Sistema não permite seleção do produto
- Exibe apenas produtos com estoque > 0

## 🎯 Regras de Negócio Implementadas

1. **RN01:** 1 ponto = R$ 10,00 gastos
2. **RN02:** Apenas vendas pagas acumulam pontos  
3. **RN03:** Produtos resgatáveis têm "custo em pontos"
4. **RN04:** Não é possível resgatar sem estoque
5. **RN05:** CPF do cliente deve ser único
6. **RN06:** Estoque não pode ser negativo
7. **RN07:** Transações de venda são atômicas (tudo ou nada)

## 🔍 Pré e Pós-condições

### Pré-condições Gerais:
- Sistema conectado ao banco PostgreSQL
- Usuário autenticado (funcionário)

### Pós-condições:
- **Venda:** Estoque atualizado, pontos creditados (se paga)
- **Resgate:** Pontos debitados, estoque reduzido
- **Cadastros:** Dados persistidos no banco
- **Todas operações:** Log de auditoria no banco
