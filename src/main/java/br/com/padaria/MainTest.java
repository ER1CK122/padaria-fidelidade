package br.com.padaria;

import br.com.padaria.dao.*;
import br.com.padaria.model.*;
import br.com.padaria.service.*;

import java.math.BigDecimal;

public class MainTest {
    public static void main(String[] args) {
        try {
            System.out.println("=== TESTE DA PADARIA FIDELIDADE ===");
            
            ProductDAO pdao = new ProductDAO();
            ClientDAO cdao = new ClientDAO();
            SaleService saleService = new SaleService();

            // Testa conexão e busca dados
            System.out.println("1. Testando conexão com banco...");
            var produtos = pdao.findAll();
            var clientes = cdao.findAll();
            
            System.out.println("Produtos encontrados: " + produtos.size());
            System.out.println("Clientes encontrados: " + clientes.size());
            
            if (produtos.isEmpty() || clientes.isEmpty()) {
                System.out.println("ERRO: Execute o script schema.sql primeiro!");
                return;
            }

            // Busca cliente e produto para teste
            Client cliente = cdao.findById(1);
            Product produto = pdao.findById(1);
            
            if (cliente == null || produto == null) {
                System.out.println("ERRO: Cliente ou produto não encontrado!");
                return;
            }

            System.out.println("2. Cliente: " + cliente.getName() + " - Pontos atuais: " + cliente.getPoints());
            System.out.println("3. Produto: " + produto.getName() + " - Preço: R$ " + produto.getPrice() + " - Estoque: " + produto.getStock());

            // Monta uma venda
            Sale venda = new Sale();
            venda.setClient(cliente);
            venda.setPaid(true);

            SaleItem item = new SaleItem(null, produto, 10, produto.getPrice());
            venda.addItem(item);
            venda.setTotal(produto.getPrice().multiply(new BigDecimal(10)));

            System.out.println("4. Registrando venda de " + item.getQuantity() + " unidades de " + produto.getName());
            System.out.println("   Total: R$ " + venda.getTotal());

            // Calcula pontos esperados
            int pontosEsperados = PointsService.calculatePoints(venda.getTotal());
            System.out.println("   Pontos a ganhar: " + pontosEsperados);

            // Registra a venda
            saleService.registerSale(venda);
            System.out.println("5. Venda registrada com sucesso!");

            // Verifica atualizações
            Client clienteAtualizado = cdao.findById(cliente.getId());
            Product produtoAtualizado = pdao.findById(produto.getId());

            System.out.println("6. Resultado:");
            System.out.println("   Cliente " + clienteAtualizado.getName() + " agora tem " + clienteAtualizado.getPoints() + " pontos");
            System.out.println("   Produto " + produtoAtualizado.getName() + " agora tem " + produtoAtualizado.getStock() + " em estoque");
            
            System.out.println("=== TESTE CONCLUÍDO COM SUCESSO! ===");

        } catch (Exception e) {
            System.out.println("ERRO durante o teste:");
            e.printStackTrace();
        }
    }
}
