package com.ipl.model;

public class Player {
    private int playerId;
    private String name;
    private int teamId;
    private String teamName;
    private String role;

    public Player() {}
    public Player(int playerId, String name, int teamId, String role) {
        this.playerId = playerId; this.name = name; this.teamId = teamId; this.role = role;
    }

    public int getPlayerId() { return playerId; }
    public void setPlayerId(int playerId) { this.playerId = playerId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getTeamId() { return teamId; }
    public void setTeamId(int teamId) { this.teamId = teamId; }
    public String getTeamName() { return teamName; }
    public void setTeamName(String teamName) { this.teamName = teamName; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    @Override
    public String toString() { return name + " (" + role + ")"; }
}
