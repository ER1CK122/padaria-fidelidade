package br.com.padaria.controller;

import br.com.padaria.dao.ProductDAO;
import br.com.padaria.model.Product;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class ProductController {

    private final ProductDAO productDAO = new ProductDAO();

    public void addProduct(String name, String type, BigDecimal price, int stock, boolean redeemable, Integer pointsCost) throws SQLException {
        // Validações
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome do produto é obrigatório");
        }
        if (price == null || price.signum() <= 0) {
            throw new IllegalArgumentException("Preço deve ser maior que zero");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("Estoque não pode ser negativo");
        }
        if (redeemable && (pointsCost == null || pointsCost <= 0)) {
            throw new IllegalArgumentException("Produto resgatável deve ter custo em pontos maior que zero");
        }

        Product p = new Product(null, name.trim(), price, type != null ? type.trim() : "", stock, redeemable, pointsCost);
        productDAO.insert(p);
    }

    public List<Product> listProducts() throws SQLException {
        return productDAO.findAll();
    }

    public Product findProductById(int id) throws SQLException {
        return productDAO.findById(id);
    }

    public void updateProduct(Product product) throws SQLException {
        if (product.getId() == null) {
            throw new IllegalArgumentException("ID do produto é obrigatório para atualização");
        }
        productDAO.update(product);
    }

    public void deleteProduct(int id) throws SQLException {
        productDAO.delete(id);
    }

    public void updateStock(int id, int stock) throws SQLException {
        if (stock < 0) {
            throw new IllegalArgumentException("Estoque não pode ser negativo");
        }
        productDAO.updateStock(id, stock);
    }

    /**
     * Lista apenas produtos resgatáveis
     */
    public List<Product> listRedeemableProducts() throws SQLException {
        return productDAO.findAll()
                .stream()
                .filter(Product::isRedeemable)
                .filter(p -> p.getStock() > 0)
                .toList();
    }
}
