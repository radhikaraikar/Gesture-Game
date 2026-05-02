package com.gesturegame;

import javafx.scene.layout.Pane;

/**
 * Singleton that owns the GestureDetector, InputManager, and active GameLoop.
 */
public class GameController {

    private static GameController instance;
    public static GameController getInstance() {
        if (instance == null) instance = new GameController();
        return instance;
    }

    private final GestureDetector detector   = new GestureDetector();
    private final InputManager    input      = new InputManager();
    private GameLoop              activeLoop;
    private boolean               detectorStarted = false;

    private GameController() {}

    public void startDetector() {
        if (!detectorStarted) { detector.start(); detectorStarted = true; }
    }

    public void startGame(Pane gameRoot, Runnable onGameOver, GameLoop.Difficulty difficulty) {
        stopGame();
        startDetector();
        activeLoop = new GameLoop(gameRoot, detector, input, onGameOver, difficulty);
        activeLoop.start();
    }

    public void stopGame() {
        if (activeLoop != null) { activeLoop.stop(); activeLoop = null; }
    }

    public void shutdown() { stopGame(); detector.stop(); }

    public GestureDetector getDetector() { return detector; }
    public InputManager    getInput()    { return input; }
    public GameLoop        getActiveLoop() { return activeLoop; }
}
