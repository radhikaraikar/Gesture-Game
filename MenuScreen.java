package com.gesturegame;

import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.geometry.Pos;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.prefs.Preferences;

public class MenuScreen {

    private final Pane  root;
    private final Stage stage;
    private AnimationTimer bgTimer;

    private static final double W = 900, H = 650;
    private final List<Circle> stars = new ArrayList<>();
    private final Random rng = new Random();

    private GameLoop.Difficulty selectedDifficulty = GameLoop.Difficulty.NORMAL;

    public MenuScreen(Pane root, Stage stage) {
        this.root = root; this.stage = stage;
    }

    public void show() {
        root.getChildren().clear();
        stars.clear();
        stopBgTimer();

        // Background
        root.getChildren().add(new Rectangle(W, H,
            new LinearGradient(0,0,0,1,true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#000010")), new Stop(1, Color.web("#050520")))));

        for (int i = 0; i < 100; i++) {
            Circle s = new Circle(rng.nextDouble()*W, rng.nextDouble()*H,
                rng.nextDouble()*1.5+0.3, Color.WHITE.deriveColor(0,1,1,rng.nextDouble()*0.6+0.2));
            stars.add(s); root.getChildren().add(s);
        }

        // Title
        Text title = new Text("GESTURE");
        title.setStyle("-fx-font-family:'Courier New';-fx-font-size:72px;-fx-font-weight:bold;");
        title.setFill(new LinearGradient(0,0,1,0,true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#00ffcc")), new Stop(1, Color.web("#0088ff"))));
        title.setEffect(new DropShadow(30, Color.web("#00ffcc")));

        Text subtitle = new Text("SHOOTER");
        subtitle.setStyle("-fx-font-family:'Courier New';-fx-font-size:48px;-fx-font-weight:bold;");
        subtitle.setFill(Color.web("#aaaaff"));
        subtitle.setEffect(new Glow(0.8));

        Text tagline = new Text("Mouse / Keyboard / Hand Gestures");
        tagline.setStyle("-fx-font-family:'Courier New';-fx-font-size:13px;");
        tagline.setFill(Color.web("#556688"));

        // Difficulty selector
        Text diffLabel = new Text("DIFFICULTY");
        diffLabel.setStyle("-fx-font-family:'Courier New';-fx-font-size:12px;");
        diffLabel.setFill(Color.web("#888899"));

        DiffButton easyBtn   = new DiffButton("EASY",   "#00ff88", GameLoop.Difficulty.EASY);
        DiffButton normalBtn = new DiffButton("NORMAL", "#ffaa00", GameLoop.Difficulty.NORMAL);
        DiffButton hardBtn   = new DiffButton("HARD",   "#ff4444", GameLoop.Difficulty.HARD);
        normalBtn.setSelected(true);

        List<DiffButton> diffBtns = List.of(easyBtn, normalBtn, hardBtn);
        for (DiffButton db : diffBtns) {
            db.setOnAction(() -> {
                selectedDifficulty = db.difficulty;
                diffBtns.forEach(b -> b.setSelected(b == db));
            });
        }

        HBox diffRow = new HBox(10, easyBtn, normalBtn, hardBtn);
        diffRow.setAlignment(Pos.CENTER);

        // Buttons
        MenuButton playBtn    = new MenuButton("▶  PLAY",         "#00ffcc");
        MenuButton howToBtn   = new MenuButton("✋  HOW TO PLAY", "#aaaaff");
        MenuButton quitBtn    = new MenuButton("✕  QUIT",         "#ff4466");

        playBtn.setOnAction(this::startGame);
        howToBtn.setOnAction(this::showHowTo);
        quitBtn.setOnAction(() -> { stopBgTimer(); System.exit(0); });

        // Controls hint
        Text ctrlHint = new Text("🖱 Mouse to move  |  SPACE shoot  |  SHIFT shield  |  Z special  |  ESC pause");
        ctrlHint.setStyle("-fx-font-family:'Courier New';-fx-font-size:11px;");
        ctrlHint.setFill(Color.web("#445566"));

        VBox menu = new VBox(14, title, subtitle, tagline,
            spacer(8), diffLabel, diffRow,
            spacer(8), playBtn, howToBtn, quitBtn,
            spacer(6), ctrlHint);
        menu.setAlignment(Pos.CENTER);
        menu.setLayoutX(W / 2 - 160);
        menu.setLayoutY(60);

        // High score
        int hs = Preferences.userRoot().getInt("GestureGame_HighScore", 0);
        Text hsText = new Text("HIGH SCORE: " + hs);
        hsText.setStyle("-fx-font-family:'Courier New';-fx-font-size:14px;");
        hsText.setFill(Color.web("#ffaa00"));
        hsText.setLayoutX(W / 2 - 80); hsText.setLayoutY(H - 20);

        // Input mode indicator
        Text modeText = new Text("● SIMULATED GESTURE MODE");
        modeText.setStyle("-fx-font-family:'Courier New';-fx-font-size:11px;");
        modeText.setFill(Color.web("#336644"));
        modeText.setLayoutX(16); modeText.setLayoutY(H - 8);

        root.getChildren().addAll(menu, hsText, modeText);

        root.setOpacity(0);
        FadeTransition ft = new FadeTransition(Duration.millis(700), root);
        ft.setToValue(1); ft.play();

        bgTimer = new AnimationTimer() {
            @Override public void handle(long now) {
                for (Circle s : stars) {
                    s.setCenterY(s.getCenterY() + 0.25);
                    if (s.getCenterY() > H + 5) s.setCenterY(-5);
                }
            }
        };
        bgTimer.start();
    }

    private void startGame() {
        stopBgTimer();
        Pane gameRoot = new Pane();
        gameRoot.setPrefSize(W, H);
        root.getChildren().setAll(gameRoot);

        GameController.getInstance().startGame(gameRoot, () -> {
            int score = GameController.getInstance().getActiveLoop() != null
                ? GameController.getInstance().getActiveLoop().getScore() : 0;
            int wave  = GameController.getInstance().getActiveLoop() != null
                ? GameController.getInstance().getActiveLoop().getWave() : 1;
            root.getChildren().clear();
            new GameOverScreen(root, score, wave, this::show).show();
        }, selectedDifficulty);
    }

    private void showHowTo() {
        stopBgTimer();
        root.getChildren().clear();
        new HowToScreen(root, this::show).show();
    }

    private void stopBgTimer() {
        if (bgTimer != null) { bgTimer.stop(); bgTimer = null; }
    }

    private Rectangle spacer(double h) { return new Rectangle(1, h, Color.TRANSPARENT); }

    // ── Difficulty button ──────────────────────────────────────────
    private static class DiffButton extends javafx.scene.layout.StackPane {
        final GameLoop.Difficulty difficulty;
        private final Rectangle bg;
        private final Color color;
        private Runnable action;

        DiffButton(String label, String hex, GameLoop.Difficulty d) {
            this.difficulty = d;
            this.color = Color.web(hex);
            bg = new Rectangle(90, 34);
            bg.setArcWidth(8); bg.setArcHeight(8);
            bg.setFill(color.deriveColor(0,1,0.1,0.8));
            bg.setStroke(color.deriveColor(0,1,1,0.4)); bg.setStrokeWidth(1.5);
            Text t = new Text(label);
            t.setFill(color.deriveColor(0,1,1,0.7));
            t.setStyle("-fx-font-family:'Courier New';-fx-font-size:13px;-fx-font-weight:bold;");
            getChildren().addAll(bg, t);
            setCursor(javafx.scene.Cursor.HAND);
            setOnMouseClicked(e -> { if (action != null) action.run(); });
        }

        void setSelected(boolean sel) {
            bg.setFill(sel ? color.deriveColor(0,1,0.3,0.95) : color.deriveColor(0,1,0.1,0.8));
            bg.setStroke(sel ? color : color.deriveColor(0,1,1,0.4));
            setEffect(sel ? new DropShadow(12, color) : null);
        }

        void setOnAction(Runnable r) { this.action = r; }
    }
}
