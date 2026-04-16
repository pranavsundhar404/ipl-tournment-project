package com.ipl.dao;

import com.ipl.model.MatchStat;
import com.ipl.util.DatabaseHelper;
import com.ipl.util.Session;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StatsDAO {

    private int tid() {
        return Session.getCurrentTournament() != null ? Session.getCurrentTournament().getTournamentId() : 1;
    }

    public List<MatchStat> getAllStats() {
        List<MatchStat> stats = new ArrayList<>();
        String sql = "SELECT s.*, p.name as player_name FROM Stats s " +
            "JOIN Players p ON s.player_id=p.player_id " +
            "JOIN Teams t ON p.team_id=t.team_id WHERE t.tournament_id=?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tid());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) stats.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return stats;
    }

    public boolean addStat(MatchStat stat) {
        String sql = "INSERT INTO Stats (player_id, match_id, runs, balls, wickets, overs, runs_conceded, ball_speed, six_distance) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stat.getPlayerId());
            if (stat.getMatchId() != null) ps.setInt(2, stat.getMatchId()); else ps.setNull(2, Types.INTEGER);
            ps.setInt(3, stat.getRuns()); ps.setInt(4, stat.getBalls());
            ps.setInt(5, stat.getWickets()); ps.setDouble(6, stat.getOvers());
            ps.setInt(7, stat.getRunsConceded()); ps.setDouble(8, stat.getBallSpeed());
            ps.setDouble(9, stat.getSixDistance());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updateStat(MatchStat stat) {
        String sql = "UPDATE Stats SET player_id=?, match_id=?, runs=?, balls=?, wickets=?, overs=?, runs_conceded=?, ball_speed=?, six_distance=? WHERE stat_id=?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, stat.getPlayerId());
            if (stat.getMatchId() != null) ps.setInt(2, stat.getMatchId()); else ps.setNull(2, Types.INTEGER);
            ps.setInt(3, stat.getRuns()); ps.setInt(4, stat.getBalls());
            ps.setInt(5, stat.getWickets()); ps.setDouble(6, stat.getOvers());
            ps.setInt(7, stat.getRunsConceded()); ps.setDouble(8, stat.getBallSpeed());
            ps.setDouble(9, stat.getSixDistance()); ps.setInt(10, stat.getStatId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean deleteStat(int statId) {
        String sql = "DELETE FROM Stats WHERE stat_id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, statId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    // === STATISTICS QUERIES — single (legacy) ===

    /** Orange Cap: Highest total runs */
    public MatchStat getOrangeCapHolder() {
        return queryTop5OrangeCap().stream().findFirst().orElse(null);
    }
    /** Purple Cap: Highest wickets */
    public MatchStat getPurpleCapHolder() {
        return queryTop5PurpleCap().stream().findFirst().orElse(null);
    }
    /** Longest Six */
    public MatchStat getLongestSix() {
        return queryTop5LongestSix().stream().findFirst().orElse(null);
    }
    /** Fastest Ball */
    public MatchStat getFastestBall() {
        return queryTop5FastestBall().stream().findFirst().orElse(null);
    }
    /** Most Economical Bowler */
    public MatchStat getMostEconomicalBowler() {
        return queryTop5Economy().stream().findFirst().orElse(null);
    }
    /** Highest Strike Rate */
    public MatchStat getHighestStrikeRate() {
        return queryTop5StrikeRate().stream().findFirst().orElse(null);
    }

    // === TOP-5 LIST QUERIES ===

    public List<MatchStat> getStatsByTeam(int teamId) {
        return queryList("SELECT s.*, p.name as player_name, 0 as innings, 0 as not_outs FROM Stats s JOIN Players p ON s.player_id=p.player_id WHERE p.team_id=" + teamId);
    }

    private String withTid(String base) {
        return base + " AND t.tournament_id=" + tid();
    }

    public List<MatchStat> queryTop5OrangeCap() {
        return queryList("SELECT p.player_id, p.name as player_name, SUM(s.runs) as runs, SUM(s.balls) as balls, 0 as wickets, 0.0 as overs, 0 as runs_conceded, 0.0 as ball_speed, 0.0 as six_distance, 0 as stat_id, NULL as match_id, COUNT(DISTINCT s.match_id) as innings, 0 as not_outs FROM Stats s JOIN Players p ON s.player_id=p.player_id JOIN Teams t ON p.team_id=t.team_id WHERE t.tournament_id=" + tid() + " GROUP BY p.player_id ORDER BY runs DESC LIMIT 5");
    }
    public List<MatchStat> queryTop5PurpleCap() {
        return queryList("SELECT p.player_id, p.name as player_name, 0 as runs, 0 as balls, SUM(s.wickets) as wickets, SUM(s.overs) as overs, SUM(s.runs_conceded) as runs_conceded, 0.0 as ball_speed, 0.0 as six_distance, 0 as stat_id, NULL as match_id, 0 as innings, 0 as not_outs FROM Stats s JOIN Players p ON s.player_id=p.player_id JOIN Teams t ON p.team_id=t.team_id WHERE t.tournament_id=" + tid() + " GROUP BY p.player_id ORDER BY wickets DESC LIMIT 5");
    }
    public List<MatchStat> queryTop5LongestSix() {
        return queryList("SELECT s.*, p.name as player_name, 0 as innings, 0 as not_outs FROM Stats s JOIN Players p ON s.player_id=p.player_id JOIN Teams t ON p.team_id=t.team_id WHERE s.six_distance > 0 AND t.tournament_id=" + tid() + " ORDER BY s.six_distance DESC LIMIT 5");
    }
    public List<MatchStat> queryTop5FastestBall() {
        return queryList("SELECT s.*, p.name as player_name, 0 as innings, 0 as not_outs FROM Stats s JOIN Players p ON s.player_id=p.player_id JOIN Teams t ON p.team_id=t.team_id WHERE s.ball_speed > 0 AND t.tournament_id=" + tid() + " ORDER BY s.ball_speed DESC LIMIT 5");
    }
    public List<MatchStat> queryTop5Economy() {
        return queryList("SELECT p.player_id, p.name as player_name, 0 as runs, 0 as balls, SUM(s.wickets) as wickets, SUM(s.overs) as overs, SUM(s.runs_conceded) as runs_conceded, 0.0 as ball_speed, 0.0 as six_distance, 0 as stat_id, NULL as match_id, 0 as innings, 0 as not_outs FROM Stats s JOIN Players p ON s.player_id=p.player_id JOIN Teams t ON p.team_id=t.team_id WHERE t.tournament_id=" + tid() + " GROUP BY p.player_id HAVING SUM(s.overs) >= 1 ORDER BY (CAST(SUM(s.runs_conceded) AS REAL)/SUM(s.overs)) ASC LIMIT 5");
    }
    public List<MatchStat> queryTop5StrikeRate() {
        return queryList("SELECT p.player_id, p.name as player_name, SUM(s.runs) as runs, SUM(s.balls) as balls, 0 as wickets, 0.0 as overs, 0 as runs_conceded, 0.0 as ball_speed, 0.0 as six_distance, 0 as stat_id, NULL as match_id, 0 as innings, 0 as not_outs FROM Stats s JOIN Players p ON s.player_id=p.player_id JOIN Teams t ON p.team_id=t.team_id WHERE t.tournament_id=" + tid() + " GROUP BY p.player_id HAVING SUM(s.balls) >= 10 ORDER BY (CAST(SUM(s.runs) AS REAL)*100/SUM(s.balls)) DESC LIMIT 5");
    }
    public List<MatchStat> queryTop5BattingAverage() {
        return queryList("SELECT p.player_id, p.name as player_name, SUM(s.runs) as runs, SUM(s.balls) as balls, 0 as wickets, 0.0 as overs, 0 as runs_conceded, 0.0 as ball_speed, 0.0 as six_distance, 0 as stat_id, NULL as match_id, COUNT(DISTINCT s.match_id) as innings, 0 as not_outs FROM Stats s JOIN Players p ON s.player_id=p.player_id JOIN Teams t ON p.team_id=t.team_id WHERE t.tournament_id=" + tid() + " GROUP BY p.player_id HAVING SUM(s.balls) >= 10 ORDER BY (CAST(SUM(s.runs) AS REAL)/COUNT(DISTINCT s.match_id)) DESC LIMIT 5");
    }

    private List<MatchStat> queryList(String sql) {
        List<MatchStat> list = new ArrayList<>();
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    private MatchStat mapRow(ResultSet rs) throws SQLException {
        MatchStat s = new MatchStat();
        s.setStatId(rs.getInt("stat_id"));
        s.setPlayerId(rs.getInt("player_id"));
        s.setPlayerName(rs.getString("player_name"));
        try { s.setMatchId(rs.getObject("match_id") != null ? rs.getInt("match_id") : null); } catch (Exception e) {}
        s.setRuns(rs.getInt("runs")); s.setBalls(rs.getInt("balls"));
        s.setWickets(rs.getInt("wickets")); s.setOvers(rs.getDouble("overs"));
        s.setRunsConceded(rs.getInt("runs_conceded"));
        s.setBallSpeed(rs.getDouble("ball_speed")); s.setSixDistance(rs.getDouble("six_distance"));
        try { s.setInnings(rs.getInt("innings")); s.setNotOuts(rs.getInt("not_outs")); } catch (Exception e) {}
        return s;
    }
}
