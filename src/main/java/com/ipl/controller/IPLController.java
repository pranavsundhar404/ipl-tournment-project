package com.ipl.controller;

import com.ipl.dao.*;
import com.ipl.model.*;
import java.util.List;

/**
 * Central controller (MVC) that mediates between DAOs and UI.
 */
public class IPLController {
    private final TeamDAO teamDAO = new TeamDAO();
    private final PlayerDAO playerDAO = new PlayerDAO();
    private final StatsDAO statsDAO = new StatsDAO();
    private final MatchDAO matchDAO = new MatchDAO();

    // --- Teams ---
    public List<Team> getAllTeams() { return teamDAO.getAllTeams(); }
    public boolean addTeam(Team t) { return teamDAO.addTeam(t); }
    public boolean updateTeam(Team t) { return teamDAO.updateTeam(t); }
    public boolean deleteTeam(int id) { return teamDAO.deleteTeam(id); }

    // --- Players ---
    public List<Player> getAllPlayers() { return playerDAO.getAllPlayers(); }
    public boolean addPlayer(Player p) { return playerDAO.addPlayer(p); }
    public boolean updatePlayer(Player p) { return playerDAO.updatePlayer(p); }
    public boolean deletePlayer(int id) { return playerDAO.deletePlayer(id); }

    // --- Stats ---
    public List<MatchStat> getAllStats() { return statsDAO.getAllStats(); }
    public boolean addStat(MatchStat s) { return statsDAO.addStat(s); }
    public boolean updateStat(MatchStat s) { return statsDAO.updateStat(s); }
    public boolean deleteStat(int id) { return statsDAO.deleteStat(id); }

    // --- Matches ---
    public List<Match> getAllMatches() { return matchDAO.getAllMatches(); }
    public boolean addMatch(Match m) { return matchDAO.addMatch(m); }
    public boolean deleteMatch(int id) { return matchDAO.deleteMatch(id); }

    // --- Statistics (single - for dashboard award cards) ---
    public MatchStat getOrangeCap() { return statsDAO.getOrangeCapHolder(); }
    public MatchStat getPurpleCap() { return statsDAO.getPurpleCapHolder(); }
    public MatchStat getLongestSix() { return statsDAO.getLongestSix(); }
    public MatchStat getFastestBall() { return statsDAO.getFastestBall(); }
    public MatchStat getMostEconomical() { return statsDAO.getMostEconomicalBowler(); }
    public MatchStat getHighestStrikeRate() { return statsDAO.getHighestStrikeRate(); }

    // --- Statistics (top-5 leaderboards) ---
    public List<MatchStat> getTop5OrangeCap() { return statsDAO.queryTop5OrangeCap(); }
    public List<MatchStat> getTop5PurpleCap() { return statsDAO.queryTop5PurpleCap(); }
    public List<MatchStat> getTop5LongestSix() { return statsDAO.queryTop5LongestSix(); }
    public List<MatchStat> getTop5FastestBall() { return statsDAO.queryTop5FastestBall(); }
    public List<MatchStat> getTop5Economy() { return statsDAO.queryTop5Economy(); }
    public List<MatchStat> getTop5StrikeRate() { return statsDAO.queryTop5StrikeRate(); }
    public List<MatchStat> getTop5BattingAverage() { return statsDAO.queryTop5BattingAverage(); }

    // --- Team Analysis ---
    public List<MatchStat> getStatsByTeam(int teamId) { return statsDAO.getStatsByTeam(teamId); }
    public List<Player> getPlayersByTeam(int teamId) { return playerDAO.getPlayersByTeam(teamId); }

    // --- Summary counts ---
    public int countTeams() { return getAllTeams().size(); }
    public int countPlayers() { return getAllPlayers().size(); }
    public int countMatches() { return getAllMatches().size(); }
    public int countStats() { return getAllStats().size(); }
}
