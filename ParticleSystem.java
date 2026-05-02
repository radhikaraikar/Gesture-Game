package com.gesturegame;

import javafx.scene.effect.Glow;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Lightweight CPU particle system using JavaFX Circle nodes.
 * Supports burst, explosion, and trail effects.
 */
public class ParticleSystem {

    private final Pane   root;
    private final Random rng = new Random();
    private final List<Particle> particles = new ArrayList<>();

    public ParticleSystem(Pane root) {
        this.root = root;
    }

    // ── Public API ─────────────────────────────────────────────────

    /** Small colored burst (power-up collect, gesture feedback). */
    public void burst(double x, double y, Color color, int count) {
        for (int i = 0; i < count; i++) {
            double angle = rng.nextDouble() * Math.PI * 2;
            double speed = rng.nextDouble() * 4 + 1;
            particles.add(new Particle(root, x, y,
                Math.cos(angle) * speed, Math.sin(angle) * speed,
                color, rng.nextDouble() * 0.8 + 0.4, 0.04f));
        }
    }

    /** Large explosion (enemy death). */
    public void explode(double x, double y, boolean big) {
        int count = big ? 60 : 25;
        Color[] colors = { Color.web("#ff4400"), Color.web("#ffaa00"), Color.web("#ffff00"), Color.WHITE };
        for (int i = 0; i < count; i++) {
            double angle = rng.nextDouble() * Math.PI * 2;
            double speed = rng.nextDouble() * (big ? 8 : 5) + 1;
            Color c = colors[rng.nextInt(colors.length)];
            particles.add(new Particle(root, x, y,
                Math.cos(angle) * speed, Math.sin(angle) * speed,
                c, rng.nextDouble() * 1.2 + 0.5, 0.025f));
        }
    }

    /** Update all particles — call every frame. */
    public void update() {
        Iterator<Particle> it = particles.iterator();
        while (it.hasNext()) {
            Particle p = it.next();
            p.update();
            if (p.isDead()) {
                root.getChildren().remove(p.node);
                it.remove();
            }
        }
    }

    // ── Particle ───────────────────────────────────────────────────
    private static class Particle {
        final Circle node;
        double x, y, vx, vy;
        float  alpha;
        final float decay;

        Particle(Pane root, double x, double y, double vx, double vy,
                 Color color, double radius, float decay) {
            this.x = x; this.y = y;
            this.vx = vx; this.vy = vy;
            this.alpha = 1f;
            this.decay = decay;

            node = new Circle(radius, color);
            node.setEffect(new Glow(0.8));
            node.setCenterX(x);
            node.setCenterY(y);
            root.getChildren().add(node);
        }

        void update() {
            x += vx; y += vy;
            vy += 0.08; // gravity
            vx *= 0.97; // drag
            alpha -= decay;
            node.setCenterX(x);
            node.setCenterY(y);
            node.setOpacity(Math.max(0, alpha));
        }

        boolean isDead() { return alpha <= 0; }
    }
}
