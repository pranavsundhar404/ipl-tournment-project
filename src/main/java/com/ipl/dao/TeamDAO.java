package com.ipl.dao;

import com.ipl.model.Team;
import com.ipl.util.DatabaseHelper;
import com.ipl.util.Session;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TeamDAO {

    private int tid() {
        return Session.getCurrentTournament() != null ? Session.getCurrentTournament().getTournamentId() : 1;
    }

    public List<Team> getAllTeams() {
        List<Team> teams = new ArrayList<>();
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM Teams WHERE tournament_id=? ORDER BY points DESC, net_run_rate DESC")) {
            ps.setInt(1, tid());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) teams.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return teams;
    }

    public Team getTeamById(int id) {
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM Teams WHERE team_id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean addTeam(Team team) {
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO Teams (team_name, tournament_id) VALUES (?,?)")) {
            ps.setString(1, team.getTeamName());
            ps.setInt(2, tid());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updateTeam(Team team) {
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                "UPDATE Teams SET team_name=?, matches_played=?, wins=?, losses=?, points=?, net_run_rate=? WHERE team_id=?")) {
            ps.setString(1, team.getTeamName());
            ps.setInt(2, team.getMatchesPlayed());
            ps.setInt(3, team.getWins());
            ps.setInt(4, team.getLosses());
            ps.setInt(5, team.getPoints());
            ps.setDouble(6, team.getNetRunRate());
            ps.setInt(7, team.getTeamId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deleteTeam(int teamId) {
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM Teams WHERE team_id=?")) {
            ps.setInt(1, teamId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private Team mapRow(ResultSet rs) throws SQLException {
        return new Team(rs.getInt("team_id"), rs.getString("team_name"),
            rs.getInt("matches_played"), rs.getInt("wins"), rs.getInt("losses"),
            rs.getInt("points"), rs.getDouble("net_run_rate"));
    }
}
