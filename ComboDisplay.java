package com.gesturegame;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.util.Duration;

/**
 * Animated combo multiplier display.
 * Pops in when combo > 1, fades out after timeout.
 */
public class ComboDisplay {

    private final Pane root;
    private final Text comboText;
    private final Text multiplierText;
    private int  combo     = 0;
    private long lastKill  = 0;
    private static final long COMBO_WINDOW = 3_000_000_000L; // 3 seconds

    public ComboDisplay(Pane root, double gameW) {
        this.root = root;

        comboText = new Text("COMBO");
        comboText.setStyle("-fx-font-family:'Courier New';-fx-font-size:14px;-fx-font-weight:bold;");
        comboText.setFill(Color.web("#ffaa00"));
        comboText.setLayoutX(gameW / 2 - 30);
        comboText.setLayoutY(gameW / 2);  // repositioned in update

        multiplierText = new Text("x1");
        multiplierText.setStyle("-fx-font-family:'Courier New';-fx-font-size:42px;-fx-font-weight:bold;");
        multiplierText.setFill(Color.web("#ffdd00"));
        multiplierText.setEffect(new DropShadow(20, Color.web("#ff8800")));
        multiplierText.setLayoutX(gameW / 2 - 25);
        multiplierText.setLayoutY(120);

        comboText.setLayoutX(gameW / 2 - 28);
        comboText.setLayoutY(130);

        comboText.setVisible(false);
        multiplierText.setVisible(false);

        root.getChildren().addAll(multiplierText, comboText);
    }

    public void registerKill() {
        long now = System.nanoTime();
        if (now - lastKill < COMBO_WINDOW) {
            combo++;
        } else {
            combo = 1;
        }
        lastKill = now;
        if (combo > 1) showCombo();
    }

    public void update() {
        long now = System.nanoTime();
        if (combo > 1 && now - lastKill > COMBO_WINDOW) {
            combo = 0;
            comboText.setVisible(false);
            multiplierText.setVisible(false);
        }
    }

    public int getMultiplier() { return Math.max(1, combo); }

    private void showCombo() {
        multiplierText.setText("x" + combo);
        multiplierText.setVisible(true);
        comboText.setVisible(true);

        // Color escalation
        String color = combo >= 10 ? "#ff00ff" : combo >= 5 ? "#ff4400" : "#ffdd00";
        multiplierText.setFill(Color.web(color));
        multiplierText.setEffect(new DropShadow(20, Color.web(color)));

        ScaleTransition st = new ScaleTransition(Duration.millis(200), multiplierText);
        st.setFromX(1.5); st.setFromY(1.5); st.setToX(1); st.setToY(1); st.play();
    }
}
