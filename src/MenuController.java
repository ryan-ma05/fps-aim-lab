import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Manages the main menu, settings screen, and custom game launcher.
 */
public class MenuController {

    private final Stage stage;
    private Scene loginScene;

    private double hSensitivity = 0.2;
    private double vSensitivity = 0.2;

    private final AtomicBoolean movingTargets = new AtomicBoolean(false);
    private final Scene menuScene;

    /**
     * Creates the main menu scene and its controls.
     *
     * @param stage the stage used to display menu-related scenes
     */
    public MenuController(Stage stage) {
        this.stage = stage;

        VBox pane = new VBox(Constants.BUTTON_SPACING);
        pane.setAlignment(Pos.TOP_CENTER);
        pane.setStyle("-fx-background-color: black;");
        buildLabels(pane);
        buildButtons(pane);

        this.menuScene = new Scene(pane, Constants.SCENE_WIDTH, Constants.SCENE_HEIGHT);
    }

    /**
     * Returns the main menu scene.
     *
     * @return the menu scene
     */
    public Scene getScene() {
        return menuScene;
    }

    /**
     * Stores the login scene so the logout button can navigate back to it.
     *
     * @param loginScene the login scene to restore on logout
     */
    public void setLoginScene(Scene loginScene) {
        this.loginScene = loginScene;
    }

    /**
     * Adds the main menu title and subtitle labels to the layout.
     *
     * @param pane the container that holds the menu content
     */
    private void buildLabels(VBox pane) {
        Label title = new Label("Welcome to FPS Practice!");
        title.setFont(Font.font("Calibri", Constants.TITLE_FONT_SIZE));
        title.setTextFill(Color.WHITE);

        Label difficulties = new Label("Select your difficulty:");
        difficulties.setFont(Font.font("Calibri", Constants.DIFFICULTY_FONT_SIZE));
        difficulties.setTextFill(Color.WHITESMOKE);

        pane.getChildren().addAll(title, difficulties);
    }

    /**
     * Creates the main menu buttons and connects their actions.
     *
     * @param pane the container that holds the menu content
     */
    private void buildButtons(VBox pane) {
        Button easyButton = new Button("Easy");
        Button mediumButton = new Button("Medium");
        Button hardButton = new Button("Hard");
        Button custom = new Button("Custom Mode");
        Button settings = new Button("Settings");
        Button logout = new Button("Logout");
        CheckBox movingBox = new CheckBox("Enable moving targets");
        movingBox.setStyle("-fx-text-fill: white;");

        pane.getChildren().addAll(easyButton, mediumButton, hardButton, custom, settings, logout, movingBox);

        movingBox.setOnAction(event -> movingTargets.set(movingBox.isSelected()));

        easyButton.setOnAction(event -> new Game(stage, menuScene, "easy", movingTargets, hSensitivity, vSensitivity));
        mediumButton.setOnAction(event -> new Game(stage, menuScene, "medium", movingTargets, hSensitivity, vSensitivity));
        hardButton.setOnAction(event -> new Game(stage, menuScene, "hard", movingTargets, hSensitivity, vSensitivity));
        custom.setOnAction(event -> openCustomGame());
        settings.setOnAction(event -> openSettings());
        logout.setOnAction(event -> {
            if (loginScene != null) stage.setScene(loginScene);
        });
    }

    /**
     * Opens the settings scene used to adjust mouse sensitivity.
     */
    private void openSettings() {
        Label title = new Label("Settings");
        title.setFont(Font.font("Calibri", FontWeight.BOLD, 36));
        title.setTextFill(Color.WHITE);

        Label subtitle = new Label("Adjust mouse sensitivity");
        subtitle.setFont(Font.font("Calibri", 14));
        subtitle.setTextFill(Color.web("#888888"));

        // Horizontal row
        Label hLabel = new Label("Horizontal");
        hLabel.setFont(Font.font("Calibri", 14));
        hLabel.setTextFill(Color.web("#cccccc"));
        hLabel.setMinWidth(100);

        Slider hSlider = new Slider(0.05, 1.0, hSensitivity);
        hSlider.setPrefWidth(180);
        hSlider.setShowTickMarks(false);

        Label hValue = new Label(String.format("%.2f", hSensitivity));
        hValue.setFont(Font.font("Calibri", 14));
        hValue.setTextFill(Color.web("#aaaaaa"));
        hValue.setMinWidth(36);

        hSlider.valueProperty().addListener((obs, old, val) -> {
            hSensitivity = val.doubleValue();
            hValue.setText(String.format("%.2f", hSensitivity));
        });

        HBox hRow = new HBox(12, hLabel, hSlider, hValue);
        hRow.setAlignment(Pos.CENTER_LEFT);
        hRow.setMaxWidth(340);

        // Vertical row
        Label vLabel = new Label("Vertical");
        vLabel.setFont(Font.font("Calibri", 14));
        vLabel.setTextFill(Color.web("#cccccc"));
        vLabel.setMinWidth(100);

        Slider vSlider = new Slider(0.05, 1.0, vSensitivity);
        vSlider.setPrefWidth(180);
        vSlider.setShowTickMarks(false);

        Label vValue = new Label(String.format("%.2f", vSensitivity));
        vValue.setFont(Font.font("Calibri", 14));
        vValue.setTextFill(Color.web("#aaaaaa"));
        vValue.setMinWidth(36);

        vSlider.valueProperty().addListener((obs, old, val) -> {
            vSensitivity = val.doubleValue();
            vValue.setText(String.format("%.2f", vSensitivity));
        });

        HBox vRow = new HBox(12, vLabel, vSlider, vValue);
        vRow.setAlignment(Pos.CENTER_LEFT);
        vRow.setMaxWidth(340);

        Button goBack = new Button("Back");
        UIStyles.styleButton(goBack, false);
        VBox.setMargin(goBack, new Insets(20, 0, 0, 0));

        VBox pane = new VBox(18);
        pane.setAlignment(Pos.TOP_CENTER);
        pane.setStyle("-fx-background-color: " + UIStyles.DARK_BG + "; -fx-padding: 80 60 40 60;");
        pane.getChildren().addAll(title, subtitle, hRow, vRow, goBack);

        Scene settingsScene = new Scene(pane, Constants.SCENE_WIDTH, Constants.SCENE_HEIGHT);
        settingsScene.setFill(Color.web(UIStyles.DARK_BG));
        stage.setScene(settingsScene);

        goBack.setOnAction(event -> stage.setScene(menuScene));
    }

    /**
     * Opens the custom game form for manual target settings.
     */
    private void openCustomGame() {
        VBox pane = new VBox(30);
        pane.setAlignment(Pos.TOP_CENTER);

        TextField customSize = new TextField();
        customSize.setPromptText("Enter target size");
        TextField customSpawnRate = new TextField();
        customSpawnRate.setPromptText("Enter spawn rate");
        TextField customDuration = new TextField();
        customDuration.setPromptText("Enter duration");

        Label error = new Label("");
        Button enter = new Button("Enter");
        Button goBack = new Button("Go Back");

        pane.getChildren().addAll(customSize, customSpawnRate, customDuration, enter, goBack, error);

        Scene customScene = new Scene(pane, Constants.SCENE_WIDTH, Constants.SCENE_HEIGHT);
        stage.setScene(customScene);

        enter.setOnAction(event -> {
            String size = customSize.getText().trim();
            String spawnRate = customSpawnRate.getText().trim();
            String duration = customDuration.getText().trim();
            if (size.isEmpty() || spawnRate.isEmpty() || duration.isEmpty()) {
                error.setText("Please enter integers into the fields.");
                return;
            }
            try {
                int targetSize = Integer.parseInt(size);
                Integer.parseInt(spawnRate); // validate
                Integer.parseInt(duration); // validate
                if (targetSize >= 0 && targetSize <= 800) {
                    String difficulty = size + "," + spawnRate + "," + duration;
                    new Game(stage, menuScene, difficulty, movingTargets, hSensitivity, vSensitivity);
                }
            } catch (NumberFormatException e) {
                error.setText("Please enter proper integers into the fields.");
            }
        });

        goBack.setOnAction(event -> stage.setScene(menuScene));
    }
}
