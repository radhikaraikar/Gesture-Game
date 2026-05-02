package com.gesturegame;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Core game loop — keyboard/mouse + gesture input, screen shake,
 * combo system, boss health bar, pause overlay, difficulty scaling.
 */
public class GameLoop {

    // ── Config ─────────────────────────────────────────────────────
    public static final double GAME_W = 900;
    public static final double GAME_H = 650;
    private static final long  SHOOT_CD   = 280_000_000L;
    private static final long  SPECIAL_CD = 900_000_000L;
    private static final int   BASE_ENEMIES = 8;

    // ── Difficulty ─────────────────────────────────────────────────
    public enum Difficulty { EASY, NORMAL, HARD }
    private final Difficulty difficulty;

    // ── Core refs ──────────────────────────────────────────────────
    private final Pane            root;
    private final GestureDetector detector;
    private final InputManager    input;
    private final Runnable        onGameOver;
    private final AnimationTimer  timer;
    private final Random          rng = new Random();

    // ── Entities ───────────────────────────────────────────────────
    private Player         player;
    private ParticleSystem particles;
    private HUD            hud;
    private ScreenShake    shake;
    private ComboDisplay   combo;
    private PauseOverlay   pauseOverlay;
    private BossHealthBar  bossBar;
    private Enemy          currentBoss;

    private final List<Bullet>  bullets  = new ArrayList<>();
    private final List<Enemy>   enemies  = new ArrayList<>();
    private final List<PowerUp> powerUps = new ArrayList<>();

    // ── State ──────────────────────────────────────────────────────
    private int     wave           = 1;
    private int     enemiesSpawned = 0;
    private long    lastSpawnTime  = 0;
    private long    lastShootTime  = 0;
    private long    lastSpecialTime= 0;
    private long    lastFrameTime  = 0;
    private boolean running        = false;
    private boolean paused         = false;

    // Background
    private final List<javafx.scene.shape.Circle> stars = new ArrayList<>();

    public GameLoop(Pane root, GestureDetector detector, InputManager input,
                    Runnable onGameOver, Difficulty difficulty) {
        this.root       = root;
        this.detector   = detector;
        this.input      = input;
        this.onGameOver = onGameOver;
        this.difficulty = difficulty;

        timer = new AnimationTimer() {
            @Override public void handle(long now) { tick(now); }
        };
    }

    // ── Lifecycle ──────────────────────────────────────────────────
    public void start() {
        root.getChildren().clear();
        bullets.clear(); enemies.clear(); powerUps.clear(); stars.clear();

        setupBackground();
        particles    = new ParticleSystem(root);
        player       = new Player(root, GAME_W / 2, GAME_H - 80);
        hud          = new HUD(root, GAME_W, GAME_H);
        shake        = new ScreenShake(root);
        combo        = new ComboDisplay(root, GAME_W);
        pauseOverlay = new PauseOverlay(root);

        pauseOverlay.setOnResume(this::togglePause);
        pauseOverlay.setOnRestart(() -> { stop(); onGameOver.run(); });
        pauseOverlay.setOnQuit(() -> { stop(); onGameOver.run(); });

        input.setOnPause(this::togglePause);

        // Attach keyboard to scene
        if (root.getScene() != null) input.attach(root.getScene());
        else root.sceneProperty().addListener((obs, o, scene) -> { if (scene != null) input.attach(scene); });

        lastFrameTime = System.nanoTime();
        running = true;
        timer.start();
    }

    public void stop() {
        running = false;
        timer.stop();
        if (bossBar != null) { bossBar.remove(); bossBar = null; }
    }

    public void togglePause() {
        paused = !paused;
        if (paused) pauseOverlay.show();
        else        pauseOverlay.hide();
    }

    // ── Main tick ──────────────────────────────────────────────────
    private void tick(long now) {
        if (!running || paused) return;

        double dt = Math.min((now - lastFrameTime) / 1_000_000_000.0, 0.05);
        lastFrameTime = now;

        // ── Resolve input: gesture OR keyboard/mouse ───────────────
        GestureDetector.GestureResult gesture = detector.getLatest();
        GestureDetector.GestureResult kbInput = input.poll(GAME_W, GAME_H);

        // Keyboard/mouse overrides gesture when hand not detected
        GestureDetector.GestureResult active =
            gesture.handDetected ? gesture : kbInput;

        // ── Move player ────────────────────────────────────────────
        if (active.handDetected) {
            player.moveTo(active.handX * GAME_W, active.handY * GAME_H);
        }

        // ── Actions ────────────────────────────────────────────────
        handleActions(active, now);

        // ── Spawn ──────────────────────────────────────────────────
        spawnEnemies(now);

        // ── Update ────────────────────────────────────────────────
        updateBullets();
        updateEnemies();
        updatePowerUps();
        particles.update();
        combo.update();
        shake.update(dt);
        scrollBackground();

        // ── Boss bar ───────────────────────────────────────────────
        if (currentBoss != null && currentBoss.isActive() && bossBar != null)
            bossBar.update(currentBoss.getHealth());
        else if (currentBoss != null && !currentBoss.isActive()) {
            if (bossBar != null) { bossBar.remove(); bossBar = null; }
            currentBoss = null;
        }

        // ── Collisions ────────────────────────────────────────────
        checkCollisions();

        // ── Wave clear ────────────────────────────────────────────
        if (enemies.isEmpty() && enemiesSpawned >= waveTotalEnemies()) nextWave();

        // ── HUD ────────────────────────────────────────────────────
        hud.update(player, wave, active);
    }

    // ── Actions ────────────────────────────────────────────────────
    private void handleActions(GestureDetector.GestureResult g, long now) {
        switch (g.gesture) {
            case FIST -> player.setShield(true);

            case ONE_FINGER -> {
                player.setShield(false);
                if (now - lastShootTime > SHOOT_CD) {
                    bullets.add(new Bullet(root, player.getX(), player.getY() - 20, Bullet.BulletType.NORMAL));
                    lastShootTime = now;
                    SoundManager.play("shoot");
                }
            }

            case TWO_FINGERS -> {
                player.setShield(false);
                if (now - lastSpecialTime > SPECIAL_CD && player.hasSpecial()) {
                    for (int i = -1; i <= 1; i++)
                        bullets.add(new Bullet(root, player.getX() + i * 22, player.getY() - 20, Bullet.BulletType.SPECIAL));
                    player.useSpecial();
                    lastSpecialTime = now;
                    particles.burst(player.getX(), player.getY(), Color.web("#ff00ff"), 20);
                    SoundManager.play("special");
                }
            }

            case THREE_FINGERS -> {
                player.setShield(false);
                if (now - lastSpecialTime > SPECIAL_CD * 2L && player.hasSpecial()) {
                    bullets.add(new Bullet(root, player.getX(), player.getY() - 20, Bullet.BulletType.BOMB));
                    player.useSpecial();
                    lastSpecialTime = now;
                    particles.burst(player.getX(), player.getY(), Color.web("#ff4400"), 30);
                    shake.trauma(0.4);
                    SoundManager.play("bomb");
                }
            }

            default -> player.setShield(false);
        }
    }

    // ── Spawning ───────────────────────────────────────────────────
    private void spawnEnemies(long now) {
        if (enemiesSpawned >= waveTotalEnemies()) return;
        double diffMult = difficulty == Difficulty.EASY ? 1.4 : difficulty == Difficulty.HARD ? 0.6 : 1.0;
        long interval = (long)(Math.max(350_000_000L, 1_100_000_000L - wave * 70_000_000L) * diffMult);
        if (now - lastSpawnTime < interval) return;

        lastSpawnTime = now;
        enemiesSpawned++;

        Enemy.EnemyType type;
        if (wave % 5 == 0 && enemiesSpawned == 1) {
            type = Enemy.EnemyType.BOSS;
        } else {
            int r = rng.nextInt(10);
            type = r < 4 ? Enemy.EnemyType.DRONE : r < 7 ? Enemy.EnemyType.TRACKER : Enemy.EnemyType.ZIGZAG;
        }

        double spawnX = 40 + rng.nextDouble() * (GAME_W - 80);
        Enemy e = new Enemy(root, spawnX, -40, type, wave);
        enemies.add(e);

        if (type == Enemy.EnemyType.BOSS) {
            currentBoss = e;
            bossBar = new BossHealthBar(root, GAME_W, "BOSS WAVE " + wave, e.getHealth());
            shake.trauma(0.3);
            hud.showWaveBanner("⚠ BOSS INCOMING");
        }
    }

    private int waveTotalEnemies() {
        return BASE_ENEMIES + wave * 2;
    }

    // ── Updates ────────────────────────────────────────────────────
    private void updateBullets() {
        Iterator<Bullet> it = bullets.iterator();
        while (it.hasNext()) { Bullet b = it.next(); b.update(); if (!b.isActive()) it.remove(); }
    }

    private void updateEnemies() {
        for (Enemy e : enemies) if (e.isActive()) e.update(player.getX(), player.getY());
        enemies.removeIf(e -> !e.isActive());
    }

    private void updatePowerUps() {
        Iterator<PowerUp> it = powerUps.iterator();
        while (it.hasNext()) {
            PowerUp p = it.next(); p.update();
            if (!p.isActive()) { it.remove(); continue; }
            double dx = p.getX() - player.getX(), dy = p.getY() - player.getY();
            if (Math.sqrt(dx*dx + dy*dy) < 35) {
                applyPowerUp(p); p.collect(); it.remove();
            }
        }
    }

    private void applyPowerUp(PowerUp p) {
        switch (p.getType()) {
            case HEALTH  -> player.restoreHealth();
            case SPECIAL -> player.addSpecialAmmo();
            case SCORE   -> player.addScore(100 * wave);
        }
        SoundManager.play("powerup");
        particles.burst(p.getX(), p.getY(), Color.GOLD, 15);
    }

    // ── Collisions ────────────────────────────────────────────────
    private void checkCollisions() {
        List<Enemy>  dead  = new ArrayList<>();
        List<Bullet> spent = new ArrayList<>();

        for (Bullet b : bullets) {
            if (!b.isActive()) continue;
            for (Enemy e : enemies) {
                if (!e.isActive()) continue;
                if (b.getNode().getBoundsInParent().intersects(e.getNode().getBoundsInParent())) {
                    int dmg = b.getType() == Bullet.BulletType.BOMB ? 5 : 1;
                    if (e.hit(dmg)) {
                        dead.add(e);
                        int pts = e.getPoints() * wave * combo.getMultiplier();
                        player.addScore(pts);
                        combo.registerKill();
                        particles.explode(e.getX(), e.getY(), e.getType() == Enemy.EnemyType.BOSS);
                        shake.trauma(e.getType() == Enemy.EnemyType.BOSS ? 0.6 : 0.15);
                        SoundManager.play("explode");
                        if (rng.nextInt(4) == 0) powerUps.add(new PowerUp(root, e.getX(), e.getY()));
                    }
                    if (b.getType() != Bullet.BulletType.BOMB) spent.add(b);
                    break;
                }
            }
        }

        dead.forEach(Enemy::deactivate);
        spent.forEach(Bullet::deactivate);
        enemies.removeIf(e -> !e.isActive());
        bullets.removeIf(b -> !b.isActive());

        // Enemy → player
        for (Enemy e : new ArrayList<>(enemies)) {
            if (!e.isActive()) continue;
            if (e.getNode().getBoundsInParent().intersects(player.getNode().getBoundsInParent())) {
                if (player.takeDamage()) { triggerGameOver(); return; }
                e.deactivate(); enemies.remove(e);
                shake.trauma(0.5);
                particles.burst(player.getX(), player.getY(), Color.RED, 12);
                SoundManager.play("hit");
            }
        }
    }

    // ── Wave / Game Over ───────────────────────────────────────────
    private void nextWave() {
        wave++;
        enemiesSpawned = 0;
        hud.showWaveBanner("WAVE " + wave);
        SoundManager.play("wave");
        // Bonus special ammo every 3 waves
        if (wave % 3 == 0) player.addSpecialAmmo();
    }

    private void triggerGameOver() {
        running = false;
        timer.stop();
        particles.explode(player.getX(), player.getY(), true);
        shake.trauma(1.0);
        player.remove();
        Platform.runLater(() -> {
            try { Thread.sleep(1400); } catch (InterruptedException ignored) {}
            Platform.runLater(onGameOver);
        });
    }

    // ── Background ────────────────────────────────────────────────
    private void setupBackground() {
        javafx.scene.shape.Rectangle bg = new javafx.scene.shape.Rectangle(GAME_W, GAME_H,
            new javafx.scene.paint.LinearGradient(0,0,0,1,true, javafx.scene.paint.CycleMethod.NO_CYCLE,
                new javafx.scene.paint.Stop(0, Color.web("#000010")),
                new javafx.scene.paint.Stop(1, Color.web("#000830"))));
        root.getChildren().add(bg);
        for (int i = 0; i < 130; i++) {
            double r = rng.nextDouble() * 1.5 + 0.3;
            javafx.scene.shape.Circle s = new javafx.scene.shape.Circle(
                rng.nextDouble() * GAME_W, rng.nextDouble() * GAME_H, r,
                Color.WHITE.deriveColor(0,1,1, rng.nextDouble()*0.7+0.3));
            stars.add(s); root.getChildren().add(s);
        }
    }

    private void scrollBackground() {
        for (javafx.scene.shape.Circle s : stars) {
            s.setCenterY(s.getCenterY() + 0.3 + s.getRadius() * 0.2);
            if (s.getCenterY() > GAME_H + 5) s.setCenterY(-5);
        }
    }

    public int getScore() { return player != null ? player.getScore() : 0; }
    public int getWave()  { return wave; }
}
