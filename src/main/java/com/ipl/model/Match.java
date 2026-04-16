package com.ipl.model;

public class Match {
    private int matchId;
    private int team1Id, team2Id;
    private String team1Name, team2Name;
    private int team1Score, team2Score;
    private double team1Overs, team2Overs;
    private Integer winnerTeamId;
    private String winnerName;

    public Match() {}

    public int getMatchId() { return matchId; }
    public void setMatchId(int matchId) { this.matchId = matchId; }
    public int getTeam1Id() { return team1Id; }
    public void setTeam1Id(int team1Id) { this.team1Id = team1Id; }
    public int getTeam2Id() { return team2Id; }
    public void setTeam2Id(int team2Id) { this.team2Id = team2Id; }
    public String getTeam1Name() { return team1Name; }
    public void setTeam1Name(String team1Name) { this.team1Name = team1Name; }
    public String getTeam2Name() { return team2Name; }
    public void setTeam2Name(String team2Name) { this.team2Name = team2Name; }
    public int getTeam1Score() { return team1Score; }
    public void setTeam1Score(int team1Score) { this.team1Score = team1Score; }
    public int getTeam2Score() { return team2Score; }
    public void setTeam2Score(int team2Score) { this.team2Score = team2Score; }
    public double getTeam1Overs() { return team1Overs; }
    public void setTeam1Overs(double team1Overs) { this.team1Overs = team1Overs; }
    public double getTeam2Overs() { return team2Overs; }
    public void setTeam2Overs(double team2Overs) { this.team2Overs = team2Overs; }
    public Integer getWinnerTeamId() { return winnerTeamId; }
    public void setWinnerTeamId(Integer winnerTeamId) { this.winnerTeamId = winnerTeamId; }
    public String getWinnerName() { return winnerName; }
    public void setWinnerName(String winnerName) { this.winnerName = winnerName; }
}
