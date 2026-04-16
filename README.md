# 🏏 Cricket Tournament Manager

> A full-featured desktop application for managing IPL statistics and custom cricket tournaments — built with **Java 17**, **JavaFX 21**, and **SQLite**.

![Java](https://img.shields.io/badge/Java-17-orange?logo=java)
![JavaFX](https://img.shields.io/badge/JavaFX-21-blue)
![SQLite](https://img.shields.io/badge/SQLite-3.42-green?logo=sqlite)
![Maven](https://img.shields.io/badge/Maven-3.9-red?logo=apachemaven)
![License](https://img.shields.io/badge/License-MIT-yellow)

---

## 📋 Table of Contents
- [Overview](#-overview)
- [Features](#-features)
- [Screenshots / Screens](#-screens)
- [Architecture](#-architecture)
- [Java Concepts Used](#-java-concepts-used)
- [UML & Class Diagram](#-uml--class-diagram)
- [Database Schema](#-database-schema)
- [Project Structure](#-project-structure)
- [How to Run](#-how-to-run)
- [Default Login](#-default-login)
- [Tech Stack](#-tech-stack)

---

## 🌟 Overview

The **Cricket Tournament Manager** is a production-level Java desktop application that supports:

- **IPL 2024** — Pre-loaded with all 8 teams, 104 players, match results, and statistics
- **Custom Tournaments** — Create your own college/local/corporate cricket tournament from scratch with full team and player management

The app uses a **Login → Tournament Selector → Dashboard** flow, ensuring each tournament's data is fully isolated.

---

## ✨ Features

### 🔐 Authentication
- User Registration & Login with **SHA-256 password hashing**
- Session management across screens
- Logout from any screen

### 🏟 Tournament Management
- Select **IPL 2024** (pre-loaded data) or **Create Custom Tournament**
- Each tournament has completely isolated teams, players, matches, and stats
- View all tournaments in a table with Open / Delete actions

### 📊 Dashboard
- Live summary cards: Teams, Players, Matches, Stats count
- Award cards: Orange Cap, Purple Cap, Fastest Ball, Longest Six, Best Economy, Best Strike Rate
- Top 4 Points Table with team logos
- Animated cricket ball, slide-in transitions, pulsing trophy animations

### 👤 Player Management
- Add / Delete players with name, team, role
- Live search/filter by name, team, role
- Role options: Batsman, Bowler, All-Rounder, Wicket-Keeper

### 🏏 Match Statistics
- Record runs, balls, wickets, overs, runs conceded, ball speed, six distance
- Batting Average, Strike Rate, Economy Rate auto-calculated
- Full stats table with all metrics

### 📋 Match Entry
- Record match results with scores, overs, winner
- Auto-updates team standings (wins, losses, points, NRR)
- Delete matches

### 🏆 Standings
- Full points table with team logos
- Win%, NRR, Form guide (✅❌)
- Animated refresh

### 📊 Leaderboards (Top 5)
| Category | Metric |
|----------|--------|
| 🏆 Orange Cap | Most Runs |
| 🏆 Purple Cap | Most Wickets |
| 📊 Batting Average | Runs / Innings |
| 🔥 Best Strike Rate | (Runs × 100) / Balls |
| 🎯 Best Economy | Runs Conceded / Overs |
| ⚡ Fastest Ball | Max Ball Speed (km/h) |
| 💥 Longest Six | Max Six Distance (m) |

### 🔬 Team Analysis
- Select any team → see logo, win%, NRR, top scorer, top wicket-taker
- Full squad list

### 👥 Squad Viewer
- Filter by team + role + search
- Double-click any player → **Player Profile popup** with career stats

### ⚔️ Player Comparison
- Select 2 players → side-by-side stat comparison
- Green = winner, Red = loser per stat
- Final verdict banner

### 🏳️ Team Comparison
- Select 2 teams → full head-to-head comparison
- 12 metrics compared with color-coded results

---

## 🖥 Screens

```
LoginUI  ──►  LauncherUI  ──►  MainUI
  │               │               │
Sign In        IPL 2024       Dashboard
Sign Up        New Custom     Players
               Tournament     Match Stats
                              Matches
                              Standings
                              Leaderboards
                              Team Analysis
                              Squad Viewer
                              Player Compare
                              Team Compare
                              Teams
```

---

## 🏗 Architecture

This project follows the **MVC (Model-View-Controller)** architectural pattern:

```
┌─────────────────────────────────────────────────────────┐
│                        VIEW LAYER                        │
│   LoginUI  │  LauncherUI  │  MainUI (all screens)        │
│                  JavaFX 21                               │
└────────────────────────┬────────────────────────────────┘
                         │ calls
┌────────────────────────▼────────────────────────────────┐
│                    CONTROLLER LAYER                      │
│                    IPLController                         │
│   (mediates between UI and DAOs, no business logic       │
│    in UI, no SQL in controller)                          │
└────────────────────────┬────────────────────────────────┘
                         │ calls
┌────────────────────────▼────────────────────────────────┐
│                      DAO LAYER                           │
│  TeamDAO │ PlayerDAO │ MatchDAO │ StatsDAO │ UserDAO     │
│  TournamentDAO                                           │
│  (all SQL queries, tournament-scoped via Session)        │
└────────────────────────┬────────────────────────────────┘
                         │ uses
┌────────────────────────▼────────────────────────────────┐
│                    MODEL LAYER                           │
│  Team │ Player │ Match │ MatchStat │ User │ Tournament   │
│  (Plain Java Objects / POJOs)                            │
└────────────────────────┬────────────────────────────────┘
                         │ persisted by
┌────────────────────────▼────────────────────────────────┐
│                   UTILITY LAYER                          │
│  DatabaseHelper (JDBC + SQLite)  │  Session (singleton)  │
└─────────────────────────────────────────────────────────┘
```

---

## ☕ Java Concepts Used

### 1. Object-Oriented Programming (OOP)
- **Encapsulation** — All model fields are private with public getters/setters (`Team.java`, `Player.java`, etc.)
- **Inheritance** — `LoginUI`, `LauncherUI`, `MainUI` all extend `javafx.application.Application`
- **Abstraction** — DAO interfaces hide SQL implementation from the controller
- **Polymorphism** — `TableCell<>` overridden in multiple anonymous inner classes for custom rendering

### 2. Design Patterns
- **MVC (Model-View-Controller)** — Clean separation: Models, DAOs, Controller, UI
- **DAO Pattern** — Each entity has its own Data Access Object (`TeamDAO`, `PlayerDAO`, etc.)
- **Singleton Pattern** — `Session.java` holds global state (current user, current tournament)
- **Factory-like helpers** — `DatabaseHelper.getConnection()` manages a single JDBC connection

### 3. Java Collections & Streams
```java
// Stream with groupingBy + summingInt for top scorer
teamStats.stream()
    .collect(Collectors.groupingBy(MatchStat::getPlayerName,
        Collectors.summingInt(MatchStat::getRuns)))
    .entrySet().stream()
    .max(Map.Entry.comparingByValue())
    .map(en -> en.getKey() + " — " + en.getValue() + " runs")
    .orElse("N/A");

// Stream filter + collect
controller.getAllStats().stream()
    .filter(s -> s.getPlayerId() == p.getPlayerId())
    .collect(Collectors.toList());
```

### 4. Lambda Expressions & Functional Interfaces
```java
// Lambda for button actions
btn.setOnAction(e -> action.run());

// Lambda for table cell value factories
col.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));

// Method references
table.getColumns().addAll(
    col("Name", Player::getName),
    col("Team", Player::getTeamName)
);
```

### 5. Generics
```java
// Generic helper methods for TableColumn creation
private <T> TableColumn<T, String> col(String name, Function<T, String> fn) { ... }
private <T> TableColumn<T, Integer> colInt(String name, Function<T, Integer> fn) { ... }
private <T> TableColumn<T, Double> colDbl(String name, Function<T, Double> fn) { ... }
```

### 6. Exception Handling
```java
// Try-with-resources for JDBC (auto-closes Connection, Statement, ResultSet)
try (Connection conn = DatabaseHelper.getConnection();
     PreparedStatement ps = conn.prepareStatement(sql)) {
    ...
} catch (SQLException e) { e.printStackTrace(); return false; }
```

### 7. JDBC & SQL
- `PreparedStatement` for all parameterized queries (prevents SQL injection)
- `ResultSet` mapping to model objects
- `Statement.RETURN_GENERATED_KEYS` for auto-increment IDs
- `PRAGMA foreign_keys = ON` for referential integrity

### 8. Security
```java
// SHA-256 password hashing
MessageDigest md = MessageDigest.getInstance("SHA-256");
byte[] bytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
```

### 9. JavaFX Concepts
- **Properties & Bindings** — `SimpleStringProperty`, `SimpleIntegerProperty`, `SimpleDoubleProperty`
- **ObservableList** — Live-updating table data
- **Animations** — `TranslateTransition`, `FadeTransition`, `ScaleTransition`, `RotateTransition`
- **Event Handling** — `setOnAction`, `setOnMouseEntered`, `setOnMouseExited`
- **Custom Cell Factories** — `TableCell<>` with anonymous inner classes
- **Layout Managers** — `VBox`, `HBox`, `GridPane`, `BorderPane`, `StackPane`, `ScrollPane`

### 10. Anonymous Inner Classes
```java
TableColumn<Team, Void> logoCol = new TableColumn<>("");
logoCol.setCellFactory(col -> new TableCell<>() {
    @Override protected void updateItem(Void v, boolean empty) {
        super.updateItem(v, empty);
        if (empty || getTableRow().getItem() == null) { setGraphic(null); return; }
        setGraphic(teamLogo(getTableRow().getItem().getTeamName(), 36));
    }
});
```

### 11. Switch Expressions (Java 14+)
```java
String value = switch (type) {
    case "runs"        -> stat.getRuns() + " runs";
    case "wickets"     -> stat.getWickets() + " wkts";
    case "six_distance"-> String.format("%.1fm", stat.getSixDistance());
    default -> "";
};
```

### 12. Text Blocks (Java 15+)
```java
String sql = """
    SELECT m.*, t1.team_name as team1_name
    FROM Matches m
    JOIN Teams t1 ON m.team1_id = t1.team_id
    WHERE m.tournament_id = ?
    ORDER BY m.match_id DESC""";
```

---

## 📐 UML & Class Diagram

### Class Diagram (Simplified)

```
┌──────────────┐       ┌──────────────┐       ┌──────────────┐
│   LoginUI    │       │  LauncherUI  │       │   MainUI     │
│ +start()     │──────►│ +start()     │──────►│ +start()     │
│ +showLogin() │       │ +launchIPL() │       │ +showDash()  │
│ +showSignup()│       │ +launchMain()│       │ +showPlayers │
└──────────────┘       └──────────────┘       │ +showStats() │
                                              │ +showLeaders │
                                              └──────┬───────┘
                                                     │ uses
                                              ┌──────▼───────┐
                                              │IPLController │
                                              │+getAllTeams() │
                                              │+getAllPlayers│
                                              │+addMatch()   │
                                              │+getTop5*()   │
                                              └──────┬───────┘
                              ┌───────────────┬──────┴──────┬───────────────┐
                              │               │             │               │
                       ┌──────▼──┐    ┌───────▼─┐   ┌──────▼──┐   ┌───────▼─┐
                       │ TeamDAO │    │PlayerDAO│   │MatchDAO │   │StatsDAO │
                       │+getAll()│    │+getAll()│   │+getAll()│   │+getAll()│
                       │+add()   │    │+add()   │   │+add()   │   │+top5*() │
                       │+delete()│    │+delete()│   │+delete()│   └─────────┘
                       └────┬────┘    └────┬────┘   └────┬────┘
                            │              │              │
                       ┌────▼────┐    ┌────▼────┐   ┌────▼────┐
                       │  Team   │    │ Player  │   │  Match  │
                       │-teamId  │    │-playerId│   │-matchId │
                       │-name    │    │-name    │   │-team1Id │
                       │-wins    │    │-teamId  │   │-score1  │
                       │-points  │    │-role    │   │-winner  │
                       └─────────┘    └─────────┘   └─────────┘

┌──────────────┐    ┌──────────────┐    ┌──────────────┐    ┌──────────────┐
│  MatchStat   │    │     User     │    │  Tournament  │    │   Session    │
│-statId       │    │-userId       │    │-tournamentId │    │«singleton»   │
│-playerId     │    │-username     │    │-name         │    │-currentUser  │
│-runs         │    │-passwordHash │    │-type         │    │-currentTourn │
│-wickets      │    │-fullName     │    │-createdBy    │    │+get/set()    │
│+getStrikeRate│    └──────────────┘    │-status       │    └──────────────┘
│+getEconomy() │                        └──────────────┘
│+getBattingAvg│
└──────────────┘
```

### Entity Relationship Diagram (ERD)

```
Users ──────────────────────────────────────────────────────────────────┐
│ user_id (PK)                                                           │
│ username (UNIQUE)                                                      │
│ password_hash                                                          │
│ full_name                                                              │
└──────────────────────────────────────────────────────────────────────►│
                                                                         │
Tournaments ◄────────────────────────────────────────────────────────── │
│ tournament_id (PK)                                                     │
│ name                                                                   │
│ type  (IPL / CUSTOM)                                                   │
│ created_by (FK → Users)                                                │
│ status                                                                 │
└──────────────────────────────────────────────────────────────────────►│
                                                                         │
Teams ◄──────────────────────────────────────────────────────────────── │
│ team_id (PK)                                                           │
│ team_name                                                              │
│ tournament_id (FK → Tournaments)                                       │
│ matches_played, wins, losses, points, net_run_rate                     │
└──────────────────────────────────────────────────────────────────────►│
                                                                         │
Players ◄────────────────────────────────────────────────────────────── │
│ player_id (PK)                                                         │
│ name                                                                   │
│ team_id (FK → Teams, CASCADE DELETE)                                   │
│ role                                                                   │
└──────────────────────────────────────────────────────────────────────►│
                                                                         │
Matches ◄────────────────────────────────────────────────────────────── │
│ match_id (PK)                                                          │
│ tournament_id (FK → Tournaments)                                       │
│ team1_id, team2_id (FK → Teams)                                        │
│ team1_score, team2_score, team1_overs, team2_overs                     │
│ winner_team_id (FK → Teams, nullable)                                  │
└──────────────────────────────────────────────────────────────────────►│
                                                                         │
Stats ◄──────────────────────────────────────────────────────────────── │
│ stat_id (PK)                                                           │
│ player_id (FK → Players, CASCADE DELETE)                               │
│ match_id (FK → Matches, SET NULL)                                      │
│ runs, balls, wickets, overs, runs_conceded                             │
│ ball_speed, six_distance                                               │
└────────────────────────────────────────────────────────────────────────┘
```

---

## 🗄 Database Schema

```sql
CREATE TABLE Users (
    user_id       INTEGER PRIMARY KEY AUTOINCREMENT,
    username      TEXT NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    full_name     TEXT NOT NULL
);

CREATE TABLE Tournaments (
    tournament_id INTEGER PRIMARY KEY AUTOINCREMENT,
    name          TEXT NOT NULL,
    type          TEXT NOT NULL DEFAULT 'CUSTOM',
    created_by    INTEGER NOT NULL REFERENCES Users(user_id),
    status        TEXT DEFAULT 'ACTIVE'
);

CREATE TABLE Teams (
    team_id        INTEGER PRIMARY KEY AUTOINCREMENT,
    team_name      TEXT NOT NULL,
    tournament_id  INTEGER DEFAULT 1 REFERENCES Tournaments(tournament_id),
    matches_played INTEGER DEFAULT 0,
    wins           INTEGER DEFAULT 0,
    losses         INTEGER DEFAULT 0,
    points         INTEGER DEFAULT 0,
    net_run_rate   REAL DEFAULT 0.0
);

CREATE TABLE Players (
    player_id INTEGER PRIMARY KEY AUTOINCREMENT,
    name      TEXT NOT NULL,
    team_id   INTEGER NOT NULL REFERENCES Teams(team_id) ON DELETE CASCADE,
    role      TEXT NOT NULL
);

CREATE TABLE Matches (
    match_id       INTEGER PRIMARY KEY AUTOINCREMENT,
    tournament_id  INTEGER DEFAULT 1,
    team1_id       INTEGER NOT NULL REFERENCES Teams(team_id),
    team2_id       INTEGER NOT NULL REFERENCES Teams(team_id),
    team1_score    INTEGER DEFAULT 0,
    team2_score    INTEGER DEFAULT 0,
    team1_overs    REAL DEFAULT 20.0,
    team2_overs    REAL DEFAULT 20.0,
    winner_team_id INTEGER REFERENCES Teams(team_id)
);

CREATE TABLE Stats (
    stat_id        INTEGER PRIMARY KEY AUTOINCREMENT,
    player_id      INTEGER NOT NULL REFERENCES Players(player_id) ON DELETE CASCADE,
    match_id       INTEGER REFERENCES Matches(match_id) ON DELETE SET NULL,
    runs           INTEGER DEFAULT 0,
    balls          INTEGER DEFAULT 0,
    wickets        INTEGER DEFAULT 0,
    overs          REAL DEFAULT 0.0,
    runs_conceded  INTEGER DEFAULT 0,
    ball_speed     REAL DEFAULT 0.0,
    six_distance   REAL DEFAULT 0.0
);
```

---

## 📁 Project Structure

```
ipl-project/
├── pom.xml                          # Maven build config (JavaFX 21, SQLite JDBC)
├── schema.sql                       # Reference SQL schema
├── README.md
└── src/main/
    ├── java/com/ipl/
    │   ├── MainApp.java             # Entry point → launches LoginUI
    │   ├── model/                   # POJOs (data classes)
    │   │   ├── Team.java
    │   │   ├── Player.java
    │   │   ├── Match.java
    │   │   ├── MatchStat.java
    │   │   ├── User.java
    │   │   └── Tournament.java
    │   ├── dao/                     # Data Access Objects (all SQL here)
    │   │   ├── TeamDAO.java
    │   │   ├── PlayerDAO.java
    │   │   ├── MatchDAO.java
    │   │   ├── StatsDAO.java
    │   │   ├── UserDAO.java
    │   │   └── TournamentDAO.java
    │   ├── controller/
    │   │   └── IPLController.java   # MVC Controller
    │   ├── ui/                      # JavaFX screens
    │   │   ├── LoginUI.java         # Login / Sign Up
    │   │   ├── LauncherUI.java      # Tournament selector
    │   │   └── MainUI.java          # Main app (all 11 screens)
    │   └── util/
    │       ├── DatabaseHelper.java  # JDBC connection + schema init
    │       └── Session.java         # Singleton session state
    └── resources/
        ├── css/
        │   └── style.css            # Dark theme styles
        └── logos/                   # Team logos (PNG) + cap images
            ├── mi.png, csk.png, rcb.png, kkr.png
            ├── dc.png, rr.png, srh.png, pbks.png
            ├── orange_cap.png
            └── purple_cap.png
```

---

## 🚀 How to Run

### Prerequisites
- Java 17+ JDK
- Maven 3.8+

### Run
```bash
git clone https://github.com/YOUR_USERNAME/ipl-cricket-manager.git
cd ipl-cricket-manager
mvn clean javafx:run
```

### Default Login
| Field | Value |
|-------|-------|
| Username | `admin` |
| Password | `admin123` |

Or click **Sign Up** to create a new account.

---

## 🛠 Tech Stack

| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 17 | Core language |
| JavaFX | 21.0.2 | Desktop UI framework |
| SQLite | 3.42 | Embedded database |
| JDBC | Built-in | Database connectivity |
| Maven | 3.9 | Build & dependency management |
| SHA-256 | Built-in | Password hashing |

---

## 📊 Statistics Formulas

| Stat | Formula |
|------|---------|
| Strike Rate | `(Runs / Balls) × 100` |
| Economy Rate | `Runs Conceded / Overs` |
| Batting Average | `Total Runs / Innings` |
| Points | `Wins × 2` |
| NRR | `Team Run Rate − Opponent Run Rate` |

---

## 👨‍💻 Author

**Pranav Sundhar**
- College Java Project — Cricket Tournament Manager
- Built with Java 17 + JavaFX 21 + SQLite

---

## 📄 License

MIT License — free to use for educational purposes.
