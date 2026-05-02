package com.gesturegame;

import javafx.geometry.Pos;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

/**
 * In-game pause overlay. Shows over the game without destroying state.
 * Resume / Restart / Quit buttons.
 */
public class PauseOverlay {

    private final Pane     root;
    private final Pane     overlay;
    private boolean        visible = false;

    private Runnable onResume;
    private Runnable onRestart;
    private Runnable onQuit;

    private static final double W = 900, H = 650;

    public PauseOverlay(Pane root) {
        this.root = root;

        // Semi-transparent backdrop
        Rectangle backdrop = new Rectangle(W, H, Color.web("#000020", 0.82));

        Text title = new Text("PAUSED");
        title.setStyle("-fx-font-family:'Courier New';-fx-font-size:56px;-fx-font-weight:bold;");
        title.setFill(Color.web("#00ffcc"));
        title.setEffect(new DropShadow(25, Color.web("#00ffcc")));

        Text hint = new Text("ESC to resume");
        hint.setStyle("-fx-font-family:'Courier New';-fx-font-size:13px;");
        hint.setFill(Color.web("#556677"));

        MenuButton resumeBtn  = new MenuButton("▶  RESUME",      "#00ffcc");
        MenuButton restartBtn = new MenuButton("↺  RESTART",     "#aaaaff");
        MenuButton quitBtn    = new MenuButton("⌂  MAIN MENU",   "#ff4466");

        resumeBtn.setOnAction(()  -> { if (onResume  != null) onResume.run(); });
        restartBtn.setOnAction(() -> { if (onRestart != null) onRestart.run(); });
        quitBtn.setOnAction(()    -> { if (onQuit    != null) onQuit.run(); });

        VBox box = new VBox(18, title, hint, spacer(10), resumeBtn, restartBtn, quitBtn);
        box.setAlignment(Pos.CENTER);
        box.setLayoutX(W / 2 - 145);
        box.setLayoutY(120);

        overlay = new Pane(backdrop, box);
        overlay.setVisible(false);
        root.getChildren().add(overlay);
    }

    public void show() {
        visible = true;
        overlay.setVisible(true);
        overlay.toFront();
    }

    public void hide() {
        visible = false;
        overlay.setVisible(false);
    }

    public boolean isVisible() { return visible; }

    public void setOnResume(Runnable r)  { this.onResume  = r; }
    public void setOnRestart(Runnable r) { this.onRestart = r; }
    public void setOnQuit(Runnable r)    { this.onQuit    = r; }

    private Rectangle spacer(double h) { return new Rectangle(1, h, Color.TRANSPARENT); }
}
