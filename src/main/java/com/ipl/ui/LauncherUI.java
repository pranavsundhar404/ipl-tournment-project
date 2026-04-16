package com.ipl.ui;

import com.ipl.dao.TournamentDAO;
import com.ipl.model.Tournament;
import com.ipl.model.User;
import com.ipl.util.Session;
import javafx.animation.*;
import javafx.application.Application;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;

public class LauncherUI extends Application {

    private final TournamentDAO tournamentDAO = new TournamentDAO();
    private Stage stage;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #060b1a;");

        // Top bar
        root.setTop(buildTopBar());

        // Main content
        ScrollPane scroll = new ScrollPane(buildContent());
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #060b1a; -fx-background-color: #060b1a;");
        root.setCenter(scroll);

        addBallAnimation(root);

        Scene scene = new Scene(root, 1100, 720);
        primaryStage.setTitle("🏏 Cricket Tournament Manager");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private HBox buildTopBar() {
        HBox bar = new HBox();
        bar.setPadding(new Insets(15, 25, 15, 25));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle("-fx-background-color: #0d1433; -fx-border-color: #1e2a5e; -fx-border-width: 0 0 1 0;");

        Label logo = new Label("🏏 Cricket Manager");
        logo.setStyle("-fx-text-fill: #00d4ff; -fx-font-size: 20px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        User u = Session.getCurrentUser();
        Label userLbl = new Label("👤 " + (u != null ? u.getFullName() : "Guest"));
        userLbl.setStyle("-fx-text-fill: #b0b8d1; -fx-font-size: 13px;");

        Button logoutBtn = new Button("🚪 Logout");
        logoutBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; " +
                "-fx-font-size: 12px; -fx-padding: 6 14; -fx-background-radius: 6; -fx-cursor: hand;");
        logoutBtn.setOnAction(e -> { Session.clear(); stage.close(); try { new LoginUI().start(new Stage()); } catch (Exception ex) { ex.printStackTrace(); } });

        bar.getChildren().addAll(logo, spacer, userLbl, new Label("   "), logoutBtn);
        return bar;
    }

    private VBox buildContent() {
        VBox box = new VBox(30);
        box.setPadding(new Insets(35, 40, 35, 40));
        box.setStyle("-fx-background-color: #060b1a;");

        Label heading = new Label("Select or Create a Tournament");
        heading.setStyle("-fx-text-fill: white; -fx-font-size: 26px; -fx-font-weight: bold;");
        Label sub = new Label("Choose IPL to manage the official league, or create your own college/local tournament.");
        sub.setStyle("-fx-text-fill: #6b7db3; -fx-font-size: 13px;");

        // ---- Quick launch cards ----
        HBox quickCards = new HBox(20);
        quickCards.setAlignment(Pos.CENTER_LEFT);
        quickCards.getChildren().addAll(
            buildQuickCard("🏆", "IPL 2024", "Official Indian Premier League\n8 Teams • Full Squad Data",
                "#ff6b00", "#1a0a00", () -> launchIPL()),
            buildQuickCard("➕", "New Tournament", "Create your own tournament\nCollege, Local, Corporate",
                "#2ecc71", "#001a0a", () -> showCreateDialog())
        );

        // ---- Existing tournaments table ----
        Label existingLbl = new Label("📋 Your Tournaments");
        existingLbl.setStyle("-fx-text-fill: #00d4ff; -fx-font-size: 16px; -fx-font-weight: bold;");

        TableView<Tournament> table = buildTournamentTable();
        table.setPrefHeight(280);

        box.getChildren().addAll(heading, sub, quickCards, existingLbl, table);
        return box;
    }

    private VBox buildQuickCard(String icon, String title, String desc, String color, String bgColor, Runnable action) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(25, 30, 25, 30));
        card.setPrefWidth(320);
        card.setStyle("-fx-background-color: " + bgColor + "; -fx-background-radius: 14; " +
                "-fx-border-color: " + color + "; -fx-border-radius: 14; -fx-border-width: 1.5; -fx-cursor: hand;");
        DropShadow glow = new DropShadow(20, Color.web(color + "66"));
        card.setEffect(glow);

        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size: 36px;");
        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 18px; -fx-font-weight: bold;");
        Label descLbl = new Label(desc);
        descLbl.setStyle("-fx-text-fill: #b0b8d1; -fx-font-size: 12px;");
        descLbl.setWrapText(true);

        Button btn = new Button("Open →");
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: #060b1a; " +
                "-fx-font-weight: bold; -fx-padding: 7 18; -fx-background-radius: 7; -fx-cursor: hand;");
        btn.setOnAction(e -> action.run());

        card.getChildren().addAll(iconLbl, titleLbl, descLbl, btn);

        // Hover effect
        card.setOnMouseEntered(e -> card.setStyle(card.getStyle().replace(bgColor, color + "22")));
        card.setOnMouseExited(e -> card.setStyle(card.getStyle().replace(color + "22", bgColor)));

        // Slide-in animation
        card.setTranslateY(30); card.setOpacity(0);
        FadeTransition ft = new FadeTransition(Duration.millis(500), card); ft.setToValue(1); ft.play();
        TranslateTransition tt = new TranslateTransition(Duration.millis(500), card); tt.setToY(0); tt.play();

        return card;
    }

    private TableView<Tournament> buildTournamentTable() {
        TableView<Tournament> table = new TableView<>();
        table.setStyle("-fx-background-color: #0d1433; -fx-border-color: #1e2a5e;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label("No tournaments yet. Create one above!") {{
            setStyle("-fx-text-fill: #6b7db3;");
        }});

        TableColumn<Tournament, String> nameCol = new TableColumn<>("Tournament");
        nameCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        nameCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty); if (empty || v == null) { setText(null); return; }
                setText(v); setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
            }
        });

        TableColumn<Tournament, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getType()));
        typeCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty); if (empty || v == null) { setText(null); return; }
                setText(v.equals("IPL") ? "🏆 IPL" : "🏟 Custom");
                setStyle("-fx-text-fill: " + (v.equals("IPL") ? "#ff6b00" : "#2ecc71") + ";");
            }
        });

        TableColumn<Tournament, String> creatorCol = new TableColumn<>("Created By");
        creatorCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCreatedByName()));
        creatorCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty); if (empty) { setText(null); return; }
                setText(v); setStyle("-fx-text-fill: #b0b8d1;");
            }
        });

        TableColumn<Tournament, Integer> teamsCol = new TableColumn<>("Teams");
        teamsCol.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getTeamCount()).asObject());
        teamsCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Integer v, boolean empty) {
                super.updateItem(v, empty); if (empty) { setText(null); return; }
                setText(String.valueOf(v)); setStyle("-fx-text-fill: #00d4ff; -fx-alignment: CENTER;");
            }
        });

        TableColumn<Tournament, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty); if (empty || v == null) { setText(null); return; }
                setText(v.equals("ACTIVE") ? "🟢 Active" : "✅ Completed");
                setStyle("-fx-text-fill: " + (v.equals("ACTIVE") ? "#2ecc71" : "#b0b8d1") + ";");
            }
        });

        TableColumn<Tournament, Void> actionCol = new TableColumn<>("Action");
        actionCol.setCellFactory(col -> new TableCell<>() {
            private final Button openBtn = new Button("Open");
            private final Button delBtn  = new Button("🗑");
            private final HBox btns = new HBox(6, openBtn, delBtn);
            {
                openBtn.setStyle("-fx-background-color: #00d4ff; -fx-text-fill: #060b1a; -fx-font-weight: bold; -fx-padding: 4 12; -fx-background-radius: 5; -fx-cursor: hand;");
                delBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-padding: 4 8; -fx-background-radius: 5; -fx-cursor: hand;");
                openBtn.setOnAction(e -> {
                    Tournament t = getTableView().getItems().get(getIndex());
                    Session.setCurrentTournament(t);
                    launchMain();
                });
                delBtn.setOnAction(e -> {
                    Tournament t = getTableView().getItems().get(getIndex());
                    tournamentDAO.deleteTournament(t.getTournamentId());
                    getTableView().setItems(FXCollections.observableArrayList(tournamentDAO.getAllTournaments()));
                });
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty); setGraphic(empty ? null : btns);
            }
        });

        table.getColumns().addAll(nameCol, typeCol, creatorCol, teamsCol, statusCol, actionCol);
        table.setItems(FXCollections.observableArrayList(tournamentDAO.getAllTournaments()));
        return table;
    }

    private void showCreateDialog() {
        Stage dialog = new Stage();
        dialog.setTitle("➕ Create New Tournament");

        VBox box = new VBox(15);
        box.setPadding(new Insets(30));
        box.setStyle("-fx-background-color: #0d1433;");
        box.setPrefWidth(440);

        Label title = new Label("➕ Create Custom Tournament");
        title.setStyle("-fx-text-fill: #2ecc71; -fx-font-size: 18px; -fx-font-weight: bold;");
        Label sub = new Label("Start fresh — add your own teams and players.");
        sub.setStyle("-fx-text-fill: #6b7db3; -fx-font-size: 12px;");

        TextField nameField = styledField("Tournament Name  (e.g. College T20 Cup 2024)");

        Label errorLbl = new Label("");
        errorLbl.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 12px;");

        Button createBtn = new Button("✅  Create & Start");
        createBtn.setMaxWidth(Double.MAX_VALUE);
        createBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: #060b1a; " +
            "-fx-font-weight: bold; -fx-padding: 11; -fx-background-radius: 8; -fx-cursor: hand;");
        createBtn.setOnAction(e -> {
            String n = nameField.getText().trim();
            if (n.isEmpty()) { errorLbl.setText("Please enter a tournament name."); return; }
            int id = tournamentDAO.createTournament(n, "CUSTOM", Session.getCurrentUser().getUserId());
            if (id < 0) { errorLbl.setText("Failed to create. Try again."); return; }
            Tournament t = tournamentDAO.getById(id);
            Session.setCurrentTournament(t);
            dialog.close();
            launchMain();
        });

        Label note = new Label("ℹ️  The new tournament will be completely empty.\nAdd teams and players from the Teams and Players screens.");
        note.setStyle("-fx-text-fill: #4a5580; -fx-font-size: 11px;");
        note.setWrapText(true);

        box.getChildren().addAll(title, sub,
            new Label("Tournament Name:") {{ setStyle("-fx-text-fill: #b0b8d1;"); }},
            nameField, errorLbl, createBtn, note);

        dialog.setScene(new Scene(box));
        dialog.show();
    }

    private void launchIPL() {
        Tournament ipl = tournamentDAO.getById(1);
        if (ipl == null) {
            int id = tournamentDAO.createTournament("IPL 2024", "IPL", Session.getCurrentUser().getUserId());
            ipl = tournamentDAO.getById(id);
        }
        Session.setCurrentTournament(ipl);
        launchMain();
    }

    private void launchMain() {
        stage.close();
        try { new MainUI().start(new Stage()); } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void addBallAnimation(BorderPane root) {
        Circle ball = new Circle(7, Color.web("#e74c3c"));
        ball.setEffect(new DropShadow(12, Color.web("#ff0000")));
        ball.setMouseTransparent(true);
        ball.setTranslateY(-30);
        StackPane overlay = new StackPane(ball);
        overlay.setMouseTransparent(true); overlay.setPickOnBounds(false);
        root.setTop(new StackPane(root.getTop(), overlay) {{ setPickOnBounds(false); }});
        TranslateTransition tt = new TranslateTransition(Duration.seconds(4), ball);
        tt.setFromX(-550); tt.setToX(550);
        tt.setCycleCount(Animation.INDEFINITE); tt.setAutoReverse(true);
        RotateTransition rt = new RotateTransition(Duration.millis(700), ball);
        rt.setByAngle(360); rt.setCycleCount(Animation.INDEFINITE);
        tt.play(); rt.play();
    }

    private TextField styledField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setMaxWidth(Double.MAX_VALUE);
        tf.setStyle("-fx-background-color: #131b3a; -fx-text-fill: white; -fx-prompt-text-fill: #4a5580; " +
                "-fx-border-color: #2a3560; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10 14;");
        return tf;
    }

    public static void main(String[] args) { launch(args); }
}
