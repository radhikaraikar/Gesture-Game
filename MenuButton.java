package com.gesturegame;

import javafx.scene.Cursor;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

/**
 * Reusable styled menu button — glows on hover, scales on press.
 */
public class MenuButton extends StackPane {

    private Runnable action;

    public MenuButton(String label, String colorHex) {
        Color color = Color.web(colorHex);

        Rectangle bg = new Rectangle(280, 48);
        bg.setArcWidth(12); bg.setArcHeight(12);
        bg.setFill(color.deriveColor(0, 1, 0.15, 0.85));
        bg.setStroke(color); bg.setStrokeWidth(1.5);

        Text text = new Text(label);
        text.setFill(color);
        text.setStyle("-fx-font-family:'Courier New';-fx-font-size:16px;-fx-font-weight:bold;");

        getChildren().addAll(bg, text);
        setCursor(Cursor.HAND);

        DropShadow glow = new DropShadow(0, color);
        setEffect(glow);

        setOnMouseEntered(e -> {
            glow.setRadius(18);
            bg.setFill(color.deriveColor(0, 1, 0.25, 0.95));
            setScaleX(1.04); setScaleY(1.04);
        });
        setOnMouseExited(e -> {
            glow.setRadius(0);
            bg.setFill(color.deriveColor(0, 1, 0.15, 0.85));
            setScaleX(1); setScaleY(1);
        });
        setOnMousePressed(e  -> { setScaleX(0.97); setScaleY(0.97); });
        setOnMouseReleased(e -> { setScaleX(1.04); setScaleY(1.04); if (action != null) action.run(); });
    }

    public void setOnAction(Runnable r) { this.action = r; }
}
