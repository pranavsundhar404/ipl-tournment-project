-- IPL Statistics Database Schema

CREATE TABLE IF NOT EXISTS Teams (
    team_id    INTEGER PRIMARY KEY AUTOINCREMENT,
    team_name  TEXT NOT NULL UNIQUE,
    matches_played INTEGER DEFAULT 0,
    wins       INTEGER DEFAULT 0,
    losses     INTEGER DEFAULT 0,
    points     INTEGER DEFAULT 0,
    net_run_rate REAL DEFAULT 0.0
);

CREATE TABLE IF NOT EXISTS Players (
    player_id  INTEGER PRIMARY KEY AUTOINCREMENT,
    name       TEXT NOT NULL,
    team_id    INTEGER NOT NULL,
    role       TEXT NOT NULL CHECK(role IN ('Batsman','Bowler','All-Rounder','Wicket-Keeper')),
    FOREIGN KEY (team_id) REFERENCES Teams(team_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS Stats (
    stat_id       INTEGER PRIMARY KEY AUTOINCREMENT,
    player_id     INTEGER NOT NULL,
    match_id      INTEGER,
    runs          INTEGER DEFAULT 0,
    balls         INTEGER DEFAULT 0,
    wickets       INTEGER DEFAULT 0,
    overs         REAL DEFAULT 0.0,
    runs_conceded INTEGER DEFAULT 0,
    ball_speed    REAL DEFAULT 0.0,
    six_distance  REAL DEFAULT 0.0,
    FOREIGN KEY (player_id) REFERENCES Players(player_id) ON DELETE CASCADE,
    FOREIGN KEY (match_id) REFERENCES Matches(match_id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS Matches (
    match_id      INTEGER PRIMARY KEY AUTOINCREMENT,
    team1_id      INTEGER NOT NULL,
    team2_id      INTEGER NOT NULL,
    team1_score   INTEGER DEFAULT 0,
    team2_score   INTEGER DEFAULT 0,
    team1_overs   REAL DEFAULT 20.0,
    team2_overs   REAL DEFAULT 20.0,
    winner_team_id INTEGER,
    FOREIGN KEY (team1_id) REFERENCES Teams(team_id),
    FOREIGN KEY (team2_id) REFERENCES Teams(team_id),
    FOREIGN KEY (winner_team_id) REFERENCES Teams(team_id)
);

-- Sample Data
INSERT INTO Teams (team_name) VALUES ('Mumbai Indians');
INSERT INTO Teams (team_name) VALUES ('Chennai Super Kings');
INSERT INTO Teams (team_name) VALUES ('Royal Challengers Bangalore');
INSERT INTO Teams (team_name) VALUES ('Kolkata Knight Riders');
INSERT INTO Teams (team_name) VALUES ('Delhi Capitals');
INSERT INTO Teams (team_name) VALUES ('Rajasthan Royals');
INSERT INTO Teams (team_name) VALUES ('Sunrisers Hyderabad');
INSERT INTO Teams (team_name) VALUES ('Punjab Kings');
