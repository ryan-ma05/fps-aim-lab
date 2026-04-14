import javafx.stage.Stage;

/**
 * Wires together the main scenes and controllers shown at startup.
 */
public class PaneOrganizer {

    /**
     * Creates the initial controller graph and shows the login scene.
     *
     * @param stage the primary stage that hosts the application scenes
     */
    public PaneOrganizer(Stage stage) {
        Login login = new Login();
        MenuController menuCtrl = new MenuController(stage);
        LoginController loginCtrl = new LoginController(stage, login, menuCtrl.getScene());
        menuCtrl.setLoginScene(loginCtrl.getScene());
        stage.setScene(loginCtrl.getScene());
    }
}
