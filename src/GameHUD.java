import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.util.Duration;

/**
 * Renders the 2D HUD overlay used during gameplay and on the end screen.
 */
public class GameHUD {

    private final Pane pane = new Pane();
    private final Label scoreLabel;
    private final Label feedbackLabel;
    private Rectangle crosshairH;
    private Rectangle crosshairV;

    /**
     * Creates the HUD elements shown on top of the 3D scene.
     */
    public GameHUD() {
        scoreLabel = new Label("Score: 0");
        scoreLabel.setFont(Font.font("Calibri", 24));
        scoreLabel.setTextFill(Color.WHITE);
        scoreLabel.setLayoutX(10);
        scoreLabel.setLayoutY(10);

        feedbackLabel = new Label("");
        feedbackLabel.setFont(Font.font("Calibri", 20));
        feedbackLabel.setTextFill(Color.LIME);
        feedbackLabel.setLayoutX(10);
        feedbackLabel.setLayoutY(42);

        Label escHint = new Label("ESC — leave");
        escHint.setFont(Font.font("Calibri", 14));
        escHint.setTextFill(Color.color(1, 1, 1, 0.5));
        escHint.setLayoutX(10);
        escHint.setLayoutY(70);

        double cx = Constants.SCENE_WIDTH / 2.0;
        double cy = Constants.SCENE_HEIGHT / 2.0;
        crosshairH = new Rectangle(cx - 14, cy - 1.5, 28, 3);
        crosshairV = new Rectangle(cx - 1.5, cy - 14, 3, 28);
        crosshairH.setFill(Color.color(1, 1, 1, 0.85));
        crosshairV.setFill(Color.color(1, 1, 1, 0.85));

        pane.getChildren().addAll(scoreLabel, feedbackLabel, escHint, crosshairH, crosshairV);
        pane.setMouseTransparent(true);
    }

    /**
     * Returns the HUD root pane.
     *
     * @return the overlay pane
     */
    public Pane getPane() {
        return pane;
    }

    /**
     * Re-centers the crosshair when the gameplay view is resized.
     *
     * @param w the current scene width
     * @param h the current scene height
     */
    public void repositionCrosshair(double w, double h) {
        double cx = w / 2;
        double cy = h / 2;
        crosshairH.setX(cx - 14);
        crosshairH.setY(cy - 1.5);
        crosshairV.setX(cx - 1.5);
        crosshairV.setY(cy - 14);
    }

    /**
     * Updates the visible score and briefly shows the score delta.
     *
     * @param total the new total score
     * @param delta the most recent score change
     */
    public void updateScore(int total, int delta) {
        scoreLabel.setText("Score: " + total);
        String text = (delta > 0 ? "+" : "") + (delta * 100);
        Color col = delta > 0 ? Color.LIME : Color.color(1, 0.3, 0.3);
        feedbackLabel.setText(text);
        feedbackLabel.setTextFill(col);
        new Timeline(new KeyFrame(Duration.millis(500),
                e -> feedbackLabel.setText(""))).play();
    }

    /**
     * Replaces the active HUD with the final score screen and action buttons.
     *
     * @param score the final score to display
     * @param retry action that starts a new game
     * @param goBack action that returns to the previous scene
     */
    public void showEndScreen(int score, Runnable retry, Runnable goBack) {
        pane.setMouseTransparent(false);
        pane.getChildren().clear();

        // Use scene dimensions if available, otherwise fall back to defaults
        double w = pane.getWidth() > 0 ? pane.getWidth() : Constants.SCENE_WIDTH;
        double h = pane.getHeight() > 0 ? pane.getHeight() : Constants.SCENE_HEIGHT;

        Label finalScore = new Label("SCORE: " + score);
        finalScore.setFont(Font.font("Calibri", 50));
        finalScore.setTextFill(Color.WHITE);
        finalScore.setLayoutX(w / 2 - 120);
        finalScore.setLayoutY(h / 2 - 60);

        Button retryBtn = new Button("Go Again?");
        Button goBackBtn = new Button("Go Back");
        retryBtn .setLayoutX(w / 2 - 45); retryBtn .setLayoutY(h / 2 + 50);
        goBackBtn.setLayoutX(w / 2 - 35); goBackBtn.setLayoutY(h / 2 + 100);

        pane.getChildren().addAll(finalScore, retryBtn, goBackBtn);

        Timeline flash = new Timeline(
                new KeyFrame(Duration.seconds(0.5), e -> finalScore.setTextFill(Color.RED)),
                new KeyFrame(Duration.seconds(1.0), e -> finalScore.setTextFill(Color.WHITE))
        );
        flash.setCycleCount(Animation.INDEFINITE);
        flash.play();

        retryBtn .setOnAction(e -> retry.run());
        goBackBtn.setOnAction(e -> goBack.run());
    }
}
