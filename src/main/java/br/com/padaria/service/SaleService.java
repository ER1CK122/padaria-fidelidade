package br.com.padaria.service;

import br.com.padaria.dao.SaleDAO;
import br.com.padaria.model.Sale;
import java.sql.SQLException;
import java.util.List;

public class SaleService {

    private final SaleDAO saleDAO = new SaleDAO();

    /**
     * Registra uma venda no sistema.
     * Atualiza automaticamente estoque e pontos do cliente se a venda for paga.
     */
    public void registerSale(Sale sale) throws SQLException {
        // Validações básicas
        if (sale.getClient() == null) {
            throw new IllegalArgumentException("Cliente é obrigatório para registrar uma venda");
        }
        if (sale.getItems() == null || sale.getItems().isEmpty()) {
            throw new IllegalArgumentException("Venda deve ter pelo menos um item");
        }
        if (sale.getTotal() == null || sale.getTotal().signum() <= 0) {
            throw new IllegalArgumentException("Total da venda deve ser maior que zero");
        }

        saleDAO.insert(sale);
    }

    /**
     * Lista todas as vendas registradas.
     */
    public List<Sale> listSales() throws SQLException {
        return saleDAO.findAll();
    }

    /**
     * Busca uma venda por ID com todos os itens.
     */
    public Sale findSaleById(int id) throws SQLException {
        return saleDAO.findById(id);
    }
}
