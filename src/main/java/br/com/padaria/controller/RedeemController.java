package br.com.padaria.controller;

import br.com.padaria.dao.ClientDAO;
import br.com.padaria.dao.ProductDAO;
import br.com.padaria.model.*;
import br.com.padaria.service.PointsService;

import java.sql.SQLException;
import java.util.List;

public class RedeemController {

    private final ClientDAO clientDAO = new ClientDAO();
    private final ProductDAO productDAO = new ProductDAO();

    public List<Client> listarClientes() throws SQLException {
        return clientDAO.findAll();
    }

    public List<Product> listarProdutosResgataveis() throws SQLException {
        return productDAO.findAll()
                .stream()
                .filter(Product::isRedeemable)
                .filter(p -> p.getStock() > 0)
                .filter(p -> p.getPointsCost() != null && p.getPointsCost() > 0)
                .toList();
    }

    public boolean podeResgatar(Client cliente, Product produto) {
        return PointsService.canRedeem(cliente, produto);
    }

    public String verificarResgate(Client cliente, Product produto) {
        if (!produto.isRedeemable()) {
            return "Este produto não é resgatável";
        }
        if (produto.getPointsCost() == null || produto.getPointsCost() <= 0) {
            return "Produto sem custo de pontos definido";
        }
        if (produto.getStock() <= 0) {
            return "Produto sem estoque";
        }
        if (cliente.getPoints() < produto.getPointsCost()) {
            return "Pontos insuficientes. Você possui " + cliente.getPoints() + 
                   " pontos e precisa de " + produto.getPointsCost();
        }
        return null; // Pode resgatar
    }

    public boolean tentarResgatar(Client cliente, Product produto) throws SQLException {
        // Verifica se pode resgatar
        String erro = verificarResgate(cliente, produto);
        if (erro != null) {
            throw new IllegalArgumentException(erro);
        }

        // Busca dados atualizados do banco para evitar problemas de concorrência
        Client clienteAtualizado = clientDAO.findById(cliente.getId());
        Product produtoAtualizado = productDAO.findById(produto.getId());

        if (clienteAtualizado == null) {
            throw new IllegalArgumentException("Cliente não encontrado");
        }
        if (produtoAtualizado == null) {
            throw new IllegalArgumentException("Produto não encontrado");
        }

        // Verifica novamente com dados atualizados
        if (!PointsService.canRedeem(clienteAtualizado, produtoAtualizado)) {
            throw new IllegalArgumentException("Resgate não é mais possível. Dados podem ter sido alterados");
        }

        try {
            // Inicia transação manual (idealmente seria em um método de serviço)
            int novoSaldoPontos = clienteAtualizado.getPoints() - produtoAtualizado.getPointsCost();
            int novoEstoque = produtoAtualizado.getStock() - 1;

            // Atualiza pontos do cliente
            clientDAO.updatePoints(clienteAtualizado.getId(), novoSaldoPontos);
            
            // Atualiza estoque do produto
            productDAO.updateStock(produtoAtualizado.getId(), novoEstoque);

            return true;
        } catch (Exception e) {
            throw new SQLException("Erro ao processar resgate: " + e.getMessage(), e);
        }
    }

    public Client buscarClientePorId(int id) throws SQLException {
        return clientDAO.findById(id);
    }

    public Product buscarProdutoPorId(int id) throws SQLException {
        return productDAO.findById(id);
    }
}
