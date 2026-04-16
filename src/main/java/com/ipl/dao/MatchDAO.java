package com.ipl.dao;

import com.ipl.model.Match;
import com.ipl.model.Team;
import com.ipl.util.DatabaseHelper;
import com.ipl.util.Session;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MatchDAO {

    private int tid() {
        return Session.getCurrentTournament() != null ? Session.getCurrentTournament().getTournamentId() : 1;
    }

    public List<Match> getAllMatches() {
        List<Match> matches = new ArrayList<>();
        String sql = """
            SELECT m.*, t1.team_name as team1_name, t2.team_name as team2_name,
                   w.team_name as winner_name
            FROM Matches m
            JOIN Teams t1 ON m.team1_id=t1.team_id
            JOIN Teams t2 ON m.team2_id=t2.team_id
            LEFT JOIN Teams w ON m.winner_team_id=w.team_id
            WHERE m.tournament_id=?
            ORDER BY m.match_id DESC""";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tid());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) matches.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return matches;
    }

    public boolean addMatch(Match match) {
        String sql = "INSERT INTO Matches (tournament_id, team1_id, team2_id, team1_score, team2_score, team1_overs, team2_overs, winner_team_id) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tid());
            ps.setInt(2, match.getTeam1Id()); ps.setInt(3, match.getTeam2Id());
            ps.setInt(4, match.getTeam1Score()); ps.setInt(5, match.getTeam2Score());
            ps.setDouble(6, match.getTeam1Overs()); ps.setDouble(7, match.getTeam2Overs());
            if (match.getWinnerTeamId() != null) ps.setInt(8, match.getWinnerTeamId());
            else ps.setNull(8, Types.INTEGER);
            boolean ok = ps.executeUpdate() > 0;
            if (ok) updateTeamStandings(match);
            return ok;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deleteMatch(int matchId) {
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM Matches WHERE match_id=?")) {
            ps.setInt(1, matchId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private void updateTeamStandings(Match match) {
        TeamDAO teamDAO = new TeamDAO();
        Team t1 = teamDAO.getTeamById(match.getTeam1Id());
        Team t2 = teamDAO.getTeamById(match.getTeam2Id());
        if (t1 == null || t2 == null) return;

        t1.setMatchesPlayed(t1.getMatchesPlayed() + 1);
        t2.setMatchesPlayed(t2.getMatchesPlayed() + 1);

        if (match.getWinnerTeamId() != null) {
            if (match.getWinnerTeamId() == t1.getTeamId()) {
                t1.setWins(t1.getWins() + 1); t2.setLosses(t2.getLosses() + 1);
            } else {
                t2.setWins(t2.getWins() + 1); t1.setLosses(t1.getLosses() + 1);
            }
        }
        t1.setPoints(t1.getWins() * 2);
        t2.setPoints(t2.getWins() * 2);

        double t1RR = match.getTeam1Overs() > 0 ? match.getTeam1Score() / match.getTeam1Overs() : 0;
        double t2RR = match.getTeam2Overs() > 0 ? match.getTeam2Score() / match.getTeam2Overs() : 0;
        t1.setNetRunRate(Math.round((t1.getNetRunRate() + (t1RR - t2RR)) * 1000.0) / 1000.0);
        t2.setNetRunRate(Math.round((t2.getNetRunRate() + (t2RR - t1RR)) * 1000.0) / 1000.0);

        teamDAO.updateTeam(t1);
        teamDAO.updateTeam(t2);
    }

    private Match mapRow(ResultSet rs) throws SQLException {
        Match m = new Match();
        m.setMatchId(rs.getInt("match_id"));
        m.setTeam1Id(rs.getInt("team1_id")); m.setTeam2Id(rs.getInt("team2_id"));
        m.setTeam1Name(rs.getString("team1_name")); m.setTeam2Name(rs.getString("team2_name"));
        m.setTeam1Score(rs.getInt("team1_score")); m.setTeam2Score(rs.getInt("team2_score"));
        m.setTeam1Overs(rs.getDouble("team1_overs")); m.setTeam2Overs(rs.getDouble("team2_overs"));
        m.setWinnerTeamId(rs.getObject("winner_team_id") != null ? rs.getInt("winner_team_id") : null);
        m.setWinnerName(rs.getString("winner_name"));
        return m;
    }
}
