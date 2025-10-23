package br.com.padaria.dao;

import br.com.padaria.model.*;
import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class SaleDAO {

    public void insert(Sale sale) throws SQLException {
        String saleSql = "INSERT INTO sale (client_id, total, paid) VALUES (?, ?, ?) RETURNING id";
        String itemSql = "INSERT INTO sale_item (sale_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
        String stockSql = "UPDATE product SET stock = stock - ? WHERE id = ?";
        String pointsSql = "UPDATE client SET points = points + ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement psSale = conn.prepareStatement(saleSql);
                 PreparedStatement psItem = conn.prepareStatement(itemSql);
                 PreparedStatement psStock = conn.prepareStatement(stockSql);
                 PreparedStatement psPoints = conn.prepareStatement(pointsSql)) {

                // Insere venda
                psSale.setInt(1, sale.getClient().getId());
                psSale.setBigDecimal(2, sale.getTotal());
                psSale.setBoolean(3, sale.isPaid());

                ResultSet rs = psSale.executeQuery();
                if (rs.next()) sale.setId(rs.getInt(1));

                // Itens
                for (SaleItem item : sale.getItems()) {
                    psItem.setInt(1, sale.getId());
                    psItem.setInt(2, item.getProduct().getId());
                    psItem.setInt(3, item.getQuantity());
                    psItem.setBigDecimal(4, item.getUnitPrice());
                    psItem.addBatch();

                    // Atualiza estoque
                    psStock.setInt(1, item.getQuantity());
                    psStock.setInt(2, item.getProduct().getId());
                    psStock.addBatch();
                }

                psItem.executeBatch();
                psStock.executeBatch();

                // Atualiza pontos se pago
                if (sale.isPaid()) {
                    int points = sale.getTotal().divide(new BigDecimal("10")).intValue();
                    psPoints.setInt(1, points);
                    psPoints.setInt(2, sale.getClient().getId());
                    psPoints.executeUpdate();
                }

                conn.commit();

            } catch (Exception e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<Sale> findAll() throws SQLException {
        List<Sale> sales = new ArrayList<>();
        String sql = "SELECT s.*, c.name as client_name, c.cpf, c.phone, c.points " +
                    "FROM sale s JOIN client c ON s.client_id = c.id ORDER BY s.created_at DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                Sale sale = new Sale();
                sale.setId(rs.getInt("id"));
                sale.setTotal(rs.getBigDecimal("total"));
                sale.setPaid(rs.getBoolean("paid"));
                sale.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                
                Client client = new Client();
                client.setId(rs.getInt("client_id"));
                client.setName(rs.getString("client_name"));
                client.setCpf(rs.getString("cpf"));
                client.setPhone(rs.getString("phone"));
                client.setPoints(rs.getInt("points"));
                sale.setClient(client);
                
                sales.add(sale);
            }
        }
        return sales;
    }

    public Sale findById(int id) throws SQLException {
        String saleSql = "SELECT s.*, c.name as client_name, c.cpf, c.phone, c.points " +
                        "FROM sale s JOIN client c ON s.client_id = c.id WHERE s.id = ?";
        String itemsSql = "SELECT si.*, p.name as product_name, p.price, p.type, p.stock, p.redeemable, p.points_cost " +
                         "FROM sale_item si JOIN product p ON si.product_id = p.id WHERE si.sale_id = ?";

        Sale sale = null;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement psSale = conn.prepareStatement(saleSql);
             PreparedStatement psItems = conn.prepareStatement(itemsSql)) {
            
            psSale.setInt(1, id);
            try (ResultSet rs = psSale.executeQuery()) {
                if (rs.next()) {
                    sale = new Sale();
                    sale.setId(rs.getInt("id"));
                    sale.setTotal(rs.getBigDecimal("total"));
                    sale.setPaid(rs.getBoolean("paid"));
                    sale.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    
                    Client client = new Client();
                    client.setId(rs.getInt("client_id"));
                    client.setName(rs.getString("client_name"));
                    client.setCpf(rs.getString("cpf"));
                    client.setPhone(rs.getString("phone"));
                    client.setPoints(rs.getInt("points"));
                    sale.setClient(client);
                }
            }
            
            if (sale != null) {
                psItems.setInt(1, id);
                try (ResultSet rs = psItems.executeQuery()) {
                    while (rs.next()) {
                        SaleItem item = new SaleItem();
                        item.setId(rs.getInt("id"));
                        item.setQuantity(rs.getInt("quantity"));
                        item.setUnitPrice(rs.getBigDecimal("unit_price"));
                        
                        Product product = new Product();
                        product.setId(rs.getInt("product_id"));
                        product.setName(rs.getString("product_name"));
                        product.setPrice(rs.getBigDecimal("price"));
                        product.setType(rs.getString("type"));
                        product.setStock(rs.getInt("stock"));
                        product.setRedeemable(rs.getBoolean("redeemable"));
                        int pc = rs.getInt("points_cost");
                        product.setPointsCost(rs.wasNull() ? null : pc);
                        item.setProduct(product);
                        
                        sale.addItem(item);
                    }
                }
            }
        }
        return sale;
    }

    /**
     * Busca todas as vendas de um cliente específico, ordenadas por data (mais recente primeiro)
     */
    public List<Sale> findByClientId(int clientId) throws SQLException {
        List<Sale> sales = new ArrayList<>();
        String sql = "SELECT s.*, c.name as client_name, c.cpf, c.phone, c.points " +
                    "FROM sale s JOIN client c ON s.client_id = c.id " +
                    "WHERE s.client_id = ? ORDER BY s.created_at DESC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Sale sale = new Sale();
                    sale.setId(rs.getInt("id"));
                    sale.setTotal(rs.getBigDecimal("total"));
                    sale.setPaid(rs.getBoolean("paid"));
                    sale.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    
                    Client client = new Client();
                    client.setId(rs.getInt("client_id"));
                    client.setName(rs.getString("client_name"));
                    client.setCpf(rs.getString("cpf"));
                    client.setPhone(rs.getString("phone"));
                    client.setPoints(rs.getInt("points"));
                    sale.setClient(client);
                    
                    sales.add(sale);
                }
            }
        }
        return sales;
    }

    /**
     * Busca vendas com seus itens detalhados para um cliente específico
     */
    public List<Sale> findByClientIdWithItems(int clientId) throws SQLException {
        List<Sale> sales = findByClientId(clientId);
        
        // Para cada venda, buscar os itens
        String itemsSql = "SELECT si.*, p.name as product_name, p.price, p.type, p.stock, p.redeemable, p.points_cost " +
                         "FROM sale_item si JOIN product p ON si.product_id = p.id WHERE si.sale_id = ? ORDER BY si.id";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement psItems = conn.prepareStatement(itemsSql)) {
            
            for (Sale sale : sales) {
                psItems.setInt(1, sale.getId());
                try (ResultSet rs = psItems.executeQuery()) {
                    while (rs.next()) {
                        SaleItem item = new SaleItem();
                        item.setId(rs.getInt("id"));
                        item.setQuantity(rs.getInt("quantity"));
                        item.setUnitPrice(rs.getBigDecimal("unit_price"));
                        
                        Product product = new Product();
                        product.setId(rs.getInt("product_id"));
                        product.setName(rs.getString("product_name"));
                        product.setPrice(rs.getBigDecimal("price"));
                        product.setType(rs.getString("type"));
                        product.setStock(rs.getInt("stock"));
                        product.setRedeemable(rs.getBoolean("redeemable"));
                        int pc = rs.getInt("points_cost");
                        product.setPointsCost(rs.wasNull() ? null : pc);
                        item.setProduct(product);
                        
                        sale.addItem(item);
                    }
                }
            }
        }
        
        return sales;
    }
}
