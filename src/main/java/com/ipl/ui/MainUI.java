package com.ipl.ui;

import com.ipl.controller.IPLController;
import com.ipl.model.*;
import javafx.animation.*;
import javafx.application.Application;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.Circle;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import com.ipl.util.Session;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.io.FileWriter;
import java.util.List;
import java.util.stream.Collectors;

public class MainUI extends Application {

    private final IPLController controller = new IPLController();
    private BorderPane root;
    private StackPane contentArea;

    @Override
    public void start(Stage primaryStage) {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #0a0e27;");

        // Sidebar navigation
        VBox sidebar = createSidebar();
        root.setLeft(sidebar);

        // Content area
        contentArea = new StackPane();
        contentArea.setStyle("-fx-background-color: #0f1535;");
        root.setCenter(contentArea);

        // Show dashboard by default
        showDashboard();

        // Cricket ball animation overlay
        addCricketBallAnimation();

        Scene scene = new Scene(root, 1200, 800);
        scene.getStylesheets().add(getClass().getResource("/css/style.css") != null ?
            getClass().getResource("/css/style.css").toExternalForm() : "");
        String tournamentName = Session.getCurrentTournament() != null
            ? Session.getCurrentTournament().getName() : "IPL 2024";
        String userName = Session.getCurrentUser() != null
            ? "  •  👤 " + Session.getCurrentUser().getFullName() : "";
        primaryStage.setTitle("🏏 " + tournamentName + userName);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(5);
        sidebar.setPrefWidth(220);
        sidebar.setPadding(new Insets(20));
        sidebar.setStyle("-fx-background-color: linear-gradient(to bottom, #1a1f4e, #0a0e27); -fx-border-color: #2a2f5e; -fx-border-width: 0 1 0 0;");

        Label title = new Label("🏏 IPL Manager");
        title.setStyle("-fx-text-fill: #00d4ff; -fx-font-size: 18px; -fx-font-weight: bold;");
        title.setPadding(new Insets(0, 0, 5, 0));

        // Tournament name
        String tName = Session.getCurrentTournament() != null ? Session.getCurrentTournament().getName() : "IPL 2024";
        Label tLabel = new Label("🏆 " + tName);
        tLabel.setStyle("-fx-text-fill: #f39c12; -fx-font-size: 11px;");
        tLabel.setWrapText(true);
        tLabel.setPadding(new Insets(0, 0, 15, 0));

        Button backBtn = new Button("← Tournaments");
        backBtn.setMaxWidth(Double.MAX_VALUE);
        backBtn.setStyle("-fx-background-color: #1a1f4e; -fx-text-fill: #b0b8d1; -fx-font-size: 12px; -fx-padding: 7 10; -fx-background-radius: 6; -fx-cursor: hand;");
        backBtn.setOnAction(e -> {
            Stage s = (Stage) root.getScene().getWindow();
            s.close();
            try { new LauncherUI().start(new Stage()); } catch (Exception ex) { ex.printStackTrace(); }
        });

        Button dashBtn = navButton("🏠 Dashboard", this::showDashboard);
        Button playerBtn = navButton("👤 Players", this::showPlayerScreen);
        Button statsBtn = navButton("🏏 Match Stats", this::showStatsScreen);
        Button matchBtn = navButton("📋 Matches", this::showMatchScreen);
        Button standingsBtn = navButton("🏆 Standings", this::showStandingsScreen);
        Button leaderBtn = navButton("📊 Leaderboards", this::showLeaderboardsScreen);
        Button teamAnalysisBtn = navButton("🔬 Team Analysis", this::showTeamAnalysisScreen);
        Button squadBtn = navButton("👥 Squad Viewer", this::showSquadScreen);
        Button playerCmpBtn = navButton("⚔️ Player Compare", this::showPlayerCompareScreen);
        Button teamCmpBtn = navButton("🏳️ Team Compare", this::showTeamCompareScreen);
        Button teamBtn = navButton("🏢 Teams", this::showTeamScreen);

        sidebar.getChildren().addAll(title, tLabel, backBtn, dashBtn, playerBtn, statsBtn, matchBtn, standingsBtn, leaderBtn, teamAnalysisBtn, squadBtn, playerCmpBtn, teamCmpBtn, teamBtn);
        return sidebar;
    }

    private Button navButton(String text, Runnable action) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #b0b8d1; -fx-font-size: 14px; -fx-padding: 10 15; -fx-cursor: hand; -fx-alignment: center-left;");
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: #1e2a5e; -fx-text-fill: #00d4ff; -fx-font-size: 14px; -fx-padding: 10 15; -fx-cursor: hand; -fx-alignment: center-left; -fx-background-radius: 8;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #b0b8d1; -fx-font-size: 14px; -fx-padding: 10 15; -fx-cursor: hand; -fx-alignment: center-left;"));
        btn.setOnAction(e -> action.run());
        return btn;
    }

    // ============ DASHBOARD ============
    private void showDashboard() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #0f1535; -fx-background-color: #0f1535;");

        VBox dashboard = new VBox(20);
        dashboard.setPadding(new Insets(30));
        dashboard.setStyle("-fx-background-color: #0f1535;");

        Label heading = new Label("🏆 IPL Dashboard");
        heading.setStyle("-fx-text-fill: white; -fx-font-size: 28px; -fx-font-weight: bold;");

        // Summary bar
        HBox summary = new HBox(15);
        summary.setAlignment(Pos.CENTER);
        summary.getChildren().addAll(
            summaryCard("🏢 Teams",   String.valueOf(controller.countTeams()),   "#00d4ff"),
            summaryCard("👤 Players",  String.valueOf(controller.countPlayers()),  "#2ecc71"),
            summaryCard("📋 Matches",  String.valueOf(controller.countMatches()),  "#f39c12"),
            summaryCard("📊 Stats",    String.valueOf(controller.countStats()),    "#9b59b6")
        );

        // Awards section
        HBox awards = new HBox(15);
        awards.setAlignment(Pos.CENTER);

        awards.getChildren().addAll(
            createAwardCard("🏆 Orange Cap", controller.getOrangeCap(), "runs", "#ff6b00"),
            createAwardCard("🏆 Purple Cap", controller.getPurpleCap(), "wickets", "#9b59b6"),
            createAwardCard("💥 Longest Six", controller.getLongestSix(), "six_distance", "#e74c3c"),
            createAwardCard("⚡ Fastest Ball", controller.getFastestBall(), "ball_speed", "#3498db"),
            createAwardCard("🎯 Best Economy", controller.getMostEconomical(), "economy", "#2ecc71"),
            createAwardCard("🔥 Best SR", controller.getHighestStrikeRate(), "strike_rate", "#f39c12")
        );

        // Animated slide-in
        for (int i = 0; i < awards.getChildren().size(); i++) {
            var node = awards.getChildren().get(i);
            node.setTranslateY(50); node.setOpacity(0);
            TranslateTransition tt = new TranslateTransition(Duration.millis(400), node);
            tt.setToY(0); tt.setDelay(Duration.millis(i * 100));
            FadeTransition ft = new FadeTransition(Duration.millis(400), node);
            ft.setToValue(1); ft.setDelay(Duration.millis(i * 100));
            tt.play(); ft.play();
        }

        // Quick standings
        Label standLabel = new Label("📊 Points Table (Top 4)");
        standLabel.setStyle("-fx-text-fill: #00d4ff; -fx-font-size: 18px; -fx-font-weight: bold;");

        TableView<Team> quickTable = new TableView<>();
        quickTable.setStyle("-fx-background-color: #1a1f4e;");
        quickTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        quickTable.setFixedCellSize(48);
        TableColumn<Team, Void> qLogoCol = new TableColumn<>("");
        qLogoCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || getTableRow().getItem() == null) { setGraphic(null); return; }
                setGraphic(teamLogo(getTableRow().getItem().getTeamName(), 32));
            }
        });
        qLogoCol.setPrefWidth(45);
        quickTable.getColumns().add(qLogoCol);
        quickTable.getColumns().addAll(
            col("Team",  (Team t) -> t.getTeamName()),
            colInt("MP", (Team t) -> t.getMatchesPlayed()),
            colInt("W",  (Team t) -> t.getWins()),
            colInt("Pts",(Team t) -> t.getPoints()),
            colDbl("NRR",(Team t) -> t.getNetRunRate())
        );
        List<Team> teams = controller.getAllTeams();
        quickTable.setItems(FXCollections.observableArrayList(teams.subList(0, Math.min(4, teams.size()))));
        quickTable.setPrefHeight(240);

        dashboard.getChildren().addAll(heading, summary, awards, standLabel, quickTable);
        scroll.setContent(dashboard);
        setContent(scroll);
    }

    private VBox createAwardCard(String title, MatchStat stat, String type, String color) {
        VBox card = new VBox(6);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(15));
        card.setPrefWidth(165); card.setPrefHeight(155);
        card.setStyle("-fx-background-color: #1a1f4e; -fx-background-radius: 12; -fx-border-color: " + color + "; -fx-border-radius: 12; -fx-border-width: 1;");

        DropShadow glow = new DropShadow();
        glow.setColor(Color.web(color)); glow.setRadius(15); glow.setSpread(0.3);
        card.setEffect(glow);

        // Use cap image for orange/purple cap, emoji for others
        javafx.scene.Node icon;
        if (type.equals("runs")) {
            ImageView iv = capImage("orange_cap", 38);
            ScaleTransition pulse = new ScaleTransition(Duration.millis(800), iv);
            pulse.setFromX(1); pulse.setFromY(1); pulse.setToX(1.15); pulse.setToY(1.15);
            pulse.setCycleCount(Animation.INDEFINITE); pulse.setAutoReverse(true); pulse.play();
            icon = iv;
        } else if (type.equals("wickets")) {
            ImageView iv = capImage("purple_cap", 38);
            ScaleTransition pulse = new ScaleTransition(Duration.millis(800), iv);
            pulse.setFromX(1); pulse.setFromY(1); pulse.setToX(1.15); pulse.setToY(1.15);
            pulse.setCycleCount(Animation.INDEFINITE); pulse.setAutoReverse(true); pulse.play();
            icon = iv;
        } else {
            Label trophy = new Label(title.substring(0, 2));
            trophy.setStyle("-fx-font-size: 28px;");
            ScaleTransition pulse = new ScaleTransition(Duration.millis(800), trophy);
            pulse.setFromX(1); pulse.setFromY(1); pulse.setToX(1.2); pulse.setToY(1.2);
            pulse.setCycleCount(Animation.INDEFINITE); pulse.setAutoReverse(true); pulse.play();
            icon = trophy;
        }

        Label titleLabel = new Label(title.substring(2).trim());
        titleLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 11px; -fx-font-weight: bold;");

        String playerName = stat != null ? stat.getPlayerName() : "N/A";
        String value = "N/A";
        if (stat != null) {
            value = switch (type) {
                case "runs"        -> stat.getRuns() + " runs";
                case "wickets"     -> stat.getWickets() + " wkts";
                case "six_distance"-> String.format("%.1fm", stat.getSixDistance());
                case "ball_speed"  -> String.format("%.1f km/h", stat.getBallSpeed());
                case "economy"     -> String.format("%.2f", stat.getEconomyRate());
                case "strike_rate" -> String.format("%.2f", stat.getStrikeRate());
                default -> "";
            };
        }

        Label nameLabel = new Label(playerName);
        nameLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12px; -fx-font-weight: bold;");
        nameLabel.setWrapText(true); nameLabel.setTextAlignment(TextAlignment.CENTER);
        Label valLabel = new Label(value);
        valLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 13px;");

        card.getChildren().addAll(icon, titleLabel, nameLabel, valLabel);
        return card;
    }

    private ImageView capImage(String name, double size) {
        var stream = getClass().getResourceAsStream("/logos/" + name + ".png");
        if (stream == null) return new ImageView();
        ImageView iv = new ImageView(new Image(stream));
        iv.setFitWidth(size); iv.setFitHeight(size); iv.setPreserveRatio(true);
        return iv;
    }

    // ============ PLAYERS SCREEN ============
    private void showPlayerScreen() {
        VBox box = new VBox(15);
        box.setPadding(new Insets(30));
        box.setStyle("-fx-background-color: #0f1535;");

        Label heading = new Label("👤 Player Management");
        heading.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");

        // Form
        HBox form = new HBox(10);
        form.setAlignment(Pos.CENTER_LEFT);
        TextField nameField = styledField("Player Name");
        ComboBox<Team> teamCombo = new ComboBox<>(FXCollections.observableArrayList(controller.getAllTeams()));
        teamCombo.setPromptText("Select Team");
        teamCombo.setStyle("-fx-background-color: #1a1f4e; -fx-text-fill: white;");
        ComboBox<String> roleCombo = new ComboBox<>(FXCollections.observableArrayList("Batsman", "Bowler", "All-Rounder", "Wicket-Keeper"));
        roleCombo.setPromptText("Role");
        roleCombo.setStyle("-fx-background-color: #1a1f4e; -fx-text-fill: white;");
        Button addBtn = actionButton("➕ Add", "#2ecc71");

        form.getChildren().addAll(nameField, teamCombo, roleCombo, addBtn);

        // Table
        TableView<Player> table = new TableView<>();
        table.setStyle("-fx-background-color: #1a1f4e; -fx-text-fill: white;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        TableColumn<Player, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getPlayerId()).asObject());
        TableColumn<Player, String> nCol = new TableColumn<>("Name");
        nCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        TableColumn<Player, String> tCol = new TableColumn<>("Team");
        tCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTeamName()));
        TableColumn<Player, String> rCol = new TableColumn<>("Role");
        rCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole()));
        TableColumn<Player, Void> delCol = new TableColumn<>("Action");
        delCol.setCellFactory(col -> new TableCell<>() {
            private final Button del = actionButton("🗑", "#e74c3c");
            { del.setOnAction(e -> { controller.deletePlayer(getTableView().getItems().get(getIndex()).getPlayerId()); refreshPlayers(table); }); }
            @Override protected void updateItem(Void v, boolean empty) { super.updateItem(v, empty); setGraphic(empty ? null : del); }
        });

        table.getColumns().addAll(idCol, nCol, tCol, rCol, delCol);
        refreshPlayers(table);

        addBtn.setOnAction(e -> {
            if (nameField.getText().isEmpty() || teamCombo.getValue() == null || roleCombo.getValue() == null) return;
            Player p = new Player();
            p.setName(nameField.getText()); p.setTeamId(teamCombo.getValue().getTeamId()); p.setRole(roleCombo.getValue());
            controller.addPlayer(p);
            nameField.clear(); teamCombo.setValue(null); roleCombo.setValue(null);
            refreshPlayers(table);
            playBatHitAnimation(box);
        });

        // Search bar
        TextField search = styledField("🔍 Search player name...");
        search.setMaxWidth(300);
        ObservableList<Player> allPlayers = FXCollections.observableArrayList(controller.getAllPlayers());
        search.textProperty().addListener((obs, o, n) -> {
            String q = n.toLowerCase();
            table.setItems(allPlayers.filtered(p -> p.getName().toLowerCase().contains(q)
                || p.getTeamName().toLowerCase().contains(q)
                || p.getRole().toLowerCase().contains(q)));
        });

        box.getChildren().addAll(heading, form, search, table);
        setContent(box);
    }

    private void refreshPlayers(TableView<Player> table) {
        table.setItems(FXCollections.observableArrayList(controller.getAllPlayers()));
    }

    // ============ STATS SCREEN ============
    private void showStatsScreen() {
        VBox box = new VBox(15);
        box.setPadding(new Insets(30));
        box.setStyle("-fx-background-color: #0f1535;");

        Label heading = new Label("🏏 Match Statistics Entry");
        heading.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");

        // Form
        GridPane form = new GridPane();
        form.setHgap(10); form.setVgap(10);
        ComboBox<Player> playerCombo = new ComboBox<>(FXCollections.observableArrayList(controller.getAllPlayers()));
        playerCombo.setPromptText("Select Player");
        playerCombo.setStyle("-fx-background-color: #1a1f4e; -fx-text-fill: white;");
        TextField runsF = styledField("Runs"); TextField ballsF = styledField("Balls");
        TextField wktsF = styledField("Wickets"); TextField oversF = styledField("Overs");
        TextField rcF = styledField("Runs Conceded"); TextField speedF = styledField("Ball Speed");
        TextField sixF = styledField("Six Distance"); TextField inningsF = styledField("Innings (1)");
        TextField notOutF = styledField("Not Out (0/1)");

        form.add(new Label("Player:") {{ setStyle("-fx-text-fill: #b0b8d1;"); }}, 0, 0); form.add(playerCombo, 1, 0);
        form.add(new Label("Runs:") {{ setStyle("-fx-text-fill: #b0b8d1;"); }}, 0, 1); form.add(runsF, 1, 1);
        form.add(new Label("Balls:") {{ setStyle("-fx-text-fill: #b0b8d1;"); }}, 2, 1); form.add(ballsF, 3, 1);
        form.add(new Label("Wickets:") {{ setStyle("-fx-text-fill: #b0b8d1;"); }}, 0, 2); form.add(wktsF, 1, 2);
        form.add(new Label("Overs:") {{ setStyle("-fx-text-fill: #b0b8d1;"); }}, 2, 2); form.add(oversF, 3, 2);
        form.add(new Label("Runs Conceded:") {{ setStyle("-fx-text-fill: #b0b8d1;"); }}, 0, 3); form.add(rcF, 1, 3);
        form.add(new Label("Ball Speed:") {{ setStyle("-fx-text-fill: #b0b8d1;"); }}, 2, 3); form.add(speedF, 3, 3);
        form.add(new Label("Six Distance:") {{ setStyle("-fx-text-fill: #b0b8d1;"); }}, 0, 4); form.add(sixF, 1, 4);
        form.add(new Label("Innings:") {{ setStyle("-fx-text-fill: #b0b8d1;"); }}, 2, 4); form.add(inningsF, 3, 4);
        form.add(new Label("Not Out:") {{ setStyle("-fx-text-fill: #b0b8d1;"); }}, 0, 5); form.add(notOutF, 1, 5);

        Button addBtn = actionButton("➕ Add Stats", "#00d4ff");

        // Stats table
        TableView<MatchStat> table = new TableView<>();
        table.setStyle("-fx-background-color: #1a1f4e;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        table.getColumns().addAll(
            col("Player", (MatchStat s) -> s.getPlayerName()),
            colInt("Runs", (MatchStat s) -> s.getRuns()),
            colInt("Balls", (MatchStat s) -> s.getBalls()),
            colDbl("SR", (MatchStat s) -> s.getStrikeRate()),
            colDbl("Avg", (MatchStat s) -> s.getBattingAverage()),
            colInt("Wkts", (MatchStat s) -> s.getWickets()),
            colDbl("Overs", (MatchStat s) -> s.getOvers()),
            colDbl("Econ", (MatchStat s) -> s.getEconomyRate()),
            colDbl("Speed", (MatchStat s) -> s.getBallSpeed()),
            colDbl("6 Dist", (MatchStat s) -> s.getSixDistance())
        );
        refreshStats(table);

        addBtn.setOnAction(e -> {
            if (playerCombo.getValue() == null) return;
            MatchStat s = new MatchStat();
            s.setPlayerId(playerCombo.getValue().getPlayerId());
            s.setRuns(parseInt(runsF)); s.setBalls(parseInt(ballsF));
            s.setWickets(parseInt(wktsF)); s.setOvers(parseDouble(oversF));
            s.setRunsConceded(parseInt(rcF)); s.setBallSpeed(parseDouble(speedF));
            s.setSixDistance(parseDouble(sixF));
            controller.addStat(s);
            refreshStats(table);
            playBatHitAnimation(box);
            runsF.clear(); ballsF.clear(); wktsF.clear(); oversF.clear();
            rcF.clear(); speedF.clear(); sixF.clear(); inningsF.clear(); notOutF.clear();
        });

        box.getChildren().addAll(heading, form, addBtn, table);
        setContent(box);
    }

    private void refreshStats(TableView<MatchStat> table) {
        table.setItems(FXCollections.observableArrayList(controller.getAllStats()));
    }

    // ============ MATCH SCREEN ============
    private void showMatchScreen() {
        VBox box = new VBox(15);
        box.setPadding(new Insets(30));
        box.setStyle("-fx-background-color: #0f1535;");

        Label heading = new Label("📋 Match Entry");
        heading.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");

        ObservableList<Team> teams = FXCollections.observableArrayList(controller.getAllTeams());
        ComboBox<Team> t1Combo = new ComboBox<>(teams); t1Combo.setPromptText("Team 1");
        t1Combo.setStyle("-fx-background-color: #1a1f4e;");
        ComboBox<Team> t2Combo = new ComboBox<>(teams); t2Combo.setPromptText("Team 2");
        t2Combo.setStyle("-fx-background-color: #1a1f4e;");
        TextField s1 = styledField("Team 1 Score"); TextField s2 = styledField("Team 2 Score");
        TextField o1 = styledField("Team 1 Overs"); TextField o2 = styledField("Team 2 Overs");
        ComboBox<Team> winCombo = new ComboBox<>(teams); winCombo.setPromptText("Winner");
        winCombo.setStyle("-fx-background-color: #1a1f4e;");

        GridPane form = new GridPane(); form.setHgap(10); form.setVgap(10);
        form.add(label("Team 1:"), 0, 0); form.add(t1Combo, 1, 0);
        form.add(label("Team 2:"), 2, 0); form.add(t2Combo, 3, 0);
        form.add(label("Score 1:"), 0, 1); form.add(s1, 1, 1);
        form.add(label("Score 2:"), 2, 1); form.add(s2, 3, 1);
        form.add(label("Overs 1:"), 0, 2); form.add(o1, 1, 2);
        form.add(label("Overs 2:"), 2, 2); form.add(o2, 3, 2);
        form.add(label("Winner:"), 0, 3); form.add(winCombo, 1, 3);

        Button addBtn = actionButton("➕ Add Match", "#2ecc71");

        TableView<Match> table = new TableView<>();
        table.setStyle("-fx-background-color: #1a1f4e;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        TableColumn<Match, Void> delMatchCol = new TableColumn<>("Del");
        delMatchCol.setCellFactory(col -> new TableCell<>() {
            private final Button del = actionButton("🗑", "#e74c3c");
            { del.setOnAction(e -> { controller.deleteMatch(getTableView().getItems().get(getIndex()).getMatchId()); refreshMatches(table); }); }
            @Override protected void updateItem(Void v, boolean empty) { super.updateItem(v, empty); setGraphic(empty ? null : del); }
        });
        table.getColumns().addAll(
            colInt("ID", (Match m) -> m.getMatchId()),
            col("Team 1", (Match m) -> m.getTeam1Name()),
            colInt("Score", (Match m) -> m.getTeam1Score()),
            col("Team 2", (Match m) -> m.getTeam2Name()),
            colInt("Score", (Match m) -> m.getTeam2Score()),
            col("Winner", (Match m) -> m.getWinnerName() != null ? m.getWinnerName() : "Tie"),
            delMatchCol
        );
        refreshMatches(table);

        addBtn.setOnAction(e -> {
            if (t1Combo.getValue() == null || t2Combo.getValue() == null) return;
            Match m = new Match();
            m.setTeam1Id(t1Combo.getValue().getTeamId()); m.setTeam2Id(t2Combo.getValue().getTeamId());
            m.setTeam1Score(parseInt(s1)); m.setTeam2Score(parseInt(s2));
            m.setTeam1Overs(parseDouble(o1) == 0 ? 20 : parseDouble(o1));
            m.setTeam2Overs(parseDouble(o2) == 0 ? 20 : parseDouble(o2));
            if (winCombo.getValue() != null) m.setWinnerTeamId(winCombo.getValue().getTeamId());
            controller.addMatch(m);
            refreshMatches(table);
        });

        box.getChildren().addAll(heading, form, addBtn, table);
        setContent(box);
    }

    private void refreshMatches(TableView<Match> table) {
        table.setItems(FXCollections.observableArrayList(controller.getAllMatches()));
    }

    // ============ STANDINGS SCREEN ============
    private void showStandingsScreen() {
        VBox box = new VBox(15);
        box.setPadding(new Insets(30));
        box.setStyle("-fx-background-color: #0f1535;");

        Label heading = new Label("🏆 Points Table");
        heading.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");

        TableView<Team> table = new TableView<>();
        table.setStyle("-fx-background-color: #1a1f4e;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setFixedCellSize(52);

        // Logo column
        TableColumn<Team, Void> logoCol = new TableColumn<>("");
        logoCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || getTableRow().getItem() == null) { setGraphic(null); return; }
                setGraphic(teamLogo(getTableRow().getItem().getTeamName(), 36));
            }
        });
        logoCol.setPrefWidth(50);

        table.getColumns().add(logoCol);
        table.getColumns().addAll(
            col("Team",  (Team t) -> t.getTeamName()),
            colInt("MP", (Team t) -> t.getMatchesPlayed()),
            colInt("W",  (Team t) -> t.getWins()),
            colInt("L",  (Team t) -> t.getLosses()),
            colInt("Pts",(Team t) -> t.getPoints()),
            colDbl("NRR",(Team t) -> t.getNetRunRate()),
            col("Win%",  (Team t) -> t.getMatchesPlayed() > 0
                ? String.format("%.0f%%", (t.getWins() * 100.0 / t.getMatchesPlayed())) : "0%"),
            col("Form",  (Team t) -> {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < Math.min(t.getWins(), 5); i++) sb.append("✅");
                for (int i = 0; i < Math.min(t.getLosses(), 5); i++) sb.append("❌");
                return sb.toString();
            })
        );
        table.setItems(FXCollections.observableArrayList(controller.getAllTeams()));

        Button refreshBtn = actionButton("🔄 Refresh", "#00d4ff");
        refreshBtn.setOnAction(e -> {
            FadeTransition fade = new FadeTransition(Duration.millis(200), table);
            fade.setFromValue(1); fade.setToValue(0.3);
            fade.setOnFinished(ev -> {
                table.setItems(FXCollections.observableArrayList(controller.getAllTeams()));
                FadeTransition fadeIn = new FadeTransition(Duration.millis(300), table);
                fadeIn.setFromValue(0.3); fadeIn.setToValue(1); fadeIn.play();
            });
            fade.play();
        });

        box.getChildren().addAll(heading, refreshBtn, table);
        setContent(box);
    }

    private TableView<Team> createPointsTable() {
        TableView<Team> table = new TableView<>();
        table.setStyle("-fx-background-color: #1a1f4e;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.getColumns().addAll(
            col("Team", (Team t) -> t.getTeamName()),
            colInt("MP", (Team t) -> t.getMatchesPlayed()),
            colInt("W",  (Team t) -> t.getWins()),
            colInt("L",  (Team t) -> t.getLosses()),
            colInt("Pts",(Team t) -> t.getPoints()),
            colDbl("NRR",(Team t) -> t.getNetRunRate()),
            col("Win%",  (Team t) -> t.getMatchesPlayed() > 0
                ? String.format("%.0f%%", (t.getWins() * 100.0 / t.getMatchesPlayed())) : "0%"),
            col("Form",  (Team t) -> {
                int w = t.getWins(), l = t.getLosses();
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < Math.min(w, 3); i++) sb.append("✅");
                for (int i = 0; i < Math.min(l, 3); i++) sb.append("❌");
                return sb.toString();
            })
        );
        return table;
    }

    // ============ TEAM SCREEN ============
    private void showTeamScreen() {
        VBox box = new VBox(15);
        box.setPadding(new Insets(30));
        box.setStyle("-fx-background-color: #0f1535;");

        Label heading = new Label("🏢 Team Management");
        heading.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");

        HBox form = new HBox(10);
        form.setAlignment(Pos.CENTER_LEFT);
        TextField nameField = styledField("Team Name");
        Button addBtn = actionButton("➕ Add Team", "#2ecc71");

        form.getChildren().addAll(nameField, addBtn);

        TableView<Team> table = new TableView<>();
        table.setStyle("-fx-background-color: #1a1f4e;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        TableColumn<Team, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getTeamId()).asObject());
        TableColumn<Team, String> nCol = new TableColumn<>("Team Name");
        nCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTeamName()));
        TableColumn<Team, Void> delCol = new TableColumn<>("Action");
        delCol.setCellFactory(col -> new TableCell<>() {
            private final Button del = actionButton("🗑 Delete", "#e74c3c");
            { del.setOnAction(e -> { controller.deleteTeam(getTableView().getItems().get(getIndex()).getTeamId()); refreshTeams(table); }); }
            @Override protected void updateItem(Void v, boolean empty) { super.updateItem(v, empty); setGraphic(empty ? null : del); }
        });
        table.getColumns().addAll(idCol, nCol, delCol);
        refreshTeams(table);

        addBtn.setOnAction(e -> {
            if (nameField.getText().isEmpty()) return;
            Team t = new Team(); t.setTeamName(nameField.getText());
            controller.addTeam(t); nameField.clear(); refreshTeams(table);
        });

        box.getChildren().addAll(heading, form, table);
        setContent(box);
    }

    private void refreshTeams(TableView<Team> table) {
        table.setItems(FXCollections.observableArrayList(controller.getAllTeams()));
    }

    // ============ LEADERBOARDS SCREEN ============
    private void showLeaderboardsScreen() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #0f1535; -fx-background-color: #0f1535;");

        VBox box = new VBox(25);
        box.setPadding(new Insets(30));
        box.setStyle("-fx-background-color: #0f1535;");

        Label heading = new Label("📊 Leaderboards — Top 5");
        heading.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");
        box.getChildren().add(heading);

        // Row 1: Orange Cap + Purple Cap
        HBox row1 = new HBox(20);
        row1.getChildren().addAll(
            leaderTable("🏆 Orange Cap — Most Runs", "#ff6b00",
                controller.getTop5OrangeCap(),
                new String[]{"Player", "Runs", "Balls", "SR"},
                s -> new String[]{s.getPlayerName(), String.valueOf(s.getRuns()), String.valueOf(s.getBalls()), String.format("%.1f", s.getStrikeRate())}),
            leaderTable("🏆 Purple Cap — Most Wickets", "#9b59b6",
                controller.getTop5PurpleCap(),
                new String[]{"Player", "Wkts", "Overs", "Econ"},
                s -> new String[]{s.getPlayerName(), String.valueOf(s.getWickets()), String.format("%.1f", s.getOvers()), String.format("%.2f", s.getEconomyRate())})
        );

        // Row 2: Batting Avg + Strike Rate
        HBox row2 = new HBox(20);
        row2.getChildren().addAll(
            leaderTable("📊 Batting Average", "#f39c12",
                controller.getTop5BattingAverage(),
                new String[]{"Player", "Runs", "Innings", "Avg"},
                s -> new String[]{s.getPlayerName(), String.valueOf(s.getRuns()), String.valueOf(s.getInnings()), String.format("%.2f", s.getBattingAverage())}),
            leaderTable("🔥 Best Strike Rate", "#e67e22",
                controller.getTop5StrikeRate(),
                new String[]{"Player", "Runs", "Balls", "SR"},
                s -> new String[]{s.getPlayerName(), String.valueOf(s.getRuns()), String.valueOf(s.getBalls()), String.format("%.2f", s.getStrikeRate())})
        );

        // Row 3: Economy + Fastest Ball
        HBox row3 = new HBox(20);
        row3.getChildren().addAll(
            leaderTable("🎯 Best Economy", "#2ecc71",
                controller.getTop5Economy(),
                new String[]{"Player", "Overs", "Runs", "Econ"},
                s -> new String[]{s.getPlayerName(), String.format("%.1f", s.getOvers()), String.valueOf(s.getRunsConceded()), String.format("%.2f", s.getEconomyRate())}),
            leaderTable("⚡ Fastest Ball", "#3498db",
                controller.getTop5FastestBall(),
                new String[]{"Player", "Speed (km/h)"},
                s -> new String[]{s.getPlayerName(), String.format("%.1f", s.getBallSpeed())})
        );

        // Row 4: Longest Six
        HBox row4 = new HBox(20);
        row4.getChildren().add(
            leaderTable("💥 Longest Six", "#e74c3c",
                controller.getTop5LongestSix(),
                new String[]{"Player", "Distance (m)"},
                s -> new String[]{s.getPlayerName(), String.format("%.1fm", s.getSixDistance())})
        );

        box.getChildren().addAll(row1, row2, row3, row4);
        scroll.setContent(box);
        setContent(scroll);
    }

    private VBox leaderTable(String title, String color, List<MatchStat> data,
                              String[] headers, java.util.function.Function<MatchStat, String[]> rowFn) {
        VBox card = new VBox(8);
        card.setStyle("-fx-background-color: #1a1f4e; -fx-background-radius: 10; -fx-border-color: " + color + "; -fx-border-radius: 10; -fx-border-width: 1; -fx-padding: 15;");
        card.setPrefWidth(520);
        HBox.setHgrow(card, javafx.scene.layout.Priority.ALWAYS);

        HBox titleRow = new HBox(8);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        if (title.contains("Orange Cap")) titleRow.getChildren().add(capImage("orange_cap", 22));
        else if (title.contains("Purple Cap")) titleRow.getChildren().add(capImage("purple_cap", 22));
        Label lbl = new Label(title);
        lbl.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 14px; -fx-font-weight: bold;");
        titleRow.getChildren().add(lbl);
        card.getChildren().add(titleRow);

        TableView<MatchStat> table = new TableView<>();
        table.setStyle("-fx-background-color: #0f1535;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPrefHeight(200);
        table.setFixedCellSize(36);

        // Rank column
        TableColumn<MatchStat, String> rankCol = new TableColumn<>("#");
        rankCol.setCellValueFactory(cd -> {
            int idx = table.getItems().indexOf(cd.getValue()) + 1;
            return new SimpleStringProperty(switch(idx) { case 1 -> "🥇"; case 2 -> "🥈"; case 3 -> "🥉"; default -> String.valueOf(idx); });
        });
        rankCol.setPrefWidth(35);
        table.getColumns().add(rankCol);

        for (int i = 0; i < headers.length; i++) {
            final int col = i;
            TableColumn<MatchStat, String> c = new TableColumn<>(headers[col]);
            c.setCellValueFactory(cd -> new SimpleStringProperty(rowFn.apply(cd.getValue())[col]));
            table.getColumns().add(c);
        }

        table.setItems(FXCollections.observableArrayList(data));
        card.getChildren().add(table);
        return card;
    }

    // ============ TEAM ANALYSIS SCREEN ============
    private void showTeamAnalysisScreen() {
        VBox box = new VBox(20);
        box.setPadding(new Insets(30));
        box.setStyle("-fx-background-color: #0f1535;");

        Label heading = new Label("🔬 Team Analysis");
        heading.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");

        ComboBox<Team> teamPicker = new ComboBox<>(FXCollections.observableArrayList(controller.getAllTeams()));
        teamPicker.setPromptText("Select a Team");
        teamPicker.setStyle("-fx-background-color: #1a1f4e; -fx-text-fill: white;");
        teamPicker.setPrefWidth(260);

        VBox resultBox = new VBox(15);

        teamPicker.setOnAction(e -> {
            resultBox.getChildren().clear();
            Team t = teamPicker.getValue();
            if (t == null) return;

            // Logo + team name header
            HBox teamHeader = new HBox(15);
            teamHeader.setAlignment(Pos.CENTER_LEFT);
            teamHeader.setStyle("-fx-background-color: #1a1f4e; -fx-background-radius: 12; -fx-padding: 15;");
            ImageView logo = teamLogo(t.getTeamName(), 72);
            Label tName = new Label(t.getTeamName());
            tName.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold;");
            teamHeader.getChildren().addAll(logo, tName);

            // Stat cards row
            double winPct = t.getMatchesPlayed() > 0 ? (t.getWins() * 100.0 / t.getMatchesPlayed()) : 0;
            HBox cards = new HBox(15);
            cards.getChildren().addAll(
                infoCard("🏆 Wins",    String.valueOf(t.getWins()),    "#2ecc71"),
                infoCard("❌ Losses",  String.valueOf(t.getLosses()),  "#e74c3c"),
                infoCard("📊 Points",  String.valueOf(t.getPoints()),  "#f39c12"),
                infoCard("📈 Win %",   String.format("%.0f%%", winPct), "#00d4ff"),
                infoCard("⚡ NRR",     String.format("%.3f", t.getNetRunRate()), "#9b59b6")
            );

            // Top scorer
            List<MatchStat> teamStats = controller.getStatsByTeam(t.getTeamId());
            String topScorer = teamStats.stream()
                .collect(java.util.stream.Collectors.groupingBy(MatchStat::getPlayerName,
                    java.util.stream.Collectors.summingInt(MatchStat::getRuns)))
                .entrySet().stream().max(java.util.Map.Entry.comparingByValue())
                .map(en -> en.getKey() + " — " + en.getValue() + " runs").orElse("N/A");

            String topWickets = teamStats.stream()
                .collect(java.util.stream.Collectors.groupingBy(MatchStat::getPlayerName,
                    java.util.stream.Collectors.summingInt(MatchStat::getWickets)))
                .entrySet().stream().max(java.util.Map.Entry.comparingByValue())
                .map(en -> en.getKey() + " — " + en.getValue() + " wkts").orElse("N/A");

            HBox highlights = new HBox(15);
            highlights.getChildren().addAll(
                infoCard("🏏 Top Scorer",   topScorer,   "#ff6b00"),
                infoCard("🎯 Top Wickets", topWickets,  "#9b59b6")
            );

            // Squad table
            Label squadLbl = new Label("👥 Squad ("+controller.getPlayersByTeam(t.getTeamId()).size()+" players)");
            squadLbl.setStyle("-fx-text-fill: #00d4ff; -fx-font-size: 14px; -fx-font-weight: bold;");

            TableView<Player> squadTable = new TableView<>();
            squadTable.setStyle("-fx-background-color: #1a1f4e;");
            squadTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
            squadTable.setPrefHeight(280);
            squadTable.getColumns().addAll(
                col("Name", Player::getName),
                col("Role", Player::getRole)
            );
            squadTable.setItems(FXCollections.observableArrayList(controller.getPlayersByTeam(t.getTeamId())));

            resultBox.getChildren().addAll(teamHeader, cards, highlights, squadLbl, squadTable);
        });

        box.getChildren().addAll(heading, teamPicker, resultBox);
        setContent(new ScrollPane(box) {{ setFitToWidth(true); setStyle("-fx-background: #0f1535; -fx-background-color: #0f1535;"); }});
    }

    // ============ SQUAD VIEWER SCREEN ============
    private void showSquadScreen() {
        VBox box = new VBox(15);
        box.setPadding(new Insets(30));
        box.setStyle("-fx-background-color: #0f1535;");

        Label heading = new Label("👥 IPL 2024 Squad Viewer");
        heading.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");

        // Role filter
        HBox filterRow = new HBox(10);
        filterRow.setAlignment(Pos.CENTER_LEFT);
        ComboBox<Team> teamFilter = new ComboBox<>(FXCollections.observableArrayList(controller.getAllTeams()));
        teamFilter.setPromptText("All Teams");
        teamFilter.setStyle("-fx-background-color: #1a1f4e;");
        ComboBox<String> roleFilter = new ComboBox<>(FXCollections.observableArrayList(
            "All Roles", "Batsman", "Bowler", "All-Rounder", "Wicket-Keeper"));
        roleFilter.setValue("All Roles");
        roleFilter.setStyle("-fx-background-color: #1a1f4e;");
        TextField searchF = styledField("🔍 Search player...");
        searchF.setPrefWidth(220);
        filterRow.getChildren().addAll(label("Team:"), teamFilter, label("Role:"), roleFilter, searchF);

        TableView<Player> table = new TableView<>();
        table.setStyle("-fx-background-color: #1a1f4e;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setFixedCellSize(48);

        // Team logo column
        TableColumn<Player, Void> logoCol = new TableColumn<>("");
        logoCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || getTableRow().getItem() == null) { setGraphic(null); return; }
                setGraphic(teamLogo(getTableRow().getItem().getTeamName(), 32));
            }
        });
        logoCol.setPrefWidth(45);

        table.getColumns().addAll(
            logoCol,
            col("Name",  Player::getName),
            col("Team",  Player::getTeamName),
            col("Role",  Player::getRole)
        );

        // Player click -> profile popup
        table.setRowFactory(tv -> {
            TableRow<Player> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) showPlayerProfile(row.getItem());
            });
            return row;
        });

        ObservableList<Player> all = FXCollections.observableArrayList(controller.getAllPlayers());

        Runnable applyFilter = () -> {
            String q    = searchF.getText().toLowerCase();
            String role = roleFilter.getValue();
            Team   team = teamFilter.getValue();
            table.setItems(all.filtered(p ->
                (team == null || p.getTeamId() == team.getTeamId()) &&
                ("All Roles".equals(role) || p.getRole().equals(role)) &&
                (q.isEmpty() || p.getName().toLowerCase().contains(q))
            ));
        };

        searchF.textProperty().addListener((o, a, b) -> applyFilter.run());
        teamFilter.setOnAction(e -> applyFilter.run());
        roleFilter.setOnAction(e -> applyFilter.run());
        applyFilter.run();

        Label hint = new Label("💡 Double-click a player to view profile");
        hint.setStyle("-fx-text-fill: #666; -fx-font-size: 11px;");

        box.getChildren().addAll(heading, filterRow, hint, table);
        setContent(box);
    }

    private void showPlayerProfile(Player p) {
        Stage popup = new Stage();
        popup.setTitle("👤 " + p.getName());

        VBox box = new VBox(12);
        box.setPadding(new Insets(25));
        box.setStyle("-fx-background-color: #0f1535;");
        box.setPrefWidth(420);

        Label name = new Label(p.getName());
        name.setStyle("-fx-text-fill: #00d4ff; -fx-font-size: 22px; -fx-font-weight: bold;");
        HBox infoRow = new HBox(12);
        infoRow.setAlignment(Pos.CENTER_LEFT);
        infoRow.getChildren().addAll(teamLogo(p.getTeamName(), 40),
            new Label(p.getTeamName() + "   \u2022   " + p.getRole()) {{
                setStyle("-fx-text-fill: #b0b8d1; -fx-font-size: 13px;");
            }});
        Label info = new Label("🏢 " + p.getTeamName() + "   •   " + p.getRole());
        info.setStyle("-fx-text-fill: #b0b8d1; -fx-font-size: 13px;");

        // Career stats aggregated
        List<MatchStat> stats = controller.getAllStats().stream()
            .filter(s -> s.getPlayerId() == p.getPlayerId()).collect(Collectors.toList());

        int totalRuns = stats.stream().mapToInt(MatchStat::getRuns).sum();
        int totalBalls = stats.stream().mapToInt(MatchStat::getBalls).sum();
        int totalWkts = stats.stream().mapToInt(MatchStat::getWickets).sum();
        double totalOvers = stats.stream().mapToDouble(MatchStat::getOvers).sum();
        int totalRC = stats.stream().mapToInt(MatchStat::getRunsConceded).sum();
        double maxSix = stats.stream().mapToDouble(MatchStat::getSixDistance).max().orElse(0);
        double maxSpeed = stats.stream().mapToDouble(MatchStat::getBallSpeed).max().orElse(0);
        double sr = totalBalls > 0 ? (totalRuns * 100.0 / totalBalls) : 0;
        double econ = totalOvers > 0 ? totalRC / totalOvers : 0;

        GridPane grid = new GridPane();
        grid.setHgap(20); grid.setVgap(10);
        String[][] rows = {
            {"🏏 Runs", String.valueOf(totalRuns)},
            {"🔵 Balls Faced", String.valueOf(totalBalls)},
            {"📊 Strike Rate", String.format("%.2f", sr)},
            {"🎯 Wickets", String.valueOf(totalWkts)},
            {"⏱ Overs Bowled", String.format("%.1f", totalOvers)},
            {"💰 Economy", String.format("%.2f", econ)},
            {"💥 Best Six", maxSix > 0 ? String.format("%.1fm", maxSix) : "N/A"},
            {"⚡ Best Speed", maxSpeed > 0 ? String.format("%.1f km/h", maxSpeed) : "N/A"},
            {"🏋 Innings", String.valueOf(stats.size())}
        };
        for (int i = 0; i < rows.length; i++) {
            Label k = new Label(rows[i][0]); k.setStyle("-fx-text-fill: #b0b8d1;");
            Label v = new Label(rows[i][1]); v.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
            grid.add(k, 0, i); grid.add(v, 1, i);
        }

        box.getChildren().addAll(name, infoRow, new Separator(), grid);
        popup.setScene(new javafx.scene.Scene(box));
        popup.show();
    }

    // ============ PLAYER COMPARISON SCREEN ============
    private void showPlayerCompareScreen() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #0f1535; -fx-background-color: #0f1535;");

        VBox box = new VBox(20);
        box.setPadding(new Insets(30));
        box.setStyle("-fx-background-color: #0f1535;");

        Label heading = new Label("⚔️ Player Comparison");
        heading.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");

        ObservableList<Player> allPlayers = FXCollections.observableArrayList(controller.getAllPlayers());
        ComboBox<Player> p1Combo = new ComboBox<>(allPlayers);
        p1Combo.setPromptText("Select Player 1");
        p1Combo.setStyle("-fx-background-color: #1a1f4e;");
        p1Combo.setPrefWidth(240);

        ComboBox<Player> p2Combo = new ComboBox<>(allPlayers);
        p2Combo.setPromptText("Select Player 2");
        p2Combo.setStyle("-fx-background-color: #1a1f4e;");
        p2Combo.setPrefWidth(240);

        Button compareBtn = actionButton("⚔️ Compare", "#00d4ff");

        HBox selRow = new HBox(15);
        selRow.setAlignment(Pos.CENTER_LEFT);
        selRow.getChildren().addAll(label("Player 1:"), p1Combo, label("vs"), p2Combo, compareBtn);

        VBox resultBox = new VBox(20);

        compareBtn.setOnAction(e -> {
            resultBox.getChildren().clear();
            Player p1 = p1Combo.getValue();
            Player p2 = p2Combo.getValue();
            if (p1 == null || p2 == null) return;

            List<MatchStat> s1 = controller.getAllStats().stream()
                .filter(s -> s.getPlayerId() == p1.getPlayerId()).collect(Collectors.toList());
            List<MatchStat> s2 = controller.getAllStats().stream()
                .filter(s -> s.getPlayerId() == p2.getPlayerId()).collect(Collectors.toList());

            int runs1 = s1.stream().mapToInt(MatchStat::getRuns).sum();
            int runs2 = s2.stream().mapToInt(MatchStat::getRuns).sum();
            int balls1 = s1.stream().mapToInt(MatchStat::getBalls).sum();
            int balls2 = s2.stream().mapToInt(MatchStat::getBalls).sum();
            int wkts1 = s1.stream().mapToInt(MatchStat::getWickets).sum();
            int wkts2 = s2.stream().mapToInt(MatchStat::getWickets).sum();
            double overs1 = s1.stream().mapToDouble(MatchStat::getOvers).sum();
            double overs2 = s2.stream().mapToDouble(MatchStat::getOvers).sum();
            int rc1 = s1.stream().mapToInt(MatchStat::getRunsConceded).sum();
            int rc2 = s2.stream().mapToInt(MatchStat::getRunsConceded).sum();
            double sr1 = balls1 > 0 ? runs1 * 100.0 / balls1 : 0;
            double sr2 = balls2 > 0 ? runs2 * 100.0 / balls2 : 0;
            double econ1 = overs1 > 0 ? rc1 / overs1 : 0;
            double econ2 = overs2 > 0 ? rc2 / overs2 : 0;
            double maxSix1 = s1.stream().mapToDouble(MatchStat::getSixDistance).max().orElse(0);
            double maxSix2 = s2.stream().mapToDouble(MatchStat::getSixDistance).max().orElse(0);
            double maxSpd1 = s1.stream().mapToDouble(MatchStat::getBallSpeed).max().orElse(0);
            double maxSpd2 = s2.stream().mapToDouble(MatchStat::getBallSpeed).max().orElse(0);
            double avg1 = s1.size() > 0 ? (double) runs1 / s1.size() : 0;
            double avg2 = s2.size() > 0 ? (double) runs2 / s2.size() : 0;

            // Player header cards
            HBox headers = new HBox(20);
            headers.setAlignment(Pos.CENTER);
            headers.getChildren().addAll(
                playerHeaderCard(p1, "#00d4ff"),
                new Label("VS") {{ setStyle("-fx-text-fill: white; -fx-font-size: 28px; -fx-font-weight: bold;"); }},
                playerHeaderCard(p2, "#f39c12")
            );

            // Comparison rows
            String[][] stats = {
                {"Innings",      String.valueOf(s1.size()),                    String.valueOf(s2.size()),                    "higher"},
                {"Total Runs",   String.valueOf(runs1),                        String.valueOf(runs2),                        "higher"},
                {"Balls Faced",  String.valueOf(balls1),                       String.valueOf(balls2),                       "higher"},
                {"Strike Rate",  String.format("%.2f", sr1),                  String.format("%.2f", sr2),                   "higher"},
                {"Batting Avg",  String.format("%.2f", avg1),                 String.format("%.2f", avg2),                  "higher"},
                {"Wickets",      String.valueOf(wkts1),                        String.valueOf(wkts2),                        "higher"},
                {"Overs Bowled", String.format("%.1f", overs1),               String.format("%.1f", overs2),               "higher"},
                {"Economy Rate", String.format("%.2f", econ1),                String.format("%.2f", econ2),                 "lower"},
                {"Best Six (m)", maxSix1 > 0 ? String.format("%.1f", maxSix1) : "N/A", maxSix2 > 0 ? String.format("%.1f", maxSix2) : "N/A", "higher"},
                {"Best Speed",   maxSpd1 > 0 ? String.format("%.1f", maxSpd1) : "N/A", maxSpd2 > 0 ? String.format("%.1f", maxSpd2) : "N/A", "higher"}
            };

            double[] v1arr = {s1.size(), runs1, balls1, sr1, avg1, wkts1, overs1, econ1, maxSix1, maxSpd1};
            double[] v2arr = {s2.size(), runs2, balls2, sr2, avg2, wkts2, overs2, econ2, maxSix2, maxSpd2};

            GridPane grid = new GridPane();
            grid.setHgap(10); grid.setVgap(8);
            grid.setPadding(new Insets(15));
            grid.setStyle("-fx-background-color: #1a1f4e; -fx-background-radius: 10;");

            // Header row
            Label h1 = new Label(p1.getName()); h1.setStyle("-fx-text-fill: #00d4ff; -fx-font-weight: bold; -fx-font-size: 13px;");
            Label hm = new Label("Stat");        hm.setStyle("-fx-text-fill: #b0b8d1; -fx-font-weight: bold; -fx-font-size: 13px;");
            Label h2 = new Label(p2.getName()); h2.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold; -fx-font-size: 13px;");
            GridPane.setHalignment(h1, javafx.geometry.HPos.CENTER);
            GridPane.setHalignment(h2, javafx.geometry.HPos.CENTER);
            GridPane.setHalignment(hm, javafx.geometry.HPos.CENTER);
            grid.add(h1, 0, 0); grid.add(hm, 1, 0); grid.add(h2, 2, 0);
            grid.getColumnConstraints().addAll(
                colConstraint(200), colConstraint(160), colConstraint(200));

            for (int i = 0; i < stats.length; i++) {
                String label1 = stats[i][1], label2 = stats[i][2];
                boolean lower = stats[i][3].equals("lower");
                double d1 = v1arr[i], d2 = v2arr[i];
                boolean p1wins = lower ? d1 < d2 : d1 > d2;
                boolean p2wins = lower ? d2 < d1 : d2 > d1;

                Label lv1 = new Label(label1);
                lv1.setStyle("-fx-text-fill: " + (p1wins ? "#2ecc71" : p2wins ? "#e74c3c" : "white") +
                    "; -fx-font-size: 13px; -fx-font-weight: " + (p1wins ? "bold" : "normal") + ";");
                Label lstat = new Label(stats[i][0]);
                lstat.setStyle("-fx-text-fill: #b0b8d1; -fx-font-size: 12px;");
                Label lv2 = new Label(label2);
                lv2.setStyle("-fx-text-fill: " + (p2wins ? "#2ecc71" : p1wins ? "#e74c3c" : "white") +
                    "; -fx-font-size: 13px; -fx-font-weight: " + (p2wins ? "bold" : "normal") + ";");

                GridPane.setHalignment(lv1, javafx.geometry.HPos.CENTER);
                GridPane.setHalignment(lstat, javafx.geometry.HPos.CENTER);
                GridPane.setHalignment(lv2, javafx.geometry.HPos.CENTER);
                grid.add(lv1, 0, i + 1); grid.add(lstat, 1, i + 1); grid.add(lv2, 2, i + 1);
            }

            // Winner banner
            int p1score = 0, p2score = 0;
            for (int i = 0; i < v1arr.length; i++) {
                boolean lower = stats[i][3].equals("lower");
                if (lower ? v1arr[i] < v2arr[i] : v1arr[i] > v2arr[i]) p1score++;
                else if (lower ? v2arr[i] < v1arr[i] : v2arr[i] > v1arr[i]) p2score++;
            }
            String winnerText = p1score > p2score ? "🏆 " + p1.getName() + " wins the comparison!"
                : p2score > p1score ? "🏆 " + p2.getName() + " wins the comparison!"
                : "🤝 It's a tie!";
            Label winner = new Label(winnerText);
            winner.setStyle("-fx-text-fill: #f39c12; -fx-font-size: 16px; -fx-font-weight: bold; " +
                "-fx-background-color: #1a1f4e; -fx-padding: 12 20; -fx-background-radius: 8;");

            resultBox.getChildren().addAll(headers, grid, winner);
        });

        box.getChildren().addAll(heading, selRow, resultBox);
        scroll.setContent(box);
        setContent(scroll);
    }

    private VBox playerHeaderCard(Player p, String color) {
        VBox card = new VBox(6);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(15, 25, 15, 25));
        card.setStyle("-fx-background-color: #1a1f4e; -fx-background-radius: 10; " +
            "-fx-border-color: " + color + "; -fx-border-radius: 10; -fx-border-width: 2;");
        card.setPrefWidth(200);
        ImageView logo = teamLogo(p.getTeamName(), 44);
        Label name = new Label(p.getName());
        name.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 14px; -fx-font-weight: bold;");
        name.setWrapText(true); name.setTextAlignment(TextAlignment.CENTER);
        Label team = new Label(p.getTeamName());
        team.setStyle("-fx-text-fill: #b0b8d1; -fx-font-size: 11px;");
        team.setWrapText(true); team.setTextAlignment(TextAlignment.CENTER);
        Label role = new Label(p.getRole());
        role.setStyle("-fx-text-fill: #666; -fx-font-size: 11px;");
        card.getChildren().addAll(logo, name, team, role);
        return card;
    }

    private javafx.scene.layout.ColumnConstraints colConstraint(double w) {
        javafx.scene.layout.ColumnConstraints cc = new javafx.scene.layout.ColumnConstraints();
        cc.setPrefWidth(w); cc.setHalignment(javafx.geometry.HPos.CENTER);
        return cc;
    }

    // ============ TEAM COMPARISON SCREEN ============
    private void showTeamCompareScreen() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #0f1535; -fx-background-color: #0f1535;");

        VBox box = new VBox(20);
        box.setPadding(new Insets(30));
        box.setStyle("-fx-background-color: #0f1535;");

        Label heading = new Label("🏳️ Team Comparison");
        heading.setStyle("-fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold;");

        ObservableList<Team> allTeams = FXCollections.observableArrayList(controller.getAllTeams());
        ComboBox<Team> t1Combo = new ComboBox<>(allTeams);
        t1Combo.setPromptText("Select Team 1");
        t1Combo.setStyle("-fx-background-color: #1a1f4e;");
        t1Combo.setPrefWidth(220);

        ComboBox<Team> t2Combo = new ComboBox<>(allTeams);
        t2Combo.setPromptText("Select Team 2");
        t2Combo.setStyle("-fx-background-color: #1a1f4e;");
        t2Combo.setPrefWidth(220);

        Button compareBtn = actionButton("⚔️ Compare", "#00d4ff");

        HBox selRow = new HBox(15);
        selRow.setAlignment(Pos.CENTER_LEFT);
        selRow.getChildren().addAll(label("Team 1:"), t1Combo, label("vs"), t2Combo, compareBtn);

        VBox resultBox = new VBox(20);

        compareBtn.setOnAction(e -> {
            resultBox.getChildren().clear();
            Team t1 = t1Combo.getValue();
            Team t2 = t2Combo.getValue();
            if (t1 == null || t2 == null) return;

            // Aggregate team batting/bowling stats
            List<MatchStat> ts1 = controller.getStatsByTeam(t1.getTeamId());
            List<MatchStat> ts2 = controller.getStatsByTeam(t2.getTeamId());

            int totalRuns1 = ts1.stream().mapToInt(MatchStat::getRuns).sum();
            int totalRuns2 = ts2.stream().mapToInt(MatchStat::getRuns).sum();
            int totalWkts1 = ts1.stream().mapToInt(MatchStat::getWickets).sum();
            int totalWkts2 = ts2.stream().mapToInt(MatchStat::getWickets).sum();
            double totalOvers1 = ts1.stream().mapToDouble(MatchStat::getOvers).sum();
            double totalOvers2 = ts2.stream().mapToDouble(MatchStat::getOvers).sum();
            int totalRC1 = ts1.stream().mapToInt(MatchStat::getRunsConceded).sum();
            int totalRC2 = ts2.stream().mapToInt(MatchStat::getRunsConceded).sum();
            double econ1 = totalOvers1 > 0 ? totalRC1 / totalOvers1 : 0;
            double econ2 = totalOvers2 > 0 ? totalRC2 / totalOvers2 : 0;
            double winPct1 = t1.getMatchesPlayed() > 0 ? t1.getWins() * 100.0 / t1.getMatchesPlayed() : 0;
            double winPct2 = t2.getMatchesPlayed() > 0 ? t2.getWins() * 100.0 / t2.getMatchesPlayed() : 0;
            int squad1 = controller.getPlayersByTeam(t1.getTeamId()).size();
            int squad2 = controller.getPlayersByTeam(t2.getTeamId()).size();
            double maxSix1 = ts1.stream().mapToDouble(MatchStat::getSixDistance).max().orElse(0);
            double maxSix2 = ts2.stream().mapToDouble(MatchStat::getSixDistance).max().orElse(0);
            double maxSpd1 = ts1.stream().mapToDouble(MatchStat::getBallSpeed).max().orElse(0);
            double maxSpd2 = ts2.stream().mapToDouble(MatchStat::getBallSpeed).max().orElse(0);

            // Team header cards
            HBox headers = new HBox(20);
            headers.setAlignment(Pos.CENTER);
            headers.getChildren().addAll(
                teamHeaderCard(t1, "#00d4ff"),
                new Label("VS") {{ setStyle("-fx-text-fill: white; -fx-font-size: 28px; -fx-font-weight: bold;"); }},
                teamHeaderCard(t2, "#f39c12")
            );

            // Comparison table
            String[][] stats = {
                {"Matches Played", String.valueOf(t1.getMatchesPlayed()),          String.valueOf(t2.getMatchesPlayed()),          "higher"},
                {"Wins",           String.valueOf(t1.getWins()),                   String.valueOf(t2.getWins()),                   "higher"},
                {"Losses",         String.valueOf(t1.getLosses()),                 String.valueOf(t2.getLosses()),                 "lower"},
                {"Points",         String.valueOf(t1.getPoints()),                 String.valueOf(t2.getPoints()),                 "higher"},
                {"Win %",          String.format("%.0f%%", winPct1),              String.format("%.0f%%", winPct2),              "higher"},
                {"NRR",            String.format("%.3f", t1.getNetRunRate()),      String.format("%.3f", t2.getNetRunRate()),      "higher"},
                {"Total Runs",     String.valueOf(totalRuns1),                     String.valueOf(totalRuns2),                     "higher"},
                {"Total Wickets",  String.valueOf(totalWkts1),                     String.valueOf(totalWkts2),                     "higher"},
                {"Economy Rate",   String.format("%.2f", econ1),                  String.format("%.2f", econ2),                   "lower"},
                {"Best Six (m)",   maxSix1 > 0 ? String.format("%.1f", maxSix1) : "N/A", maxSix2 > 0 ? String.format("%.1f", maxSix2) : "N/A", "higher"},
                {"Best Speed",     maxSpd1 > 0 ? String.format("%.1f", maxSpd1) : "N/A", maxSpd2 > 0 ? String.format("%.1f", maxSpd2) : "N/A", "higher"},
                {"Squad Size",     String.valueOf(squad1),                         String.valueOf(squad2),                         "higher"}
            };

            double[] v1arr = {t1.getMatchesPlayed(), t1.getWins(), t1.getLosses(), t1.getPoints(),
                winPct1, t1.getNetRunRate(), totalRuns1, totalWkts1, econ1, maxSix1, maxSpd1, squad1};
            double[] v2arr = {t2.getMatchesPlayed(), t2.getWins(), t2.getLosses(), t2.getPoints(),
                winPct2, t2.getNetRunRate(), totalRuns2, totalWkts2, econ2, maxSix2, maxSpd2, squad2};

            GridPane grid = new GridPane();
            grid.setHgap(10); grid.setVgap(8);
            grid.setPadding(new Insets(15));
            grid.setStyle("-fx-background-color: #1a1f4e; -fx-background-radius: 10;");
            grid.getColumnConstraints().addAll(
                colConstraint(200), colConstraint(160), colConstraint(200));

            Label h1 = new Label(t1.getTeamName()); h1.setStyle("-fx-text-fill: #00d4ff; -fx-font-weight: bold; -fx-font-size: 13px;"); h1.setWrapText(true);
            Label hm = new Label("Stat");           hm.setStyle("-fx-text-fill: #b0b8d1; -fx-font-weight: bold; -fx-font-size: 13px;");
            Label h2 = new Label(t2.getTeamName()); h2.setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold; -fx-font-size: 13px;"); h2.setWrapText(true);
            GridPane.setHalignment(h1, javafx.geometry.HPos.CENTER);
            GridPane.setHalignment(hm, javafx.geometry.HPos.CENTER);
            GridPane.setHalignment(h2, javafx.geometry.HPos.CENTER);
            grid.add(h1, 0, 0); grid.add(hm, 1, 0); grid.add(h2, 2, 0);

            for (int i = 0; i < stats.length; i++) {
                boolean lower = stats[i][3].equals("lower");
                double d1 = v1arr[i], d2 = v2arr[i];
                boolean t1wins = lower ? d1 < d2 : d1 > d2;
                boolean t2wins = lower ? d2 < d1 : d2 > d1;

                Label lv1 = new Label(stats[i][1]);
                lv1.setStyle("-fx-text-fill: " + (t1wins ? "#2ecc71" : t2wins ? "#e74c3c" : "white") +
                    "; -fx-font-size: 13px; -fx-font-weight: " + (t1wins ? "bold" : "normal") + ";");
                Label lstat = new Label(stats[i][0]);
                lstat.setStyle("-fx-text-fill: #b0b8d1; -fx-font-size: 12px;");
                Label lv2 = new Label(stats[i][2]);
                lv2.setStyle("-fx-text-fill: " + (t2wins ? "#2ecc71" : t1wins ? "#e74c3c" : "white") +
                    "; -fx-font-size: 13px; -fx-font-weight: " + (t2wins ? "bold" : "normal") + ";");

                GridPane.setHalignment(lv1, javafx.geometry.HPos.CENTER);
                GridPane.setHalignment(lstat, javafx.geometry.HPos.CENTER);
                GridPane.setHalignment(lv2, javafx.geometry.HPos.CENTER);
                grid.add(lv1, 0, i + 1); grid.add(lstat, 1, i + 1); grid.add(lv2, 2, i + 1);
            }

            // Winner banner
            int t1score = 0, t2score = 0;
            for (int i = 0; i < v1arr.length; i++) {
                boolean lower = stats[i][3].equals("lower");
                if (lower ? v1arr[i] < v2arr[i] : v1arr[i] > v2arr[i]) t1score++;
                else if (lower ? v2arr[i] < v1arr[i] : v2arr[i] > v1arr[i]) t2score++;
            }
            String winnerText = t1score > t2score ? "🏆 " + t1.getTeamName() + " wins the comparison!"
                : t2score > t1score ? "🏆 " + t2.getTeamName() + " wins the comparison!"
                : "🤝 It's a tie!";
            Label winner = new Label(winnerText);
            winner.setStyle("-fx-text-fill: #f39c12; -fx-font-size: 16px; -fx-font-weight: bold; " +
                "-fx-background-color: #1a1f4e; -fx-padding: 12 20; -fx-background-radius: 8;");
            winner.setWrapText(true);

            resultBox.getChildren().addAll(headers, grid, winner);
        });

        box.getChildren().addAll(heading, selRow, resultBox);
        scroll.setContent(box);
        setContent(scroll);
    }

    private VBox teamHeaderCard(Team t, String color) {
        VBox card = new VBox(8);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(15, 25, 15, 25));
        card.setStyle("-fx-background-color: #1a1f4e; -fx-background-radius: 10; " +
            "-fx-border-color: " + color + "; -fx-border-radius: 10; -fx-border-width: 2;");
        card.setPrefWidth(200);
        ImageView logo = teamLogo(t.getTeamName(), 64);
        Label name = new Label(t.getTeamName());
        name.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 13px; -fx-font-weight: bold;");
        name.setWrapText(true); name.setTextAlignment(TextAlignment.CENTER);
        Label pts = new Label(t.getPoints() + " pts  |  " + t.getWins() + "W - " + t.getLosses() + "L");
        pts.setStyle("-fx-text-fill: #b0b8d1; -fx-font-size: 11px;");
        card.getChildren().addAll(logo, name, pts);
        return card;
    }

    // ============ ANIMATIONS ============
    private void addCricketBallAnimation() {
        Circle ball = new Circle(8, Color.web("#e74c3c"));
        ball.setEffect(new DropShadow(10, Color.web("#ff0000")));
        ball.setMouseTransparent(true);
        ball.setTranslateY(-50);

        if (contentArea.getParent() instanceof BorderPane bp) {
            StackPane overlay = new StackPane(ball);
            overlay.setMouseTransparent(true);
            overlay.setPickOnBounds(false);
            bp.setTop(overlay);

            TranslateTransition tt = new TranslateTransition(Duration.seconds(3), ball);
            tt.setFromX(-600); tt.setToX(600);
            tt.setCycleCount(Animation.INDEFINITE); tt.setAutoReverse(true);
            RotateTransition rt = new RotateTransition(Duration.seconds(1), ball);
            rt.setByAngle(360); rt.setCycleCount(Animation.INDEFINITE);
            tt.play(); rt.play();
        }
    }

    private void playBatHitAnimation(VBox container) {
        Label bat = new Label("🏏💥");
        bat.setStyle("-fx-font-size: 40px;");
        bat.setOpacity(0);
        container.getChildren().add(bat);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(200), bat);
        fadeIn.setToValue(1);
        ScaleTransition scale = new ScaleTransition(Duration.millis(300), bat);
        scale.setFromX(0.5); scale.setFromY(0.5); scale.setToX(1.5); scale.setToY(1.5);
        FadeTransition fadeOut = new FadeTransition(Duration.millis(400), bat);
        fadeOut.setDelay(Duration.millis(500)); fadeOut.setToValue(0);
        fadeOut.setOnFinished(e -> container.getChildren().remove(bat));

        fadeIn.play(); scale.play(); fadeOut.play();
    }

    // ============ HELPERS ============
    private ImageView teamLogo(String teamName, double size) {
        String n = teamName.toLowerCase();
        String key = null;
        if (n.contains("mumbai"))    key = "mi";
        else if (n.contains("chennai"))   key = "csk";
        else if (n.contains("royal"))     key = "rcb";
        else if (n.contains("kolkata"))   key = "kkr";
        else if (n.contains("delhi"))     key = "dc";
        else if (n.contains("rajasthan")) key = "rr";
        else if (n.contains("sunrisers")) key = "srh";
        else if (n.contains("punjab"))    key = "pbks";
        if (key == null) return new ImageView();
        var stream = getClass().getResourceAsStream("/logos/" + key + ".png");
        if (stream == null) return new ImageView();
        ImageView iv = new ImageView(new Image(stream));
        iv.setFitWidth(size); iv.setFitHeight(size); iv.setPreserveRatio(true);
        return iv;
    }

    private VBox summaryCard(String title, String value, String color) {
        VBox card = new VBox(4);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(12, 25, 12, 25));
        card.setStyle("-fx-background-color: #1a1f4e; -fx-background-radius: 10; -fx-border-color: " + color + "; -fx-border-radius: 10; -fx-border-width: 1;");
        Label v = new Label(value); v.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 26px; -fx-font-weight: bold;");
        Label t = new Label(title);  t.setStyle("-fx-text-fill: #b0b8d1; -fx-font-size: 12px;");
        card.getChildren().addAll(v, t);
        return card;
    }

    private VBox infoCard(String title, String value, String color) {
        VBox card = new VBox(4);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(10, 18, 10, 18));
        card.setStyle("-fx-background-color: #0f1535; -fx-background-radius: 8; -fx-border-color: " + color + "; -fx-border-radius: 8; -fx-border-width: 1;");
        HBox.setHgrow(card, javafx.scene.layout.Priority.ALWAYS);
        Label t = new Label(title); t.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 11px; -fx-font-weight: bold;");
        Label v = new Label(value); v.setStyle("-fx-text-fill: white; -fx-font-size: 13px;"); v.setWrapText(true);
        card.getChildren().addAll(t, v);
        return card;
    }

    private void setContent(javafx.scene.Node node) {
        contentArea.getChildren().clear();
        node.setOpacity(0);
        contentArea.getChildren().add(node);
        FadeTransition ft = new FadeTransition(Duration.millis(300), node);
        ft.setToValue(1); ft.play();
    }

    private TextField styledField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle("-fx-background-color: #1a1f4e; -fx-text-fill: white; -fx-prompt-text-fill: #666; -fx-border-color: #2a2f5e; -fx-border-radius: 5; -fx-background-radius: 5; -fx-padding: 8;");
        return tf;
    }

    private Button actionButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 16; -fx-background-radius: 8; -fx-cursor: hand;");
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: derive(" + color + ", -15%); -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 16; -fx-background-radius: 8; -fx-cursor: hand;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 16; -fx-background-radius: 8; -fx-cursor: hand;"));
        return btn;
    }

    private Label label(String text) { Label l = new Label(text); l.setStyle("-fx-text-fill: #b0b8d1;"); return l; }

    private <T> TableColumn<T, String> col(String name, java.util.function.Function<T, String> fn) {
        TableColumn<T, String> c = new TableColumn<>(name);
        c.setCellValueFactory(d -> new SimpleStringProperty(fn.apply(d.getValue())));
        return c;
    }
    private <T> TableColumn<T, Integer> colInt(String name, java.util.function.Function<T, Integer> fn) {
        TableColumn<T, Integer> c = new TableColumn<>(name);
        c.setCellValueFactory(d -> new SimpleIntegerProperty(fn.apply(d.getValue())).asObject());
        return c;
    }
    private <T> TableColumn<T, Double> colDbl(String name, java.util.function.Function<T, Double> fn) {
        TableColumn<T, Double> c = new TableColumn<>(name);
        c.setCellValueFactory(d -> new SimpleDoubleProperty(fn.apply(d.getValue())).asObject());
        return c;
    }

    private int parseInt(TextField tf) { try { return Integer.parseInt(tf.getText()); } catch (Exception e) { return 0; } }
    private double parseDouble(TextField tf) { try { return Double.parseDouble(tf.getText()); } catch (Exception e) { return 0; } }

    public static void main(String[] args) { launch(args); }
}
