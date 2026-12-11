package hotel.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Point d'accès JDBC centralisé vers la base MySQL/MariaDB {@code hotel_atlas}.
 * Paramètres lus depuis {@code db.properties} (si présent dans le classpath),
 * avec possibilité de surcharge par propriétés système ({@code hotel.db.*}).
 */
public final class Db {

    private static final String DEFAULT_URL =
            "jdbc:mysql://127.0.0.1:3306/hotel_atlas?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Driver JDBC MySQL introuvable (com.mysql.cj.jdbc.Driver).", e);
        }

        Properties props = new Properties();
        try (InputStream in = Db.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire db.properties.", e);
        }

        URL = System.getProperty("hotel.db.url", props.getProperty("db.url", DEFAULT_URL));
        USER = System.getProperty("hotel.db.user", props.getProperty("db.user", DEFAULT_USER));
        PASSWORD = System.getProperty("hotel.db.password", props.getProperty("db.password", DEFAULT_PASSWORD));
    }

    private Db() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
