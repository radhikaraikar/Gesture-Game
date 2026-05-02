package com.gesturegame;

import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;

/**
 * Player ship — drawn entirely with JavaFX shapes (no image assets needed).
 * Supports shield visual, damage flash, and thrust animation.
 */
public class Player {

    public static final double WIDTH  = 40;
    public static final double HEIGHT = 50;

    private final Pane root;
    private final Pane shipNode;

    // Stats
    private int    health     = 3;
    private int    score      = 0;
    private int    specialAmmo = 3;
    private boolean shielded  = false;
    private double  x, y;

    // Visual
    private final Rectangle  body;
    private final Polygon    nose;
    private final Circle     engine;
    private final Circle     shieldCircle;
    private final DropShadow glow;

    public Player(Pane root, double startX, double startY) {
        this.root = root;
        this.x = startX;
        this.y = startY;

        // ── Ship body ──────────────────────────────────────────────
        body = new Rectangle(WIDTH, HEIGHT,
            new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#00d4ff")),
                new Stop(1, Color.web("#0044aa"))));
        body.setArcWidth(10); body.setArcHeight(10);

        // Nose cone
        nose = new Polygon(WIDTH/2, 0,  0, HEIGHT*0.4,  WIDTH, HEIGHT*0.4);
        nose.setFill(Color.web("#00ffcc"));

        // Engine glow
        engine = new Circle(WIDTH / 2, HEIGHT + 8, 10,
            new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#ff6600")),
                new Stop(1, Color.TRANSPARENT)));

        // Shield ring
        shieldCircle = new Circle(WIDTH / 2, HEIGHT / 2, WIDTH * 0.9);
        shieldCircle.setFill(Color.TRANSPARENT);
        shieldCircle.setStroke(Color.web("#00ffff", 0.7));
        shieldCircle.setStrokeWidth(3);
        shieldCircle.setVisible(false);

        // Glow effect
        glow = new DropShadow(20, Color.web("#00d4ff"));
        glow.setInput(new Glow(0.6));

        shipNode = new Pane(engine, body, nose, shieldCircle);
        shipNode.setEffect(glow);
        shipNode.setLayoutX(x - WIDTH / 2);
        shipNode.setLayoutY(y - HEIGHT / 2);

        root.getChildren().add(shipNode);
    }

    // ── Movement ───────────────────────────────────────────────────
    public void moveTo(double nx, double ny) {
        double clamped_x = Math.max(WIDTH / 2, Math.min(root.getWidth()  - WIDTH / 2,  nx));
        double clamped_y = Math.max(HEIGHT / 2, Math.min(root.getHeight() - HEIGHT / 2, ny));

        // Smooth lerp
        x += (clamped_x - x) * 0.18;
        y += (clamped_y - y) * 0.18;

        shipNode.setLayoutX(x - WIDTH / 2);
        shipNode.setLayoutY(y - HEIGHT / 2);

        // Tilt based on horizontal movement
        double dx = clamped_x - x;
        shipNode.setRotate(dx * 0.3);
    }

    // ── Shield ─────────────────────────────────────────────────────
    public void setShield(boolean active) {
        shielded = active;
        shieldCircle.setVisible(active);
        glow.setColor(active ? Color.web("#00ffff") : Color.web("#00d4ff"));
    }

    // ── Damage ─────────────────────────────────────────────────────
    public boolean takeDamage() {
        if (shielded) return false;
        health--;
        flashDamage();
        return health <= 0;
    }

    private void flashDamage() {
        body.setFill(Color.RED);
        javafx.animation.PauseTransition pt = new javafx.animation.PauseTransition(javafx.util.Duration.millis(150));
        pt.setOnFinished(e -> body.setFill(
            new RadialGradient(0,0,0.5,0.5,0.5,true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#00d4ff")), new Stop(1, Color.web("#0044aa")))));
        pt.play();
        // Shake
        javafx.animation.TranslateTransition shake = new javafx.animation.TranslateTransition(
            javafx.util.Duration.millis(50), shipNode);
        shake.setByX(8); shake.setCycleCount(4); shake.setAutoReverse(true); shake.play();
    }

    // ── Getters ────────────────────────────────────────────────────
    public double getX()        { return x; }
    public double getY()        { return y; }
    public int    getHealth()   { return health; }
    public int    getScore()    { return score; }
    public int    getSpecialAmmo() { return specialAmmo; }
    public boolean isShielded() { return shielded; }
    public javafx.scene.Node getNode() { return shipNode; }

    public void addScore(int pts) { score += pts; }
    public void useSpecial()      { if (specialAmmo > 0) specialAmmo--; }
    public boolean hasSpecial()   { return specialAmmo > 0; }
    public void addSpecialAmmo()  { specialAmmo = Math.min(specialAmmo + 1, 5); }
    public void restoreHealth()   { health = Math.min(health + 1, 3); }

    public void remove() { root.getChildren().remove(shipNode); }
}
