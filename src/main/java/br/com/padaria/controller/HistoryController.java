package br.com.padaria.controller;

import br.com.padaria.dao.ClientDAO;
import br.com.padaria.dao.SaleDAO;
import br.com.padaria.model.Client;
import br.com.padaria.model.Sale;
import br.com.padaria.service.PointsService;

import java.sql.SQLException;
import java.util.List;

public class HistoryController {

    private final ClientDAO clientDAO = new ClientDAO();
    private final SaleDAO saleDAO = new SaleDAO();

    /**
     * Lista todos os clientes para seleção no histórico
     */
    public List<Client> listarClientes() throws SQLException {
        return clientDAO.findAll();
    }

    /**
     * Busca histórico básico de compras de um cliente (sem itens detalhados)
     */
    public List<Sale> buscarHistoricoCliente(int clientId) throws SQLException {
        return saleDAO.findByClientId(clientId);
    }

    /**
     * Busca histórico completo de compras de um cliente (com todos os itens)
     */
    public List<Sale> buscarHistoricoCompletoCliente(int clientId) throws SQLException {
        return saleDAO.findByClientIdWithItems(clientId);
    }

    /**
     * Busca um cliente por ID
     */
    public Client buscarClientePorId(int clientId) throws SQLException {
        return clientDAO.findById(clientId);
    }

    /**
     * Calcula estatísticas de um cliente
     */
    public ClientStats calcularEstatisticasCliente(int clientId) throws SQLException {
        List<Sale> vendas = saleDAO.findByClientId(clientId);
        
        ClientStats stats = new ClientStats();
        stats.totalCompras = vendas.size();
        stats.totalGasto = vendas.stream()
                .map(Sale::getTotal)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        stats.totalPontosGanhos = vendas.stream()
                .filter(Sale::isPaid)
                .mapToInt(sale -> PointsService.calculatePoints(sale.getTotal()))
                .sum();
        stats.comprasPagas = (int) vendas.stream()
                .filter(Sale::isPaid)
                .count();
        
        return stats;
    }

    /**
     * Classe para estatísticas do cliente
     */
    public static class ClientStats {
        public int totalCompras;
        public java.math.BigDecimal totalGasto;
        public int totalPontosGanhos;
        public int comprasPagas;
    }
}
