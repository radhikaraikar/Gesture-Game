package com.gesturegame;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;

import java.util.HashSet;
import java.util.Set;

/**
 * Keyboard + mouse fallback input.
 * WASD / Arrow keys move the ship.
 * Space = shoot, Z = special, X = bomb, S = shield (hold).
 * Mouse move also controls ship position.
 * Escape = pause.
 */
public class InputManager {

    private final Set<KeyCode> held = new HashSet<>();

    // Mouse position (0-1 normalized)
    private double mouseX = 0.5, mouseY = 0.5;
    private boolean mouseActive = false;

    // Synthesized gesture from keyboard/mouse
    private GestureDetector.GestureResult syntheticResult = new GestureDetector.GestureResult();

    private Runnable onPause;
    private boolean  paused = false;

    public void attach(Scene scene) {
        scene.setOnKeyPressed(e  -> { held.add(e.getCode()); handleKeyPress(e.getCode()); });
        scene.setOnKeyReleased(e -> held.remove(e.getCode()));

        scene.setOnMouseMoved(e  -> updateMouse(e, scene));
        scene.setOnMouseDragged(e-> updateMouse(e, scene));
    }

    private void updateMouse(MouseEvent e, Scene scene) {
        mouseX = e.getX() / scene.getWidth();
        mouseY = e.getY() / scene.getHeight();
        mouseActive = true;
    }

    private void handleKeyPress(KeyCode code) {
        if (code == KeyCode.ESCAPE && onPause != null) onPause.run();
    }

    /** Call every frame — builds a GestureResult from current input state. */
    public GestureDetector.GestureResult poll(double gameW, double gameH) {
        GestureDetector.GestureResult r = new GestureDetector.GestureResult();

        // Position: mouse takes priority, then keyboard
        if (mouseActive) {
            r.handX = mouseX;
            r.handY = mouseY;
            r.handDetected = true;
        } else if (isAnyMovementKey()) {
            r.handX = syntheticResult.handX;
            r.handY = syntheticResult.handY;
            if (held.contains(KeyCode.LEFT)  || held.contains(KeyCode.A)) r.handX -= 0.012;
            if (held.contains(KeyCode.RIGHT) || held.contains(KeyCode.D)) r.handX += 0.012;
            if (held.contains(KeyCode.UP)    || held.contains(KeyCode.W)) r.handY -= 0.012;
            if (held.contains(KeyCode.DOWN)  || held.contains(KeyCode.S)) r.handY += 0.012;
            r.handX = Math.max(0.05, Math.min(0.95, r.handX));
            r.handY = Math.max(0.05, Math.min(0.95, r.handY));
            syntheticResult.handX = r.handX;
            syntheticResult.handY = r.handY;
            r.handDetected = true;
        }

        // Gesture from keys
        if (held.contains(KeyCode.SHIFT)) {
            r.gesture = GestureDetector.Gesture.FIST;          // Shield
        } else if (held.contains(KeyCode.X)) {
            r.gesture = GestureDetector.Gesture.THREE_FINGERS; // Bomb
        } else if (held.contains(KeyCode.Z)) {
            r.gesture = GestureDetector.Gesture.TWO_FINGERS;   // Special
        } else if (held.contains(KeyCode.SPACE) || held.contains(KeyCode.ENTER)) {
            r.gesture = GestureDetector.Gesture.ONE_FINGER;    // Shoot
        } else if (r.handDetected) {
            r.gesture = GestureDetector.Gesture.OPEN_PALM;     // Move
        }

        r.fingerCount = r.gesture.ordinal();
        return r;
    }

    private boolean isAnyMovementKey() {
        return held.contains(KeyCode.LEFT)  || held.contains(KeyCode.RIGHT) ||
               held.contains(KeyCode.UP)    || held.contains(KeyCode.DOWN)  ||
               held.contains(KeyCode.A)     || held.contains(KeyCode.D)     ||
               held.contains(KeyCode.W)     || held.contains(KeyCode.S);
    }

    public void setOnPause(Runnable r) { this.onPause = r; }
    public boolean isMouseActive()     { return mouseActive; }
}
