package com.ipl.dao;

import com.ipl.model.Tournament;
import com.ipl.util.DatabaseHelper;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TournamentDAO {

    public List<Tournament> getAllTournaments() {
        List<Tournament> list = new ArrayList<>();
        String sql = "SELECT t.*, u.full_name, (SELECT COUNT(*) FROM Teams WHERE tournament_id=t.tournament_id) as tc " +
                     "FROM Tournaments t JOIN Users u ON t.created_by=u.user_id ORDER BY t.tournament_id DESC";
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int createTournament(String name, String type, int createdBy) {
        String sql = "INSERT INTO Tournaments (name, type, created_by, status) VALUES (?,?,?,'ACTIVE')";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name); ps.setString(2, type); ps.setInt(3, createdBy);
            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public Tournament getById(int id) {
        String sql = "SELECT t.*, u.full_name, (SELECT COUNT(*) FROM Teams WHERE tournament_id=t.tournament_id) as tc " +
                     "FROM Tournaments t JOIN Users u ON t.created_by=u.user_id WHERE t.tournament_id=?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean deleteTournament(int id) {
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM Tournaments WHERE tournament_id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private Tournament mapRow(ResultSet rs) throws SQLException {
        return new Tournament(rs.getInt("tournament_id"), rs.getString("name"),
            rs.getString("type"), rs.getInt("created_by"),
            rs.getString("full_name"), rs.getInt("tc"), rs.getString("status"));
    }
}
