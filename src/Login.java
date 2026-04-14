import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Handles account creation and login validation against the backing database.
 */
public class Login {

    /**
     * Represents the possible outcomes of an authentication request.
     */
    public enum LoginResult {
        SUCCESS,
        INVALID_CREDENTIALS,
        DB_ERROR
    }

    private static final String DB_URL;
    private static final String DB_USER;
    private static final String DB_PASSWORD;

    static {
        Properties props = new Properties();
        try (InputStream in = Login.class.getResourceAsStream("/db.properties")) {
            props.load(in);
        } catch (Exception e) {
            System.err.println("Failed to load db.properties: " + e.getMessage());
        }
        DB_URL = props.getProperty("db.url", "");
        DB_USER = props.getProperty("db.user", "");
        DB_PASSWORD = props.getProperty("db.password", "");
    }

    /**
     * Creates a login service instance.
     */
    public Login() {}

    /**
     * Checks whether the supplied credentials match an existing user.
     *
     * @param username the username to validate
     * @param password the plain-text password to hash and compare
     * @return the authentication result for the login attempt
     */
    public LoginResult checkLogin(String username, String password) {
        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String query = "SELECT * FROM users WHERE username = ? AND password = ?";
            PreparedStatement statement = connection.prepareStatement(query);
            statement.setString(1, username);
            statement.setString(2, hashPassword(password));
            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return LoginResult.SUCCESS;
            } else {
                return LoginResult.INVALID_CREDENTIALS;
            }
        } catch (SQLException e) {
            System.err.println("DB error during login: " + e.getMessage());
            return LoginResult.DB_ERROR;
        }
    }

    /**
     * Creates a new account when the requested username is not already taken.
     *
     * @param username the username to create
     * @param password the plain-text password to hash before storing
     * @return the result of the account creation attempt
     */
    public LoginResult createNewAccount(String username, String password) {
        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String checkQuery = "SELECT * FROM users WHERE username = ?";
            PreparedStatement checkStmt = connection.prepareStatement(checkQuery);
            checkStmt.setString(1, username);
            ResultSet checkResult = checkStmt.executeQuery();
            if (!checkResult.next()) {
                String insertQuery = "INSERT INTO users (username, password) VALUES (?, ?)";
                PreparedStatement insertStmt = connection.prepareStatement(insertQuery);
                insertStmt.setString(1, username);
                insertStmt.setString(2, hashPassword(password));
                insertStmt.executeUpdate();
                return LoginResult.SUCCESS;
            } else {
                return LoginResult.INVALID_CREDENTIALS;
            }
        } catch (SQLException e) {
            System.err.println("DB error during account creation: " + e.getMessage());
            return LoginResult.DB_ERROR;
        }
    }

    /**
     * Hashes a password using SHA-256 before it is compared or stored.
     *
     * @param password the plain-text password to hash
     * @return the hexadecimal SHA-256 digest
     */
    private static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 unavailable", e);
        }
    }
}
