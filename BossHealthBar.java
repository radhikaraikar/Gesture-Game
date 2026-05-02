package com.gesturegame;

import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

/**
 * Animated boss health bar shown at the top-center of the screen.
 */
public class BossHealthBar {

    private final Pane      root;
    private final Pane      container;
    private final Rectangle fill;
    private final Text      label;
    private final int       maxHealth;

    private static final double BAR_W = 400;
    private static final double BAR_H = 18;

    public BossHealthBar(Pane root, double gameW, String bossName, int maxHp) {
        this.root      = root;
        this.maxHealth = maxHp;

        // Background track
        Rectangle track = new Rectangle(BAR_W + 4, BAR_H + 4, Color.web("#110011"));
        track.setArcWidth(8); track.setArcHeight(8);
        track.setStroke(Color.web("#ff0044", 0.6)); track.setStrokeWidth(1.5);

        // Fill bar
        fill = new Rectangle(BAR_W, BAR_H,
            new LinearGradient(0,0,1,0,true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#ff0044")),
                new Stop(0.5, Color.web("#ff6600")),
                new Stop(1, Color.web("#ffaa00"))));
        fill.setArcWidth(6); fill.setArcHeight(6);
        fill.setLayoutX(2); fill.setLayoutY(2);
        fill.setEffect(new DropShadow(10, Color.web("#ff0044")));

        label = new Text(bossName.toUpperCase());
        label.setStyle("-fx-font-family:'Courier New';-fx-font-size:13px;-fx-font-weight:bold;");
        label.setFill(Color.web("#ffaaaa"));
        label.setLayoutX(BAR_W / 2 - 40); label.setLayoutY(-4);

        container = new Pane(track, fill, label);
        container.setLayoutX(gameW / 2 - BAR_W / 2 - 2);
        container.setLayoutY(12);

        root.getChildren().add(container);
    }

    public void update(int currentHp) {
        double pct = Math.max(0, (double) currentHp / maxHealth);
        fill.setWidth(BAR_W * pct);

        // Color shift as health drops
        Color c = pct > 0.5 ? Color.web("#ff6600") : pct > 0.25 ? Color.web("#ff2200") : Color.web("#ff0000");
        fill.setFill(new LinearGradient(0,0,1,0,true, CycleMethod.NO_CYCLE,
            new Stop(0, c), new Stop(1, Color.web("#ffaa00"))));
    }

    public void remove() { root.getChildren().remove(container); }
}
