import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * Builds and manages the login and account-creation screens.
 */
public class LoginController {

    private final Stage stage;
    private final Login login;
    private final Scene menuScene;
    private final Scene loginScene;

    /**
     * Creates the login controller and its initial scene.
     *
     * @param stage the application stage used for scene changes
     * @param login the authentication service
     * @param menuScene the menu scene shown after a successful login
     */
    public LoginController(Stage stage, Login login, Scene menuScene) {
        this.stage = stage;
        this.login = login;
        this.menuScene = menuScene;

        VBox pane = buildLoginScreen();
        this.loginScene = new Scene(pane, Constants.SCENE_WIDTH, Constants.SCENE_HEIGHT);
        this.loginScene.setFill(Color.web(UIStyles.DARK_BG));
    }

    /**
     * Returns the primary login scene managed by this controller.
     *
     * @return the login scene
     */
    public Scene getScene() {
        return loginScene;
    }

    /**
     * Builds the login form and wires its button handlers.
     *
     * @return the login screen root node
     */
    private VBox buildLoginScreen() {
        Label title = new Label("FPS PRACTICE");
        title.setFont(Font.font("Calibri", FontWeight.BOLD, 42));
        title.setTextFill(Color.WHITE);

        Label subtitle = new Label("Sign in to continue");
        subtitle.setFont(Font.font("Calibri", 14));
        subtitle.setTextFill(Color.web("#888888"));

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        UIStyles.styleField(usernameField);
        VBox.setMargin(usernameField, new Insets(20, 0, 0, 0));

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        UIStyles.styleField(passwordField);

        Button loginButton = new Button("Login");
        UIStyles.styleButton(loginButton, true);

        Button createAccountButton = new Button("Create Account");
        UIStyles.styleButton(createAccountButton, false);

        Label loginError = new Label();
        loginError.setFont(Font.font("Calibri", 13));
        loginError.setTextFill(Color.web("#e74c3c"));

        VBox pane = new VBox(15);
        pane.setAlignment(Pos.TOP_CENTER);
        pane.setStyle("-fx-background-color: " + UIStyles.DARK_BG + "; -fx-padding: 80 60 40 60;");
        pane.getChildren().addAll(title, subtitle, usernameField, passwordField,
                loginButton, createAccountButton, loginError);

        loginButton.setOnAction(event -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            Login.LoginResult result = login.checkLogin(username, password);
            if (result == Login.LoginResult.SUCCESS) {
                stage.setScene(menuScene);
            } else if (result == Login.LoginResult.DB_ERROR) {
                loginError.setText("Database error, please try again");
            } else {
                loginError.setText("Username or password is incorrect");
            }
        });

        createAccountButton.setOnAction(event -> showAccountMenu());

        return pane;
    }

    /**
     * Shows the account-creation screen and handles account submission.
     */
    private void showAccountMenu() {
        Label title = new Label("Create Account");
        title.setFont(Font.font("Calibri", FontWeight.BOLD, 36));
        title.setTextFill(Color.WHITE);

        Label subtitle = new Label("Choose a username and password");
        subtitle.setFont(Font.font("Calibri", 14));
        subtitle.setTextFill(Color.web("#888888"));

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        UIStyles.styleField(usernameField);
        VBox.setMargin(usernameField, new Insets(20, 0, 0, 0));

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        UIStyles.styleField(passwordField);

        PasswordField passwordFieldConfirm = new PasswordField();
        passwordFieldConfirm.setPromptText("Confirm Password");
        UIStyles.styleField(passwordFieldConfirm);

        Button submitButton = new Button("Create Account");
        UIStyles.styleButton(submitButton, true);

        Button goBack = new Button("Go Back");
        UIStyles.styleButton(goBack, false);

        Label status = new Label();
        status.setFont(Font.font("Calibri", 13));

        VBox pane = new VBox(15);
        pane.setAlignment(Pos.TOP_CENTER);
        pane.setStyle("-fx-background-color: " + UIStyles.DARK_BG + "; -fx-padding: 80 60 40 60;");
        pane.getChildren().addAll(title, subtitle, usernameField, passwordField,
                passwordFieldConfirm, submitButton, goBack, status);

        Scene accountScene = new Scene(pane, Constants.SCENE_WIDTH, Constants.SCENE_HEIGHT);
        accountScene.setFill(Color.web(UIStyles.DARK_BG));
        stage.setScene(accountScene);

        submitButton.setOnAction(event -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            String passwordConfirm = passwordFieldConfirm.getText();
            if (!password.equals(passwordConfirm)) {
                status.setTextFill(Color.web("#e74c3c"));
                status.setText("Passwords do not match");
            } else {
                Login.LoginResult result = login.createNewAccount(username, password);
                if (result == Login.LoginResult.SUCCESS) {
                    status.setTextFill(Color.web("#2ecc71"));
                    status.setText("Account created!");
                } else if (result == Login.LoginResult.DB_ERROR) {
                    status.setTextFill(Color.web("#e67e22"));
                    status.setText("Database error, please try again");
                } else {
                    status.setTextFill(Color.web("#e74c3c"));
                    status.setText("Username already taken");
                }
            }
        });

        goBack.setOnAction(event -> stage.setScene(loginScene));
    }
}
