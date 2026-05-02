package com.gesturegame;

import javafx.scene.effect.Glow;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;

/**
 * Player bullet — moves upward each frame.
 * Special bullets are wider and have a different color.
 */
public class Bullet {

    public enum BulletType { NORMAL, SPECIAL, BOMB }

    private final Pane root;
    private final Rectangle node;
    private double x, y;
    private final double speed;
    private final BulletType type;
    private boolean active = true;

    public Bullet(Pane root, double startX, double startY, BulletType type) {
        this.root  = root;
        this.x     = startX;
        this.y     = startY;
        this.type  = type;

        double w, h;
        Color  c1, c2;
        switch (type) {
            case SPECIAL -> { w = 12; h = 24; c1 = Color.web("#ff00ff"); c2 = Color.web("#ff88ff"); speed = 14; }
            case BOMB    -> { w = 20; h = 20; c1 = Color.web("#ff4400"); c2 = Color.web("#ffaa00"); speed = 8;  }
            default      -> { w = 5;  h = 18; c1 = Color.web("#00ffcc"); c2 = Color.web("#00aaff"); speed = 16; }
        }

        node = new Rectangle(w, h,
            new LinearGradient(0,0,0,1,true, CycleMethod.NO_CYCLE,
                new Stop(0, c1), new Stop(1, c2)));
        node.setArcWidth(w); node.setArcHeight(w);
        node.setEffect(new Glow(0.9));
        node.setLayoutX(x - w / 2);
        node.setLayoutY(y - h);

        root.getChildren().add(node);
    }

    public void update() {
        y -= speed;
        node.setLayoutX(x - node.getWidth() / 2);
        node.setLayoutY(y - node.getHeight());
        if (y < -20) deactivate();
    }

    public void deactivate() {
        active = false;
        root.getChildren().remove(node);
    }

    public boolean isActive()  { return active; }
    public double  getX()      { return x; }
    public double  getY()      { return y; }
    public BulletType getType(){ return type; }
    public javafx.scene.Node getNode() { return node; }
}
