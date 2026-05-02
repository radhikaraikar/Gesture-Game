package com.gesturegame;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Entry point. Attempts to load OpenCV native library if available,
 * then launches JavaFX. Game runs in simulated mode without OpenCV.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) {
        // Try loading OpenCV — silently skip if not installed
        tryLoadOpenCV();

        StackPane root = new StackPane();
        Scene scene = new Scene(root, 900, 650);

        // CSS is optional — skip if file missing
        var css = getClass().getResource("/styles/game.css");
        if (css != null) scene.getStylesheets().add(css.toExternalForm());

        MenuScreen menu = new MenuScreen(root, stage);
        menu.show();

        stage.setTitle("GestureGame — Hand-Controlled Shooter");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();

        stage.setOnCloseRequest(e -> {
            GameController.getInstance().shutdown();
            System.exit(0);
        });
    }

    private void tryLoadOpenCV() {
        try {
            // Reflectively access Core.NATIVE_LIBRARY_NAME so the class
            // compiles even when opencv jar is absent from the classpath.
            Class<?> core = Class.forName("org.opencv.core.Core");
            String libName = (String) core.getField("NATIVE_LIBRARY_NAME").get(null);
            System.loadLibrary(libName);
            System.out.println("[OpenCV] Native library loaded — real gesture detection active.");
        } catch (ClassNotFoundException e) {
            System.out.println("[OpenCV] JAR not on classpath — running in simulated gesture mode.");
        } catch (UnsatisfiedLinkError e) {
            System.out.println("[OpenCV] Native .dll/.so not found — running in simulated gesture mode.");
            System.out.println("  Place opencv_java480.dll in lib/native/ and use run.bat");
        } catch (Exception e) {
            System.out.println("[OpenCV] Could not load: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
