package com.ipl.model;

public class MatchStat {
    private int statId;
    private int playerId;
    private String playerName;
    private Integer matchId;
    private int runs;
    private int balls;
    private int wickets;
    private double overs;
    private int runsConceded;
    private double ballSpeed;
    private double sixDistance;
    private int innings;
    private int notOuts;

    public MatchStat() {}

    public int getStatId() { return statId; }
    public void setStatId(int statId) { this.statId = statId; }
    public int getPlayerId() { return playerId; }
    public void setPlayerId(int playerId) { this.playerId = playerId; }
    public String getPlayerName() { return playerName; }
    public void setPlayerName(String playerName) { this.playerName = playerName; }
    public Integer getMatchId() { return matchId; }
    public void setMatchId(Integer matchId) { this.matchId = matchId; }
    public int getRuns() { return runs; }
    public void setRuns(int runs) { this.runs = runs; }
    public int getBalls() { return balls; }
    public void setBalls(int balls) { this.balls = balls; }
    public int getWickets() { return wickets; }
    public void setWickets(int wickets) { this.wickets = wickets; }
    public double getOvers() { return overs; }
    public void setOvers(double overs) { this.overs = overs; }
    public int getRunsConceded() { return runsConceded; }
    public void setRunsConceded(int runsConceded) { this.runsConceded = runsConceded; }
    public double getBallSpeed() { return ballSpeed; }
    public void setBallSpeed(double ballSpeed) { this.ballSpeed = ballSpeed; }
    public double getSixDistance() { return sixDistance; }
    public void setSixDistance(double sixDistance) { this.sixDistance = sixDistance; }

    public int getInnings() { return innings; }
    public void setInnings(int innings) { this.innings = innings; }
    public int getNotOuts() { return notOuts; }
    public void setNotOuts(int notOuts) { this.notOuts = notOuts; }

    public double getStrikeRate() { return balls > 0 ? (runs * 100.0) / balls : 0; }
    public double getEconomyRate() { return overs > 0 ? runsConceded / overs : 0; }
    public double getBattingAverage() {
        int dismissals = innings - notOuts;
        return dismissals > 0 ? (double) runs / dismissals : runs;
    }
}
