package com.ipl.dao;

import com.ipl.model.User;
import com.ipl.util.DatabaseHelper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.*;

public class UserDAO {

    public boolean register(String username, String password, String fullName) {
        String sql = "INSERT INTO Users (username, password_hash, full_name) VALUES (?,?,?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim().toLowerCase());
            ps.setString(2, hash(password));
            ps.setString(3, fullName.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public User login(String username, String password) {
        String sql = "SELECT * FROM Users WHERE username=? AND password_hash=?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim().toLowerCase());
            ps.setString(2, hash(password));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return new User(rs.getInt("user_id"), rs.getString("username"), rs.getString("full_name"));
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean usernameExists(String username) {
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM Users WHERE username=?")) {
            ps.setString(1, username.trim().toLowerCase());
            return ps.executeQuery().next();
        } catch (SQLException e) { return false; }
    }

    private String hash(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { return input; }
    }
}
