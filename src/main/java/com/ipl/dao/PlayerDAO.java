package com.ipl.dao;

import com.ipl.model.Player;
import com.ipl.util.DatabaseHelper;
import com.ipl.util.Session;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PlayerDAO {

    private int tid() {
        return Session.getCurrentTournament() != null ? Session.getCurrentTournament().getTournamentId() : 1;
    }

    public List<Player> getAllPlayers() {
        List<Player> players = new ArrayList<>();
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                "SELECT p.*, t.team_name FROM Players p JOIN Teams t ON p.team_id=t.team_id " +
                "WHERE t.tournament_id=? ORDER BY p.name")) {
            ps.setInt(1, tid());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Player p = mapRow(rs);
                p.setTeamName(rs.getString("team_name"));
                players.add(p);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return players;
    }

    public List<Player> getPlayersByTeam(int teamId) {
        List<Player> players = new ArrayList<>();
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                "SELECT p.*, t.team_name FROM Players p JOIN Teams t ON p.team_id=t.team_id WHERE p.team_id=?")) {
            ps.setInt(1, teamId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Player p = mapRow(rs);
                p.setTeamName(rs.getString("team_name"));
                players.add(p);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return players;
    }

    public boolean addPlayer(Player player) {
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO Players (name, team_id, role) VALUES (?,?,?)")) {
            ps.setString(1, player.getName());
            ps.setInt(2, player.getTeamId());
            ps.setString(3, player.getRole());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updatePlayer(Player player) {
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                "UPDATE Players SET name=?, team_id=?, role=? WHERE player_id=?")) {
            ps.setString(1, player.getName());
            ps.setInt(2, player.getTeamId());
            ps.setString(3, player.getRole());
            ps.setInt(4, player.getPlayerId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deletePlayer(int playerId) {
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM Players WHERE player_id=?")) {
            ps.setInt(1, playerId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private Player mapRow(ResultSet rs) throws SQLException {
        return new Player(rs.getInt("player_id"), rs.getString("name"),
            rs.getInt("team_id"), rs.getString("role"));
    }
}
