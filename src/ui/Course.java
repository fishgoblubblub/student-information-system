package ui;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import storage.DBConnection;

public class Course {
    // Opens the database connection when a StudentInfo object is created.
    // Every method below uses "con" to send SQL commands.
    Connection con = DBConnection.getConnection();
    // A PreparedStatement is a pre-written SQL command with blanks (?) that will be filled in later.
    PreparedStatement ps;

    // Works out the ID for the NEXT new student: the biggest existing ID plus 1.
    // Returns that number as an int.
    public int getMax() {
        // ID starts at 0. If the table is empty, getMax ends up returning 0 + 1 = 1.
        int id = 0;
        // A Statement runs plain SQL commands with no blanks to fill in.
        Statement st;
        try {
            // Creates the Statement object from the connection.
            st = con.createStatement();
            // Runs the query (formal request for information or data from a database, search engine, or system). 
            // max(id) is an SQL function that returns the largest value in the
            // "id" column of the student table. A ResultSet holds whatever rows the query returns.
            ResultSet rs = st.executeQuery("select max(id) from student");
            // rs.next() moves to the next row and returns true if one exists.
            // This query returns exactly one row, so the loop runs once.
            while (rs.next()) {
                // Read column number 1 (SQL columns start counting at 1, not 0) as an int.
                // If the table is empty, SQL returns NULL and getInt gives 0.
                id = rs.getInt(1);
            }
            // Catches any database error.
        } catch (SQLException ex) {
            System.getLogger(ui.StudentInfo.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return id + 1;
    }

}
