package storage;
import java.sql.Connection;
import java.sql.DriverManager;

// Gives the rest of the program a connection to the MySQL database
public class DBConnection {
    
    private static final String username = "root";
    private static final String password = "password";
    private static final String dataConn = "jdbc:mysql://localhost:3306/student_info_system";
    
    // Holds the connection. It starts as null, which means "no connection yet"
    private static Connection con = null;
    
    // Opens a connection to the database and returns it
    public static Connection getConnection(){
        try {
            // Loads the MySQL JDBC driver class into memory
            Class.forName("com.mysql.cj.jdbc.Driver");
            // Connects to MySQL using the address, user name, and password above
            con = DriverManager.getConnection(dataConn, username, password);
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
        }
        // Returns the connection. If connecting failed, this is still null, and any code that
        // later uses it will throw a NullPointerException
        return con;
    }
}
