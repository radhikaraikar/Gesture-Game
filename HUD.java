package com.gesturegame;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.util.Duration;

/**
 * In-game HUD: score, wave, health, special ammo, gesture indicator, wave banner.
 * All drawn with JavaFX shapes — no image assets needed.
 */
public class HUD {

    private final Pane root;
    private final Text  scoreText;
    private final Text  waveText;
    private final HBox  healthBar;
    private final HBox  specialBar;
    private final Text  gestureText;
    private final Text  gestureIcon;
    private final Pane  waveBanner;
    private final Text  waveBannerText;
    private final Text  fpsText;

    private long lastFpsTime = 0;
    private int  fpsFrames   = 0;

    public HUD(Pane root, double w, double h) {
        this.root = root;

        // ── Score ──────────────────────────────────────────────────
        scoreText = styledText("SCORE: 0", 22, "#00ffcc");
        scoreText.setLayoutX(16); scoreText.setLayoutY(36);

        // ── Wave ───────────────────────────────────────────────────
        waveText = styledText("WAVE 1", 18, "#aaaaff");
        waveText.setLayoutX(16); waveText.setLayoutY(62);

        // ── Health bar ─────────────────────────────────────────────
        healthBar = new HBox(6);
        healthBar.setLayoutX(16); healthBar.setLayoutY(72);
        for (int i = 0; i < 3; i++) healthBar.getChildren().add(heartIcon());

        // ── Special ammo ───────────────────────────────────────────
        specialBar = new HBox(5);
        specialBar.setLayoutX(16); specialBar.setLayoutY(100);
        for (int i = 0; i < 3; i++) specialBar.getChildren().add(specialIcon());

        // ── Gesture indicator (top-right) ──────────────────────────
        gestureIcon = styledText("✋", 36, "#ffffff");
        gestureIcon.setLayoutX(w - 80); gestureIcon.setLayoutY(50);

        gestureText = styledText("OPEN PALM", 12, "#aaaaaa");
        gestureText.setLayoutX(w - 100); gestureText.setLayoutY(68);

        // ── FPS (bottom-right) ─────────────────────────────────────
        fpsText = styledText("60 FPS", 11, "#555555");
        fpsText.setLayoutX(w - 70); fpsText.setLayoutY(h - 10);

        // ── Wave banner (center, shown briefly) ───────────────────
        waveBannerText = styledText("WAVE 1", 48, "#ffffff");
        waveBannerText.setEffect(new DropShadow(20, Color.web("#6600ff")));
        waveBanner = new Pane(waveBannerText);
        waveBanner.setLayoutX(w / 2 - 100);
        waveBanner.setLayoutY(h / 2 - 40);
        waveBanner.setVisible(false);

        // ── Gesture legend (bottom-left) ───────────────────────────
        VBox legend = buildLegend();
        legend.setLayoutX(10); legend.setLayoutY(h - 110);

        root.getChildren().addAll(scoreText, waveText, healthBar, specialBar,
            gestureIcon, gestureText, fpsText, waveBanner, legend);
    }

    // ── Update ─────────────────────────────────────────────────────
    public void update(Player player, int wave, GestureDetector.GestureResult gesture) {
        scoreText.setText("SCORE: " + player.getScore());
        waveText.setText("WAVE " + wave);

        // Health hearts
        healthBar.getChildren().clear();
        for (int i = 0; i < 3; i++) {
            Text h = heartIcon();
            h.setOpacity(i < player.getHealth() ? 1.0 : 0.2);
            healthBar.getChildren().add(h);
        }

        // Special ammo stars
        specialBar.getChildren().clear();
        for (int i = 0; i < 3; i++) {
            Text s = specialIcon();
            s.setOpacity(i < player.getSpecialAmmo() ? 1.0 : 0.2);
            specialBar.getChildren().add(s);
        }

        // Gesture display
        if (gesture.handDetected) {
            String[] info = gestureInfo(gesture.gesture);
            gestureIcon.setText(info[0]);
            gestureText.setText(info[1]);
        } else {
            gestureIcon.setText("👁");
            gestureText.setText("No hand");
        }

        // FPS counter
        fpsFrames++;
        long now = System.nanoTime();
        if (now - lastFpsTime >= 1_000_000_000L) {
            fpsText.setText(fpsFrames + " FPS");
            fpsFrames = 0;
            lastFpsTime = now;
        }
    }

    public void showWaveBanner(String message) {
        waveBannerText.setText(message);
    }

    /** Convenience overload for numeric wave */
    public void showWaveBanner(int wave) {
        showWaveBanner("WAVE " + wave);
        waveBanner.setVisible(true);
        waveBanner.setOpacity(1);

        ScaleTransition st = new ScaleTransition(Duration.millis(300), waveBanner);
        st.setFromX(0.3); st.setFromY(0.3); st.setToX(1); st.setToY(1);

        FadeTransition ft = new FadeTransition(Duration.millis(1500), waveBanner);
        ft.setDelay(Duration.millis(800));
        ft.setFromValue(1); ft.setToValue(0);
        ft.setOnFinished(e -> waveBanner.setVisible(false));

        st.play(); ft.play();
    }

    // ── Helpers ────────────────────────────────────────────────────
    private Text styledText(String s, int size, String color) {
        Text t = new Text(s);
        t.setStyle(String.format("-fx-font-family:'Courier New';-fx-font-size:%dpx;-fx-font-weight:bold;", size));
        t.setFill(Color.web(color));
        t.setEffect(new DropShadow(6, Color.web(color, 0.5)));
        return t;
    }

    private Text heartIcon() {
        Text t = new Text("♥");
        t.setFill(Color.web("#ff4466"));
        t.setStyle("-fx-font-size:20px;");
        return t;
    }

    private Text specialIcon() {
        Text t = new Text("★");
        t.setFill(Color.web("#ff00ff"));
        t.setStyle("-fx-font-size:16px;");
        return t;
    }

    private String[] gestureInfo(GestureDetector.Gesture g) {
        return switch (g) {
            case OPEN_PALM    -> new String[]{"✋", "MOVE"};
            case FIST         -> new String[]{"✊", "SHIELD"};
            case ONE_FINGER   -> new String[]{"☝", "SHOOT"};
            case TWO_FINGERS  -> new String[]{"✌", "SPECIAL"};
            case THREE_FINGERS-> new String[]{"🤟", "BOMB"};
            default           -> new String[]{"·", "NONE"};
        };
    }

    private VBox buildLegend() {
        VBox box = new VBox(3);
        box.setOpacity(0.55);
        String[][] items = {
            {"✋", "Move"}, {"✊", "Shield"}, {"☝", "Shoot"}, {"✌", "Special"}, {"🤟", "Bomb"}
        };
        for (String[] item : items) {
            Text t = new Text(item[0] + "  " + item[1]);
            t.setFill(Color.web("#aaaacc"));
            t.setStyle("-fx-font-size:11px;");
            box.getChildren().add(t);
        }
        return box;
    }
}
