import javafx.scene.control.Button;
import javafx.scene.control.TextInputControl;

/**
 * Centralizes reusable JavaFX style strings and helper methods.
 */
public class UIStyles {

    public static final String DARK_BG = "#0d0d0d";
    public static final String ACCENT = "#c0392b";

    public static final String FIELD_STYLE =
            "-fx-background-color: #1a1a1a;" +
            "-fx-text-fill: white;" +
            "-fx-prompt-text-fill: #666666;" +
            "-fx-border-color: #3a3a3a;" +
            "-fx-border-radius: 4;" +
            "-fx-background-radius: 4;" +
            "-fx-padding: 10 12;" +
            "-fx-font-size: 14px;";

    public static final String PRIMARY_BTN =
            "-fx-background-color: " + ACCENT + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 4;" +
            "-fx-padding: 10 0;" +
            "-fx-cursor: hand;";

    public static final String GHOST_BTN =
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #aaaaaa;" +
            "-fx-font-size: 13px;" +
            "-fx-border-color: #444444;" +
            "-fx-border-radius: 4;" +
            "-fx-background-radius: 4;" +
            "-fx-padding: 8 0;" +
            "-fx-cursor: hand;";

    /**
     * Applies the shared text field styling to an input control.
     *
     * @param f the input control to style
     */
    public static void styleField(TextInputControl f) {
        f.setMaxWidth(280);
        f.setStyle(FIELD_STYLE);
    }

    /**
     * Applies one of the shared button styles to a button.
     *
     * @param b the button to style
     * @param primary whether to apply the primary button style
     */
    public static void styleButton(Button b, boolean primary) {
        b.setMaxWidth(280);
        b.setStyle(primary ? PRIMARY_BTN : GHOST_BTN);
    }
}
