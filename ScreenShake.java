package com.gesturegame;

import javafx.scene.layout.Pane;

/**
 * Applies a trauma-based screen shake to the game root pane.
 * Call trauma(amount) to add shake. Call update() every frame.
 */
public class ScreenShake {

    private final Pane target;
    private double trauma   = 0;   // 0-1
    private double time     = 0;

    private static final double DECAY      = 2.5;  // trauma decay per second
    private static final double MAX_OFFSET = 18;
    private static final double FREQUENCY  = 60;

    public ScreenShake(Pane target) { this.target = target; }

    public void trauma(double amount) {
        trauma = Math.min(1.0, trauma + amount);
    }

    public void update(double dt) {
        if (trauma <= 0) { target.setTranslateX(0); target.setTranslateY(0); return; }

        time += dt;
        double shake = trauma * trauma;
        double ox = MAX_OFFSET * shake * (noise(time * FREQUENCY)       - 0.5) * 2;
        double oy = MAX_OFFSET * shake * (noise(time * FREQUENCY + 100) - 0.5) * 2;

        target.setTranslateX(ox);
        target.setTranslateY(oy);

        trauma = Math.max(0, trauma - DECAY * dt);
    }

    // Simple value noise
    private double noise(double t) {
        return (Math.sin(t * 1.3) * 0.5 + Math.sin(t * 2.7 + 1) * 0.3 + Math.sin(t * 5.1 + 2) * 0.2 + 1) * 0.5;
    }
}
