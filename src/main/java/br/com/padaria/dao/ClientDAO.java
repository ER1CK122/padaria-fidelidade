package br.com.padaria.dao;

import br.com.padaria.model.Client;
import java.sql.*;
import java.util.*;

public class ClientDAO {

    public void insert(Client c) throws SQLException {
        String sql = "INSERT INTO client (name, cpf, phone, points) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getCpf());
            ps.setString(3, c.getPhone());
            ps.setInt(4, c.getPoints());
            ps.executeUpdate();
        }
    }

    public List<Client> findAll() throws SQLException {
        List<Client> list = new ArrayList<>();
        String sql = "SELECT * FROM client ORDER BY id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Client findById(int id) throws SQLException {
        String sql = "SELECT * FROM client WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public Client findByCpf(String cpf) throws SQLException {
        String sql = "SELECT * FROM client WHERE cpf=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cpf);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public void update(Client c) throws SQLException {
        String sql = "UPDATE client SET name=?, cpf=?, phone=?, points=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getCpf());
            ps.setString(3, c.getPhone());
            ps.setInt(4, c.getPoints());
            ps.setInt(5, c.getId());
            ps.executeUpdate();
        }
    }

    public void updatePoints(int clientId, int newPoints) throws SQLException {
        String sql = "UPDATE client SET points=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newPoints);
            ps.setInt(2, clientId);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM client WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Client mapRow(ResultSet rs) throws SQLException {
        Client c = new Client();
        c.setId(rs.getInt("id"));
        c.setName(rs.getString("name"));
        c.setCpf(rs.getString("cpf"));
        c.setPhone(rs.getString("phone"));
        c.setPoints(rs.getInt("points"));
        return c;
    }
}
