package br.com.padaria;

import br.com.padaria.dao.*;
import br.com.padaria.model.*;
import br.com.padaria.service.*;
import br.com.padaria.controller.HistoryController;

import java.math.BigDecimal;
import java.util.List;

public class TestHistory {
    public static void main(String[] args) {
        try {
            System.out.println("=== TESTE DO HISTÓRICO DE COMPRAS ===");
            
            ProductDAO pdao = new ProductDAO();
            ClientDAO cdao = new ClientDAO();
            SaleService saleService = new SaleService();
            HistoryController historyController = new HistoryController();

            // Busca dados existentes
            List<Client> clientes = cdao.findAll();
            List<Product> produtos = pdao.findAll();
            
            if (clientes.isEmpty() || produtos.isEmpty()) {
                System.out.println("ERRO: Execute o schema.sql primeiro para ter dados de teste!");
                return;
            }

            System.out.println("1. Clientes disponíveis:");
            for (Client c : clientes) {
                System.out.println("   - " + c.getName() + " (ID: " + c.getId() + ", Pontos: " + c.getPoints() + ")");
            }

            // Fazer algumas vendas de teste para criar histórico
            Client cliente1 = clientes.get(0);
            Client cliente2 = clientes.size() > 1 ? clientes.get(1) : cliente1;
            
            System.out.println("\n2. Criando vendas de teste...");
            
            // Venda 1 para cliente 1
            criarVendaTeste(saleService, cliente1, produtos.get(0), 5, true);
            System.out.println("   Venda 1 criada para " + cliente1.getName());
            
            // Venda 2 para cliente 1 
            if (produtos.size() > 1) {
                criarVendaTeste(saleService, cliente1, produtos.get(1), 2, false);
                System.out.println("   Venda 2 criada para " + cliente1.getName());
            }
            
            // Venda 3 para cliente 2
            criarVendaTeste(saleService, cliente2, produtos.get(0), 3, true);
            System.out.println("   Venda 3 criada para " + cliente2.getName());

            System.out.println("\n3. Testando histórico de compras...");
            
            // Testar histórico do cliente 1
            List<Sale> historico1 = historyController.buscarHistoricoCliente(cliente1.getId());
            System.out.println("\nHistórico de " + cliente1.getName() + ":");
            System.out.println("   Total de compras: " + historico1.size());
            
            for (Sale sale : historico1) {
                System.out.println("   - Venda ID " + sale.getId() + ": R$ " + sale.getTotal() + 
                                 " (" + (sale.isPaid() ? "PAGA" : "NÃO PAGA") + ")");
            }
            
            // Testar histórico completo com itens
            System.out.println("\n4. Testando histórico detalhado...");
            List<Sale> historicoCompleto = historyController.buscarHistoricoCompletoCliente(cliente1.getId());
            
            for (Sale sale : historicoCompleto) {
                System.out.println("\nVenda ID " + sale.getId() + ":");
                System.out.println("   Cliente: " + sale.getClient().getName());
                System.out.println("   Total: R$ " + sale.getTotal());
                System.out.println("   Status: " + (sale.isPaid() ? "PAGA" : "NÃO PAGA"));
                System.out.println("   Itens:");
                
                for (SaleItem item : sale.getItems()) {
                    System.out.println("     - " + item.getProduct().getName() + 
                                     " (Qtd: " + item.getQuantity() + 
                                     ", Preço Unit: R$ " + item.getUnitPrice() + 
                                     ", Subtotal: R$ " + item.getSubtotal() + ")");
                }
            }
            
            // Testar estatísticas
            System.out.println("\n5. Testando estatísticas do cliente...");
            HistoryController.ClientStats stats = historyController.calcularEstatisticasCliente(cliente1.getId());
            System.out.println("Estatísticas de " + cliente1.getName() + ":");
            System.out.println("   - Total de compras: " + stats.totalCompras);
            System.out.println("   - Compras pagas: " + stats.comprasPagas);
            System.out.println("   - Total gasto: R$ " + stats.totalGasto);
            System.out.println("   - Total de pontos ganhos: " + stats.totalPontosGanhos);
            
            System.out.println("\n=== TESTE DO HISTÓRICO CONCLUÍDO COM SUCESSO! ===");
            System.out.println("Agora execute o sistema e vá em 'Relatórios > Histórico de Compras' para ver a interface!");

        } catch (Exception e) {
            System.out.println("ERRO durante o teste:");
            e.printStackTrace();
        }
    }
    
    private static void criarVendaTeste(SaleService saleService, Client cliente, Product produto, int quantidade, boolean pago) throws Exception {
        Sale venda = new Sale();
        venda.setClient(cliente);
        venda.setPaid(pago);

        SaleItem item = new SaleItem(null, produto, quantidade, produto.getPrice());
        venda.addItem(item);
        venda.setTotal(produto.getPrice().multiply(new BigDecimal(quantidade)));

        saleService.registerSale(venda);
    }
}
