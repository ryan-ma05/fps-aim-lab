import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Launches the JavaFX application and shows the initial window.
 */
public class App extends Application {
    /**
     * Builds the application UI and displays the primary stage.
     *
     * @param stage the primary JavaFX stage
     */
    @Override
    public void start(Stage stage) {
        new PaneOrganizer(stage);
        stage.setTitle("FPS Shooter Practice");
        stage.show();
    }

    /**
     * Starts the JavaFX application from the command line.
     *
     * @param argv command-line arguments passed to the application
     */
    public static void main(String[] argv) {
        launch(argv);
    }
}
