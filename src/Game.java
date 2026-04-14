import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Sphere;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.awt.Robot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Coordinates gameplay, including scene setup, mouse look, spawning, and scoring.
 */
public class Game {

    private static final double NEAR_DIST = 150; // minimum target spawn depth
    private static final double YAW_LIMIT = 90.0; // ±90° → 180° total horizontal
    private static final double PITCH_LIMIT = 22.5; // ±22.5° → 45° total vertical
    private static final int MAX_TARGETS = 10;

    private final Stage stage;
    private final Scene previousScene;
    private final String difficulty;
    private final boolean movingTargets;
    private final double hSensitivity;
    private final double vSensitivity;

    // 3D components
    private final GameScene gs = new GameScene();
    private final Rotate yawRotate;
    private final Rotate pitchRotate;
    private double yaw = 0;
    private double pitch = 0;

    private final GameHUD hud = new GameHUD();

    // Game State
    private int score = 0;
    private int targetsSpawned = 0;
    private int activeCount = 0;
    private boolean gameOver = false;

    private final List<Sphere> activeTargets = new ArrayList<>();
    private final Map<Sphere, Timeline> moveTimelines = new HashMap<>();
    private final Random random = new Random();

    // Difficulty Settings
    private double targetRadius;
    private double spawnInterval;
    private double targetDuration;

    private Scene gameScene;
    private StackPane root;

    private Timeline spawnLoop;

    private Robot robot;
    private boolean skipMouse = false;

    /**
     * Creates a game session using the selected difficulty and control settings.
     *
     * @param stage the application stage used to display the game scene
     * @param previousScene the scene to return to when leaving the game
     * @param difficulty the selected difficulty key or custom settings string
     * @param movingTargets whether spawned targets should move
     * @param hSensitivity horizontal mouse sensitivity
     * @param vSensitivity vertical mouse sensitivity
     */
    public Game(Stage stage, Scene previousScene, String difficulty,
                AtomicBoolean movingTargets, double hSensitivity, double vSensitivity) {
        this.stage = stage;
        this.previousScene = previousScene;
        this.difficulty = difficulty;
        this.movingTargets = movingTargets.get();
        this.hSensitivity = hSensitivity;
        this.vSensitivity = vSensitivity;

        this.yawRotate = gs.getYawRotate();
        this.pitchRotate = gs.getPitchRotate();

        parseDifficulty(difficulty);
        buildScene();
    }

    /**
     * Converts the chosen difficulty into gameplay settings.
     *
     * @param diff the selected difficulty key or custom settings string
     */
    private void parseDifficulty(String diff) {
        switch (diff) {
            case "easy":
                targetRadius = 40; spawnInterval = Constants.SPAWN_RATE_EASY; targetDuration = Constants.DURATION_EASY; break;
            case "medium":
                targetRadius = 25; spawnInterval = Constants.SPAWN_RATE_MEDIUM; targetDuration = Constants.DURATION_MEDIUM; break;
            case "hard":
                targetRadius = 15; spawnInterval = Constants.SPAWN_RATE_HARD; targetDuration = Constants.DURATION_HARD; break;
            default:
                String[] p = diff.split(",");
                targetRadius = Math.max(5, Math.min(200, Integer.parseInt(p[0])));
                spawnInterval = Integer.parseInt(p[1]);
                targetDuration = Integer.parseInt(p[2]);
        }
    }

    /**
     * Builds the game scene, event handlers, and spawn loop.
     */
    private void buildScene() {
        root = new StackPane(gs.getSubScene(), hud.getPane());
        gameScene = new Scene(root, Constants.SCENE_WIDTH, Constants.SCENE_HEIGHT);
        gameScene.setFill(Color.BLACK);
        gameScene.setCursor(Cursor.NONE);

        // Dynamic resizing: SubScene tracks root StackPane
        root.widthProperty() .addListener((o, old, val) -> {
            gs.getSubScene().setWidth(val.doubleValue());
            hud.repositionCrosshair(val.doubleValue(), root.getHeight());
        });
        root.heightProperty().addListener((o, old, val) -> {
            gs.getSubScene().setHeight(val.doubleValue());
            hud.repositionCrosshair(root.getWidth(), val.doubleValue());
        });

        setupMouseControls();

        // Click on a sphere = hit; clicking a wall does nothing
        gs.getSubScene().setOnMouseClicked(event -> {
            if (gameOver || event.getButton() != MouseButton.PRIMARY) return;
            Node picked = event.getPickResult().getIntersectedNode();
            if (picked instanceof Sphere && activeTargets.contains(picked)) {
                onHit((Sphere) picked);
            }
        });

        // ESC: exit mid-game, restoring mouse control
        gameScene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE && !gameOver) {
                cleanup();
                gameScene.setCursor(Cursor.DEFAULT);
                stage.setScene(previousScene);
            }
        });

        spawnLoop = new Timeline(
                new KeyFrame(Duration.millis(spawnInterval), e -> spawnTarget()));
        spawnLoop.setCycleCount(MAX_TARGETS);
        spawnLoop.play();

        stage.setScene(gameScene);
    }

    /**
     * Configures mouse look and recenters the cursor after each movement.
     */
    private void setupMouseControls() {
        try { robot = new Robot(); } catch (Exception e) {
            System.err.println("Failed to create Robot for mouse-lock: " + e.getMessage());
        }

        javafx.event.EventHandler<MouseEvent> look = event -> {
            if (skipMouse) { skipMouse = false; return; }
            if (gameOver) return;

            double dx = event.getScreenX() - getCenterX();
            double dy = event.getScreenY() - getCenterY();

            yaw = Math.max(-YAW_LIMIT, Math.min(YAW_LIMIT, yaw + dx * hSensitivity));
            pitch = Math.max(-PITCH_LIMIT, Math.min(PITCH_LIMIT, pitch - dy * vSensitivity));

            yawRotate .setAngle(yaw);
            pitchRotate.setAngle(pitch);

            if (robot != null) {
                skipMouse = true;
                robot.mouseMove((int) getCenterX(), (int) getCenterY());
            }
        };

        gameScene.addEventFilter(MouseEvent.MOUSE_MOVED, look);
        gameScene.addEventFilter(MouseEvent.MOUSE_DRAGGED, look);
    }

    /**
     * Computes the current screen-space x coordinate of the view center.
     *
     * @return the x coordinate used for cursor recentering
     */
    private double getCenterX() {
        javafx.geometry.Point2D p = root.localToScreen(root.getWidth() / 2, root.getHeight() / 2);
        return p != null ? p.getX() : stage.getX() + stage.getWidth() / 2;
    }

    /**
     * Computes the current screen-space y coordinate of the view center.
     *
     * @return the y coordinate used for cursor recentering
     */
    private double getCenterY() {
        javafx.geometry.Point2D p = root.localToScreen(root.getWidth() / 2, root.getHeight() / 2);
        return p != null ? p.getY() : stage.getY() + stage.getHeight() / 2;
    }

    /**
     * Spawns a target in the visible play space and schedules its lifetime.
     */
    private void spawnTarget() {
        if (gameOver) return;
        targetsSpawned++;
        activeCount++;

        double margin = targetRadius + 20;
        double z = randBetween(NEAR_DIST, GameScene.ROOM_D - margin);
        double yMax = Math.min(GameScene.ROOM_H / 2 - margin,
                                 z * Math.tan(Math.toRadians(PITCH_LIMIT)));
        double x = randBetween(-GameScene.ROOM_W / 2 + margin, GameScene.ROOM_W / 2 - margin);
        double y = randBetween(-yMax, yMax);

        PhongMaterial mat = new PhongMaterial(Color.color(0.9, 0.1, 0.1));
        mat.setSpecularColor(Color.color(1.0, 0.6, 0.6));
        mat.setSpecularPower(32);

        Sphere target = new Sphere(targetRadius);
        target.setMaterial(mat);
        target.setTranslateX(x);
        target.setTranslateY(y);
        target.setTranslateZ(z);

        activeTargets.add(target);
        gs.getWorld().getChildren().add(target);

        if (movingTargets) {
            double xMin = -GameScene.ROOM_W / 2 + margin;
            double xMax = GameScene.ROOM_W / 2 - margin;
            double[] dir = {random.nextBoolean() ? 1.0 : -1.0};

            Timeline move = new Timeline(new KeyFrame(Duration.millis(16), e -> {
                double next = target.getTranslateX() + dir[0] * 3.0;
                if (next > xMax || next < xMin) dir[0] *= -1;
                target.setTranslateX(next);
            }));
            move.setCycleCount(Timeline.INDEFINITE);
            move.play();
            moveTimelines.put(target, move);
        }

        new Timeline(new KeyFrame(Duration.millis(targetDuration), e -> {
            if (activeTargets.contains(target)) {
                updateScore(-1);
                removeTarget(target);
            }
        })).play();
    }

    /**
     * Generates a random value between the supplied bounds.
     *
     * @param min the inclusive lower bound
     * @param max the exclusive upper bound
     * @return a random double between {@code min} and {@code max}
     */
    private double randBetween(double min, double max) {
        return min + random.nextDouble() * (max - min);
    }

    /**
     * Handles a successful click on a target.
     *
     * @param target the target that was hit
     */
    private void onHit(Sphere target) {
        updateScore(1);
        removeTarget(target);
    }

    /**
     * Updates the running score and refreshes the HUD.
     *
     * @param sign the sign of the score change, where 1 adds and -1 subtracts
     */
    private void updateScore(int sign) {
        score += sign * 100;
        hud.updateScore(score, sign);
    }

    /**
     * Removes a target from the scene and checks whether the round is finished.
     *
     * @param target the target to remove
     */
    private void removeTarget(Sphere target) {
        Timeline move = moveTimelines.remove(target);
        if (move != null) move.stop();
        activeTargets.remove(target);
        gs.getWorld().getChildren().remove(target);
        activeCount--;
        if (targetsSpawned >= MAX_TARGETS && activeCount <= 0) endGame();
    }

    /**
     * Stops gameplay loops and removes active targets from the scene.
     */
    private void cleanup() {
        gameOver = true;
        if (spawnLoop != null) spawnLoop.stop();
        for (Timeline t : moveTimelines.values()) t.stop();
        moveTimelines.clear();
        activeTargets.clear();
        gs.getWorld().getChildren().removeIf(n -> n instanceof Sphere);
    }

    /**
     * Finishes the round and shows the final score overlay.
     */
    private void endGame() {
        if (gameOver) return;
        cleanup();
        gameScene.setCursor(Cursor.DEFAULT);
        hud.showEndScreen(
                score,
                () -> new Game(stage, previousScene, difficulty,
                               new AtomicBoolean(movingTargets), hSensitivity, vSensitivity),
                () -> stage.setScene(previousScene)
        );
    }
}
