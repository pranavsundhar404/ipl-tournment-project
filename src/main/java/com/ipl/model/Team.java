package com.ipl.model;

public class Team {
    private int teamId;
    private String teamName;
    private int matchesPlayed;
    private int wins;
    private int losses;
    private int points;
    private double netRunRate;

    public Team() {}
    public Team(int teamId, String teamName, int matchesPlayed, int wins, int losses, int points, double netRunRate) {
        this.teamId = teamId; this.teamName = teamName; this.matchesPlayed = matchesPlayed;
        this.wins = wins; this.losses = losses; this.points = points; this.netRunRate = netRunRate;
    }

    public int getTeamId() { return teamId; }
    public void setTeamId(int teamId) { this.teamId = teamId; }
    public String getTeamName() { return teamName; }
    public void setTeamName(String teamName) { this.teamName = teamName; }
    public int getMatchesPlayed() { return matchesPlayed; }
    public void setMatchesPlayed(int matchesPlayed) { this.matchesPlayed = matchesPlayed; }
    public int getWins() { return wins; }
    public void setWins(int wins) { this.wins = wins; }
    public int getLosses() { return losses; }
    public void setLosses(int losses) { this.losses = losses; }
    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }
    public double getNetRunRate() { return netRunRate; }
    public void setNetRunRate(double netRunRate) { this.netRunRate = netRunRate; }

    @Override
    public String toString() { return teamName; }
}
