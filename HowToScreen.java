package com.gesturegame;

import javafx.geometry.Pos;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

/**
 * How-to-play screen showing gesture → action mapping.
 */
public class HowToScreen {

    private final Pane     root;
    private final Runnable onBack;
    private static final double W = 900, H = 650;

    public HowToScreen(Pane root, Runnable onBack) {
        this.root   = root;
        this.onBack = onBack;
    }

    public void show() {
        Rectangle bg = new Rectangle(W, H,
            new LinearGradient(0,0,0,1,true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#000010")), new Stop(1, Color.web("#050520"))));
        root.getChildren().add(bg);

        Text title = new Text("HOW TO PLAY");
        title.setStyle("-fx-font-family:'Courier New';-fx-font-size:42px;-fx-font-weight:bold;");
        title.setFill(Color.web("#00ffcc"));
        title.setEffect(new DropShadow(20, Color.web("#00ffcc")));

        Text sub = new Text("Show your hand to the webcam and use these gestures:");
        sub.setStyle("-fx-font-family:'Courier New';-fx-font-size:14px;");
        sub.setFill(Color.web("#888899"));

        // Gesture table
        GridPane grid = new GridPane();
        grid.setHgap(30); grid.setVgap(14);
        grid.setAlignment(Pos.CENTER);

        String[][] gestures = {
            {"✋", "Open Palm",    "Move your ship",          "#00ffcc"},
            {"✊", "Fist",         "Activate shield",         "#4488ff"},
            {"☝", "1 Finger",     "Shoot bullet",            "#ffff00"},
            {"✌", "2 Fingers",    "Triple special shot",     "#ff00ff"},
            {"🤟", "3 Fingers",   "Launch bomb (AOE)",       "#ff4400"},
        };

        for (int i = 0; i < gestures.length; i++) {
            Text icon   = new Text(gestures[i][0]);
            icon.setStyle("-fx-font-size:32px;");

            Text name   = styledCell(gestures[i][1], 16, gestures[i][3]);
            Text action = styledCell(gestures[i][2], 14, "#aaaacc");

            grid.add(icon,   0, i);
            grid.add(name,   1, i);
            grid.add(action, 2, i);
        }

        Text tip = new Text("💡 Tip: Use good lighting and keep your hand 30-60cm from the camera.");
        tip.setStyle("-fx-font-family:'Courier New';-fx-font-size:12px;");
        tip.setFill(Color.web("#666688"));

        MenuButton backBtn = new MenuButton("← BACK", "#aaaaff");
        backBtn.setOnAction(onBack);

        VBox layout = new VBox(20, title, sub, grid, tip, backBtn);
        layout.setAlignment(Pos.CENTER);
        layout.setLayoutX(W / 2 - 200);
        layout.setLayoutY(60);

        root.getChildren().add(layout);
    }

    private Text styledCell(String s, int size, String color) {
        Text t = new Text(s);
        t.setStyle(String.format("-fx-font-family:'Courier New';-fx-font-size:%dpx;-fx-font-weight:bold;", size));
        t.setFill(Color.web(color));
        return t;
    }
}
