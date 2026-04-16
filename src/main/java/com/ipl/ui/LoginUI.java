package com.ipl.ui;

import com.ipl.dao.UserDAO;
import com.ipl.model.User;
import com.ipl.util.Session;
import javafx.animation.*;
import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import javafx.util.Duration;

public class LoginUI extends Application {

    private final UserDAO userDAO = new UserDAO();
    private Stage stage;
    private StackPane root;
    private boolean showingLogin = true;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        root = new StackPane();
        root.setStyle("-fx-background-color: #060b1a;");

        addCricketBackground();
        showLoginForm();

        Scene scene = new Scene(root, 1000, 680);
        primaryStage.setTitle("🏏 Cricket Tournament Manager — Login");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    // ============ CRICKET ANIMATED BACKGROUND ============
    private void addCricketBackground() {
        Pane bg = new Pane();
        bg.setMouseTransparent(true);
        bg.setPrefSize(1000, 680);

        // Cricket pitch lines
        for (int i = 0; i < 6; i++) {
            Line line = new Line(0, 100 + i * 100, 1000, 100 + i * 100);
            line.setStroke(Color.web("#ffffff08"));
            line.setStrokeWidth(1);
            bg.getChildren().add(line);
        }

        // Animated cricket balls
        String[] colors = {"#e74c3c", "#c0392b", "#e67e22"};
        for (int i = 0; i < 3; i++) {
            Circle ball = new Circle(6 + i * 2, Color.web(colors[i % colors.length]));
            ball.setEffect(new DropShadow(12, Color.web(colors[i % colors.length])));
            ball.setTranslateY(80 + i * 220);
            bg.getChildren().add(ball);

            TranslateTransition tt = new TranslateTransition(Duration.seconds(4 + i * 1.5), ball);
            tt.setFromX(-50); tt.setToX(1050);
            tt.setCycleCount(Animation.INDEFINITE); tt.setAutoReverse(true);
            tt.setDelay(Duration.seconds(i * 1.2));
            RotateTransition rt = new RotateTransition(Duration.millis(600), ball);
            rt.setByAngle(360); rt.setCycleCount(Animation.INDEFINITE);
            tt.play(); rt.play();
        }

        // Floating cricket emojis
        String[] emojis = {"🏏", "🏆", "⚡", "🎯", "🔥"};
        for (int i = 0; i < emojis.length; i++) {
            Label lbl = new Label(emojis[i]);
            lbl.setStyle("-fx-font-size: 22px; -fx-opacity: 0.12;");
            lbl.setTranslateX(80 + i * 180);
            lbl.setTranslateY(30 + (i % 2) * 580);
            bg.getChildren().add(lbl);

            TranslateTransition ft = new TranslateTransition(Duration.seconds(3 + i), lbl);
            ft.setByY(i % 2 == 0 ? 20 : -20);
            ft.setCycleCount(Animation.INDEFINITE); ft.setAutoReverse(true);
            ft.play();
        }

        root.getChildren().add(bg);
    }

    // ============ LOGIN FORM ============
    private void showLoginForm() {
        showingLogin = true;
        VBox card = buildCard();

        // Logo area
        Label logo = new Label("🏏");
        logo.setStyle("-fx-font-size: 52px;");
        ScaleTransition pulse = new ScaleTransition(Duration.millis(1200), logo);
        pulse.setFromX(1); pulse.setFromY(1); pulse.setToX(1.1); pulse.setToY(1.1);
        pulse.setCycleCount(Animation.INDEFINITE); pulse.setAutoReverse(true); pulse.play();

        Label title = new Label("Cricket Manager");
        title.setStyle("-fx-text-fill: #00d4ff; -fx-font-size: 26px; -fx-font-weight: bold;");
        Label sub = new Label("Sign in to manage your tournaments");
        sub.setStyle("-fx-text-fill: #6b7db3; -fx-font-size: 13px;");

        // Fields
        TextField usernameField = inputField("👤  Username");
        PasswordField passwordField = passField("🔒  Password");

        Label errorLbl = new Label("");
        errorLbl.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 12px;");
        errorLbl.setWrapText(true);

        Button loginBtn = primaryBtn("🚀  Sign In");
        loginBtn.setOnAction(e -> {
            String u = usernameField.getText().trim();
            String p = passwordField.getText();
            if (u.isEmpty() || p.isEmpty()) { errorLbl.setText("Please fill in all fields."); return; }
            User user = userDAO.login(u, p);
            if (user == null) { errorLbl.setText("❌ Invalid username or password."); return; }
            Session.setCurrentUser(user);
            openLauncher();
        });

        Hyperlink signupLink = new Hyperlink("Don't have an account? Sign Up");
        signupLink.setStyle("-fx-text-fill: #00d4ff; -fx-border-color: transparent; -fx-font-size: 12px;");
        signupLink.setOnAction(e -> switchToSignup());

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #2a2f5e;");

        card.getChildren().addAll(logo, title, sub, sep, usernameField, passwordField,
                errorLbl, loginBtn, signupLink);

        swapCard(card);
    }

    // ============ SIGNUP FORM ============
    private void switchToSignup() {
        showingLogin = false;
        VBox card = buildCard();

        Label logo = new Label("🏏");
        logo.setStyle("-fx-font-size: 44px;");

        Label title = new Label("Create Account");
        title.setStyle("-fx-text-fill: #2ecc71; -fx-font-size: 24px; -fx-font-weight: bold;");
        Label sub = new Label("Join and start managing cricket tournaments");
        sub.setStyle("-fx-text-fill: #6b7db3; -fx-font-size: 12px;");

        TextField fullNameField = inputField("🙍  Full Name");
        TextField usernameField = inputField("👤  Username");
        PasswordField passwordField = passField("🔒  Password");
        PasswordField confirmField = passField("🔒  Confirm Password");

        Label errorLbl = new Label("");
        errorLbl.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 12px;");
        errorLbl.setWrapText(true);

        Button signupBtn = primaryBtn("✅  Create Account");
        signupBtn.setStyle(signupBtn.getStyle().replace("#00d4ff", "#2ecc71"));
        signupBtn.setOnAction(e -> {
            String fn = fullNameField.getText().trim();
            String u  = usernameField.getText().trim();
            String p  = passwordField.getText();
            String cp = confirmField.getText();
            if (fn.isEmpty() || u.isEmpty() || p.isEmpty()) { errorLbl.setText("Please fill in all fields."); return; }
            if (!p.equals(cp)) { errorLbl.setText("❌ Passwords do not match."); return; }
            if (p.length() < 4) { errorLbl.setText("❌ Password must be at least 4 characters."); return; }
            if (userDAO.usernameExists(u)) { errorLbl.setText("❌ Username already taken."); return; }
            if (!userDAO.register(u, p, fn)) { errorLbl.setText("❌ Registration failed. Try again."); return; }
            User user = userDAO.login(u, p);
            Session.setCurrentUser(user);
            openLauncher();
        });

        Hyperlink loginLink = new Hyperlink("Already have an account? Sign In");
        loginLink.setStyle("-fx-text-fill: #00d4ff; -fx-border-color: transparent; -fx-font-size: 12px;");
        loginLink.setOnAction(e -> showLoginForm());

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #2a2f5e;");

        card.getChildren().addAll(logo, title, sub, sep, fullNameField, usernameField,
                passwordField, confirmField, errorLbl, signupBtn, loginLink);

        swapCard(card);
    }

    // ============ HELPERS ============
    private VBox buildCard() {
        VBox card = new VBox(12);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(35, 45, 35, 45));
        card.setMaxWidth(420);
        card.setStyle("-fx-background-color: #0d1433; -fx-background-radius: 18; " +
                "-fx-border-color: #1e2a5e; -fx-border-radius: 18; -fx-border-width: 1;");
        DropShadow shadow = new DropShadow(40, Color.web("#00d4ff33"));
        card.setEffect(shadow);
        return card;
    }

    private void swapCard(VBox card) {
        // Remove old card (keep bg at index 0)
        root.getChildren().removeIf(n -> n instanceof VBox);
        card.setOpacity(0);
        card.setTranslateY(20);
        root.getChildren().add(card);

        FadeTransition ft = new FadeTransition(Duration.millis(350), card);
        ft.setToValue(1);
        TranslateTransition tt = new TranslateTransition(Duration.millis(350), card);
        tt.setToY(0);
        ft.play(); tt.play();
    }

    private TextField inputField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setMaxWidth(Double.MAX_VALUE);
        tf.setStyle("-fx-background-color: #131b3a; -fx-text-fill: white; " +
                "-fx-prompt-text-fill: #4a5580; -fx-border-color: #2a3560; " +
                "-fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10 14; -fx-font-size: 13px;");
        tf.focusedProperty().addListener((o, ov, nv) ->
            tf.setStyle(tf.getStyle().replace(nv ? "#2a3560" : "#00d4ff", nv ? "#00d4ff" : "#2a3560")));
        return tf;
    }

    private PasswordField passField(String prompt) {
        PasswordField pf = new PasswordField();
        pf.setPromptText(prompt);
        pf.setMaxWidth(Double.MAX_VALUE);
        pf.setStyle("-fx-background-color: #131b3a; -fx-text-fill: white; " +
                "-fx-prompt-text-fill: #4a5580; -fx-border-color: #2a3560; " +
                "-fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 10 14; -fx-font-size: 13px;");
        return pf;
    }

    private Button primaryBtn(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle("-fx-background-color: #00d4ff; -fx-text-fill: #060b1a; " +
                "-fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 11 0; " +
                "-fx-background-radius: 8; -fx-cursor: hand;");
        btn.setOnMouseEntered(e -> btn.setStyle(btn.getStyle().replace("#00d4ff", "#00b8e0")));
        btn.setOnMouseExited(e -> btn.setStyle(btn.getStyle().replace("#00b8e0", "#00d4ff")));
        return btn;
    }

    private void openLauncher() {
        stage.close();
        try {
            new LauncherUI().start(new Stage());
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    public static void main(String[] args) { launch(args); }
}
