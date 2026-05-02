package com.gesturegame;

import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;

/**
 * Enemy entity. Three types with different AI behaviors:
 *  DRONE   — straight down
 *  TRACKER — follows player X
 *  ZIGZAG  — sine-wave movement
 */
public class Enemy {

    public enum EnemyType { DRONE, TRACKER, ZIGZAG, BOSS }

    private final Pane root;
    private final Pane node;
    private double x, y;
    private int    health;
    private final double speed;
    private final EnemyType type;
    private boolean active = true;
    private double  zigzagPhase;
    private long    spawnTime;

    // Points awarded on kill
    public static final int[] POINTS = { 10, 20, 15, 100 };

    public Enemy(Pane root, double startX, double startY, EnemyType type, int wave) {
        this.root      = root;
        this.x         = startX;
        this.y         = startY;
        this.type      = type;
        this.spawnTime = System.currentTimeMillis();
        this.zigzagPhase = Math.random() * Math.PI * 2;

        // Scale difficulty with wave
        double waveBonus = 1 + wave * 0.08;
        switch (type) {
            case DRONE   -> { health = 1; speed = 2.0 * waveBonus; }
            case TRACKER -> { health = 2; speed = 1.5 * waveBonus; }
            case ZIGZAG  -> { health = 1; speed = 2.5 * waveBonus; }
            case BOSS    -> { health = 15 + wave * 2; speed = 1.0 * waveBonus; }
            default      -> { health = 1; speed = 2.0; }
        }

        node = buildShape(type);
        node.setLayoutX(x - getSize() / 2);
        node.setLayoutY(y - getSize() / 2);
        root.getChildren().add(node);
    }

    // ── AI Update ──────────────────────────────────────────────────
    public void update(double playerX, double playerY) {
        double elapsed = (System.currentTimeMillis() - spawnTime) / 1000.0;

        switch (type) {
            case DRONE   -> y += speed;
            case TRACKER -> {
                y += speed;
                double dx = playerX - x;
                x += Math.signum(dx) * Math.min(Math.abs(dx) * 0.03, speed * 0.6);
            }
            case ZIGZAG  -> {
                y += speed;
                x += Math.sin(elapsed * 3 + zigzagPhase) * 3.5;
            }
            case BOSS    -> {
                y += speed * 0.3;
                x += Math.sin(elapsed * 1.5) * 2.5;
                x = Math.max(40, Math.min(root.getWidth() - 40, x));
            }
        }

        node.setLayoutX(x - getSize() / 2);
        node.setLayoutY(y - getSize() / 2);

        if (y > root.getHeight() + 60) deactivate();
    }

    public boolean hit(int damage) {
        health -= damage;
        // Flash white on hit
        node.setOpacity(0.4);
        javafx.animation.PauseTransition pt = new javafx.animation.PauseTransition(javafx.util.Duration.millis(80));
        pt.setOnFinished(e -> { if (active) node.setOpacity(1.0); });
        pt.play();
        return health <= 0;
    }

    public void deactivate() {
        active = false;
        root.getChildren().remove(node);
    }

    // ── Shape builders ─────────────────────────────────────────────
    private Pane buildShape(EnemyType t) {
        return switch (t) {
            case DRONE   -> buildDrone();
            case TRACKER -> buildTracker();
            case ZIGZAG  -> buildZigzag();
            case BOSS    -> buildBoss();
        };
    }

    private Pane buildDrone() {
        Polygon tri = new Polygon(20,0, 0,40, 40,40);
        tri.setFill(new RadialGradient(0,0,0.5,0.5,0.5,true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#ff4444")), new Stop(1, Color.web("#880000"))));
        tri.setEffect(new DropShadow(10, Color.RED));
        return new Pane(tri);
    }

    private Pane buildTracker() {
        Circle c = new Circle(22, 22, 22,
            new RadialGradient(0,0,0.5,0.5,0.5,true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#ff8800")), new Stop(1, Color.web("#882200"))));
        c.setEffect(new DropShadow(12, Color.ORANGE));
        return new Pane(c);
    }

    private Pane buildZigzag() {
        Polygon diamond = new Polygon(18,0, 36,18, 18,36, 0,18);
        diamond.setFill(new RadialGradient(0,0,0.5,0.5,0.5,true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#cc00ff")), new Stop(1, Color.web("#440066"))));
        diamond.setEffect(new DropShadow(10, Color.PURPLE));
        return new Pane(diamond);
    }

    private Pane buildBoss() {
        Polygon hex = new Polygon(40,0, 70,20, 70,60, 40,80, 10,60, 10,20);
        hex.setFill(new RadialGradient(0,0,0.5,0.5,0.5,true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#ff0044")), new Stop(1, Color.web("#660011"))));
        hex.setEffect(new DropShadow(25, Color.web("#ff0044")));
        Circle core = new Circle(40, 40, 15, Color.web("#ffaaaa", 0.8));
        return new Pane(hex, core);
    }

    // ── Getters ────────────────────────────────────────────────────
    public double    getX()      { return x; }
    public double    getY()      { return y; }
    public double    getSize()   { return type == EnemyType.BOSS ? 80 : 40; }
    public boolean   isActive()  { return active; }
    public EnemyType getType()   { return type; }
    public int       getHealth() { return health; }
    public int       getPoints() { return POINTS[type.ordinal()]; }
    public javafx.scene.Node getNode() { return node; }
}
