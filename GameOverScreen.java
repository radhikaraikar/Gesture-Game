package com.gesturegame;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.util.prefs.Preferences;

/**
 * Game over screen — shows score, wave reached, high score, and replay button.
 */
public class GameOverScreen {

    private final Pane     root;
    private final int      score;
    private final int      wave;
    private final Runnable onReplay;

    private static final double W = 900, H = 650;

    public GameOverScreen(Pane root, int score, int wave, Runnable onReplay) {
        this.root     = root;
        this.score    = score;
        this.wave     = wave;
        this.onReplay = onReplay;
    }

    public void show() {
        // Save high score
        Preferences prefs = Preferences.userRoot();
        int prev = prefs.getInt("GestureGame_HighScore", 0);
        boolean isNew = score > prev;
        if (isNew) prefs.putInt("GestureGame_HighScore", score);

        // Background
        Rectangle bg = new Rectangle(W, H,
            new LinearGradient(0,0,0,1,true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#100005")),
                new Stop(1, Color.web("#000010"))));
        root.getChildren().add(bg);

        // Title
        Text title = new Text("GAME OVER");
        title.setStyle("-fx-font-family:'Courier New';-fx-font-size:64px;-fx-font-weight:bold;");
        title.setFill(Color.web("#ff2244"));
        title.setEffect(new DropShadow(30, Color.web("#ff0000")));

        Text scoreText = new Text("SCORE: " + score);
        scoreText.setStyle("-fx-font-family:'Courier New';-fx-font-size:32px;-fx-font-weight:bold;");
        scoreText.setFill(Color.web("#00ffcc"));

        Text waveText = new Text("WAVE REACHED: " + wave);
        waveText.setStyle("-fx-font-family:'Courier New';-fx-font-size:22px;");
        waveText.setFill(Color.web("#aaaaff"));

        Text hsText = new Text(isNew ? "★ NEW HIGH SCORE! ★" : "BEST: " + prev);
        hsText.setStyle("-fx-font-family:'Courier New';-fx-font-size:18px;-fx-font-weight:bold;");
        hsText.setFill(isNew ? Color.GOLD : Color.web("#666688"));
        if (isNew) hsText.setEffect(new DropShadow(15, Color.GOLD));

        MenuButton replayBtn = new MenuButton("▶  PLAY AGAIN", "#00ffcc");
        MenuButton menuBtn   = new MenuButton("⌂  MAIN MENU",  "#aaaaff");

        replayBtn.setOnAction(onReplay);
        menuBtn.setOnAction(onReplay); // goes back to menu via same callback

        VBox layout = new VBox(20, title, scoreText, waveText, hsText,
            spacer(10), replayBtn, menuBtn);
        layout.setAlignment(Pos.CENTER);
        layout.setLayoutX(W / 2 - 150);
        layout.setLayoutY(80);

        root.getChildren().add(layout);

        // Animate in
        layout.setOpacity(0);
        FadeTransition ft = new FadeTransition(Duration.millis(600), layout);
        ft.setToValue(1); ft.play();

        ScaleTransition st = new ScaleTransition(Duration.millis(400), title);
        st.setFromX(0.5); st.setFromY(0.5); st.setToX(1); st.setToY(1); st.play();

        SoundManager.play("gameover");
    }

    private Rectangle spacer(double h) { return new Rectangle(1, h, Color.TRANSPARENT); }
}
