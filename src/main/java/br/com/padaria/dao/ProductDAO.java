package br.com.padaria.dao;

import br.com.padaria.model.Product;
import java.sql.*;
import java.util.*;

public class ProductDAO {

    public void insert(Product p) throws SQLException {
        String sql = "INSERT INTO product (name, price, type, stock, redeemable, points_cost) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setBigDecimal(2, p.getPrice());
            ps.setString(3, p.getType());
            ps.setInt(4, p.getStock());
            ps.setBoolean(5, p.isRedeemable());
            if (p.getPointsCost() != null)
                ps.setInt(6, p.getPointsCost());
            else
                ps.setNull(6, Types.INTEGER);
            ps.executeUpdate();
        }
    }

    public List<Product> findAll() throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM product ORDER BY id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Product findById(int id) throws SQLException {
        String sql = "SELECT * FROM product WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public void update(Product p) throws SQLException {
        String sql = "UPDATE product SET name=?, price=?, type=?, stock=?, redeemable=?, points_cost=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setBigDecimal(2, p.getPrice());
            ps.setString(3, p.getType());
            ps.setInt(4, p.getStock());
            ps.setBoolean(5, p.isRedeemable());
            if (p.getPointsCost() != null)
                ps.setInt(6, p.getPointsCost());
            else
                ps.setNull(6, Types.INTEGER);
            ps.setInt(7, p.getId());
            ps.executeUpdate();
        }
    }

    public void updateStock(int productId, int newStock) throws SQLException {
        String sql = "UPDATE product SET stock=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newStock);
            ps.setInt(2, productId);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM product WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setPrice(rs.getBigDecimal("price"));
        p.setType(rs.getString("type"));
        p.setStock(rs.getInt("stock"));
        p.setRedeemable(rs.getBoolean("redeemable"));
        int pc = rs.getInt("points_cost");
        p.setPointsCost(rs.wasNull() ? null : pc);
        return p;
    }
}
