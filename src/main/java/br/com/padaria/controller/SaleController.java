package br.com.padaria.controller;

import br.com.padaria.dao.ClientDAO;
import br.com.padaria.dao.ProductDAO;
import br.com.padaria.service.SaleService;
import br.com.padaria.model.*;

import java.math.BigDecimal;
import java.util.List;
import java.sql.SQLException;

public class SaleController {

    private final ClientDAO clientDAO = new ClientDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final SaleService saleService = new SaleService();

    public List<Client> listarClientes() throws SQLException {
        return clientDAO.findAll();
    }

    public List<Product> listarProdutos() throws SQLException {
        return productDAO.findAll();
    }

    public Product buscarProdutoPorId(int id) throws SQLException {
        return productDAO.findById(id);
    }

    public Client buscarClientePorId(int id) throws SQLException {
        return clientDAO.findById(id);
    }

    public void registrarVenda(Client cliente, List<SaleItem> itens, boolean pago) throws Exception {
        // Validações básicas
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente é obrigatório");
        }
        if (itens == null || itens.isEmpty()) {
            throw new IllegalArgumentException("Venda deve ter pelo menos um item");
        }

        // Verifica disponibilidade de estoque
        for (SaleItem item : itens) {
            Product produto = productDAO.findById(item.getProduct().getId());
            if (produto == null) {
                throw new IllegalArgumentException("Produto não encontrado: " + item.getProduct().getName());
            }
            if (produto.getStock() < item.getQuantity()) {
                throw new IllegalArgumentException("Estoque insuficiente para " + produto.getName() + 
                                                 ". Disponível: " + produto.getStock() + 
                                                 ", Solicitado: " + item.getQuantity());
            }
        }

        // Calcula o total
        BigDecimal total = BigDecimal.ZERO;
        for (SaleItem item : itens) {
            total = total.add(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
        }

        // Monta a venda
        Sale venda = new Sale();
        venda.setClient(cliente);
        venda.setItems(itens);
        venda.setTotal(total);
        venda.setPaid(pago);

        // Registra a venda
        saleService.registerSale(venda);
    }

    public List<Sale> listarVendas() throws SQLException {
        return saleService.listSales();
    }

    public Sale buscarVendaPorId(int id) throws SQLException {
        return saleService.findSaleById(id);
    }
}
