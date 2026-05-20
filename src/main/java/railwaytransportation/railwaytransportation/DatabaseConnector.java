package railwaytransportation.railwaytransportation;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnector { // приєднуємось до бд
    private static final String URL = "jdbc:postgresql://localhost:5432/RailwayTrasportation";
    private static final String USER = "postgres";
    private static final String PASSWORD = "ghjnjnbg";

    public static Connection createConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}