# Gesture Game — Setup & Run Guide

## Requirements
- JDK 17+ → https://adoptium.net
- Maven 3.8+ → https://maven.apache.org
- Webcam (optional — game runs in simulated mode without one)
- OpenCV 4.8.0 (optional — for real gesture detection)

---

## Quick Start (Simulated Mode — No Webcam Needed)

The game works immediately without OpenCV. The gesture detector
auto-switches to a simulated mode that cycles through gestures.

```bash
# Windows
run.bat

# Linux / macOS
chmod +x run.sh && ./run.sh
```

Or manually:
```bash
cd gesture-game
mvn javafx:run
```

---

## Enable Real Gesture Detection (Webcam)

### Step 1 — Download OpenCV 4.8.0
- Go to https://opencv.org/releases/ → download 4.8.0
- Windows: run the self-extracting .exe
- Linux: build from source or use: `sudo apt install libopencv-dev`
- macOS: `brew install opencv`

### Step 2 — Get the Java JAR
Inside the OpenCV install:
```
opencv/build/bin/opencv-480.jar        ← copy to gesture-game/lib/
opencv/build/java/x64/opencv_java480.dll  (Windows)
opencv/build/lib/libopencv_java480.so     (Linux)
opencv/build/lib/libopencv_java480.dylib  (macOS)
```
Copy the native file to: `gesture-game/lib/native/`

### Step 3 — Run
```bash
# Windows
run.bat

# Linux/macOS
./run.sh
```

---

## Project Structure
```
gesture-game/
├── pom.xml                          Maven build file
├── run.bat / run.sh                 Launch scripts
├── lib/
│   ├── opencv-480.jar               OpenCV Java bindings
│   └── native/
│       └── opencv_java480.dll/.so   Native library
└── src/main/java/com/gesturegame/
    ├── App.java                     Entry point
    ├── GameController.java          Singleton coordinator
    ├── GestureDetector.java         Webcam + CV pipeline
    ├── GameLoop.java                AnimationTimer game loop
    ├── Player.java                  Ship entity
    ├── Enemy.java                   3 enemy types + boss
    ├── Bullet.java                  Normal / special / bomb
    ├── PowerUp.java                 Collectible drops
    ├── ParticleSystem.java          Explosion / burst FX
    ├── HUD.java                     Score, health, gesture UI
    ├── SoundManager.java            AudioClip SFX
    ├── MenuScreen.java              Animated main menu
    ├── MenuButton.java              Reusable styled button
    ├── GameOverScreen.java          Score + high score screen
    └── HowToScreen.java             Gesture reference card
```

---

## Gesture Controls
| Gesture      | Action              |
|--------------|---------------------|
| ✋ Open Palm  | Move ship           |
| ✊ Fist       | Activate shield     |
| ☝ 1 Finger   | Shoot               |
| ✌ 2 Fingers  | Triple special shot |
| 🤟 3 Fingers  | Bomb (AOE)          |

---

## Tuning Gesture Detection
Edit `GestureDetector.java` lines:
```java
private static final Scalar SKIN_LOW  = new Scalar(0,  20,  70);
private static final Scalar SKIN_HIGH = new Scalar(20, 255, 255);
```
- If detection is poor under your lighting, adjust the H (hue) range
- Darker skin tones: increase SKIN_HIGH H to 25-30
- Use HSV color picker to find your skin tone values

---

## Adding Sound Effects
Place `.wav` files in `src/main/resources/sounds/`:
- `shoot.wav`, `explode.wav`, `special.wav`, `bomb.wav`
- `hit.wav`, `powerup.wav`, `wave.wav`, `gameover.wav`

Free SFX: https://freesound.org (search "laser", "explosion", "powerup")
