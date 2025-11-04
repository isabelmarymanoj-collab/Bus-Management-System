package busmanagement;
import java.sql.*;

public class DBConnection {
    static Connection con = null;

    public static Connection getConnection() {
        try {
            if (con == null) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                con = DriverManager.getConnection("jdbc:mysql://localhost:3306/bus_management", "root", "isabel#123");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return con;
    }
}
