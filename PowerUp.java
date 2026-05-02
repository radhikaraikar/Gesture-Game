package com.gesturegame;

import javafx.scene.effect.Glow;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

/**
 * Collectible power-up that drifts downward.
 * Types: HEALTH, SPECIAL ammo, SCORE bonus.
 */
public class PowerUp {

    public enum Type { HEALTH, SPECIAL, SCORE }

    private final Pane root;
    private final Pane node;
    private double x, y;
    private boolean active = true;
    private final Type type;
    private final double speed = 1.5;

    private static final java.util.Random RNG = new java.util.Random();

    public PowerUp(Pane root, double x, double y) {
        this.root = root;
        this.x    = x;
        this.y    = y;
        this.type = Type.values()[RNG.nextInt(Type.values().length)];

        node = buildNode();
        node.setLayoutX(x - 14);
        node.setLayoutY(y - 14);
        root.getChildren().add(node);
    }

    public void update() {
        y += speed;
        node.setLayoutX(x - 14);
        node.setLayoutY(y - 14);
        // Gentle bob
        node.setTranslateY(Math.sin(System.currentTimeMillis() / 300.0) * 3);
        if (y > 700) deactivate();
    }

    public void collect() { deactivate(); }

    private void deactivate() {
        active = false;
        root.getChildren().remove(node);
    }

    private Pane buildNode() {
        Color color = switch (type) {
            case HEALTH  -> Color.web("#00ff88");
            case SPECIAL -> Color.web("#ff00ff");
            case SCORE   -> Color.GOLD;
        };
        String label = switch (type) {
            case HEALTH  -> "♥";
            case SPECIAL -> "★";
            case SCORE   -> "$";
        };

        Circle bg = new Circle(14, color.deriveColor(0, 1, 0.4, 0.8));
        bg.setStroke(color); bg.setStrokeWidth(2);
        bg.setEffect(new Glow(1.0));

        Text t = new Text(label);
        t.setFill(Color.WHITE);
        t.setStyle("-fx-font-size:14px; -fx-font-weight:bold;");
        t.setLayoutX(5); t.setLayoutY(19);

        return new Pane(bg, t);
    }

    public double getX()   { return x; }
    public double getY()   { return y; }
    public Type   getType(){ return type; }
    public boolean isActive() { return active; }
}
