package com.ipl.util;

import java.sql.*;

public class DatabaseHelper {
    private static final String DB_URL = "jdbc:sqlite:ipl_database.db";
    private static Connection connection;

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL);
            connection.createStatement().execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS Users (
                    user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT NOT NULL UNIQUE,
                    password_hash TEXT NOT NULL,
                    full_name TEXT NOT NULL
                )""");
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS Tournaments (
                    tournament_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    type TEXT NOT NULL DEFAULT 'CUSTOM',
                    created_by INTEGER NOT NULL,
                    team_count INTEGER DEFAULT 0,
                    status TEXT DEFAULT 'ACTIVE',
                    FOREIGN KEY (created_by) REFERENCES Users(user_id)
                )""");
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS Teams (
                    team_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    team_name TEXT NOT NULL,
                    tournament_id INTEGER DEFAULT 1,
                    matches_played INTEGER DEFAULT 0,
                    wins INTEGER DEFAULT 0,
                    losses INTEGER DEFAULT 0,
                    points INTEGER DEFAULT 0,
                    net_run_rate REAL DEFAULT 0.0
                )""");
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS Players (
                    player_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL,
                    team_id INTEGER NOT NULL,
                    role TEXT NOT NULL,
                    FOREIGN KEY (team_id) REFERENCES Teams(team_id) ON DELETE CASCADE
                )""");
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS Matches (
                    match_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    tournament_id INTEGER DEFAULT 1,
                    team1_id INTEGER NOT NULL,
                    team2_id INTEGER NOT NULL,
                    team1_score INTEGER DEFAULT 0,
                    team2_score INTEGER DEFAULT 0,
                    team1_overs REAL DEFAULT 20.0,
                    team2_overs REAL DEFAULT 20.0,
                    winner_team_id INTEGER,
                    FOREIGN KEY (team1_id) REFERENCES Teams(team_id),
                    FOREIGN KEY (team2_id) REFERENCES Teams(team_id),
                    FOREIGN KEY (winner_team_id) REFERENCES Teams(team_id)
                )""");
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS Stats (
                    stat_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    player_id INTEGER NOT NULL,
                    match_id INTEGER,
                    runs INTEGER DEFAULT 0,
                    balls INTEGER DEFAULT 0,
                    wickets INTEGER DEFAULT 0,
                    overs REAL DEFAULT 0.0,
                    runs_conceded INTEGER DEFAULT 0,
                    ball_speed REAL DEFAULT 0.0,
                    six_distance REAL DEFAULT 0.0,
                    FOREIGN KEY (player_id) REFERENCES Players(player_id) ON DELETE CASCADE,
                    FOREIGN KEY (match_id) REFERENCES Matches(match_id) ON DELETE SET NULL
                )""");

            // Insert default admin user if not exists
            ResultSet ru = stmt.executeQuery("SELECT COUNT(*) FROM Users");
            if (ru.next() && ru.getInt(1) == 0) {
                // password: admin123 (SHA-256)
                stmt.execute("INSERT INTO Users (user_id, username, password_hash, full_name) VALUES " +
                    "(1,'admin','240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9','IPL Admin')");
            }

            // Insert IPL tournament as id=1 if not exists
            ResultSet rt = stmt.executeQuery("SELECT COUNT(*) FROM Tournaments WHERE tournament_id=1");
            if (rt.next() && rt.getInt(1) == 0) {
                stmt.execute("INSERT INTO Tournaments (tournament_id, name, type, created_by, status) VALUES (1,'IPL 2024','IPL',1,'ACTIVE')");
            }

            // Insert sample teams if empty
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM Teams");
            if (rs.next() && rs.getInt(1) == 0) {
                String[] teams = {"Mumbai Indians", "Chennai Super Kings", "Royal Challengers Bangalore",
                    "Kolkata Knight Riders", "Delhi Capitals", "Rajasthan Royals",
                    "Sunrisers Hyderabad", "Punjab Kings"};
                for (String team : teams)
                    stmt.execute("INSERT INTO Teams (team_name, tournament_id) VALUES ('" + team + "', 1)");
            }
            System.out.println("Database initialized successfully.");
        } catch (SQLException e) {
            System.err.println("Database initialization failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) connection.close();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}
