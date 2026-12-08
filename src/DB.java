import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Connects my Java application to its MySQL database.
public class DB {

    // MySQL connection details
    private static final String HOST = "localhost";
    private static final String PORT = "3306";
    private static final String DATABASE = "healthfirst_pims";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "YOUR_PASSWORD";

    // connection address
    private static final String URL =
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Africa/Johannesburg";

    // Connect to MySQL
    public static Connection getConnection() throws SQLException {

        try {
            // Load the MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "MySQL JDBC driver not found. Make sure the MySQL Connector/J JAR is included.",
                    e
            );
        }

        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}