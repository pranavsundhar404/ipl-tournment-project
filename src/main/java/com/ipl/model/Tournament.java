package com.ipl.model;

public class Tournament {
    private int tournamentId;
    private String name;
    private String type;   // "IPL" or "CUSTOM"
    private int createdBy; // user_id
    private String createdByName;
    private int teamCount;
    private String status; // "ACTIVE", "COMPLETED"

    public Tournament() {}
    public Tournament(int tournamentId, String name, String type, int createdBy, String createdByName, int teamCount, String status) {
        this.tournamentId = tournamentId; this.name = name; this.type = type;
        this.createdBy = createdBy; this.createdByName = createdByName;
        this.teamCount = teamCount; this.status = status;
    }

    public int getTournamentId() { return tournamentId; }
    public void setTournamentId(int id) { this.tournamentId = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public int getCreatedBy() { return createdBy; }
    public void setCreatedBy(int createdBy) { this.createdBy = createdBy; }
    public String getCreatedByName() { return createdByName; }
    public void setCreatedByName(String n) { this.createdByName = n; }
    public int getTeamCount() { return teamCount; }
    public void setTeamCount(int teamCount) { this.teamCount = teamCount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override public String toString() { return name + " [" + type + "]"; }
}
