package model;

import java.sql.*;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import storage.DBConnection;

public class AcademicRecords {

    // Opens the database connection when a StudentInfo object is created.
    // Every method below uses "con" to send SQL commands.
    Connection con = DBConnection.getConnection();
    // A PreparedStatement is a pre-written SQL command with blanks (?) that will be filled in later.
    PreparedStatement ps;

    // Checks if a student ID already exists.
    public boolean doesIDExist(int sid) {
        try {
            // Prepares a query that finds every row in the "score" table (the grades table) for this student.
            // The ? is a blank that is filled in on the next line.
            ps = con.prepareStatement("select * from score where student_id = ?");
            // Puts the student ID into the first ? (positions start at 1).
            ps.setInt(1, sid);
            // Runs the query. The matching rows come back in a ResultSet.
            ResultSet rs = ps.executeQuery();

            // rs.next() moves to the first row and returns true if there is one,
            // meaning this student has at least one grade record.
            if (rs.next()) {
                return true;
            }
        } catch (SQLException ex) {
            System.getLogger(AcademicRecords.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return false;
    }

    // Retrieves all values from the database and loads  info into the on-screen table.
    public void getGradesValue(JTable table, int sid) {
        // "like ?" checks whether it contains the search text. 
        String sql = "select * from score where student_id = ?";
        try {
            // Sends the sql string to the database to be pre-compiled.
            ps = con.prepareStatement(sql);

            ps.setInt(1, sid);
            // Executes the search query sent earlier in the database.
            ResultSet rs = ps.executeQuery();
            // Grabs the JTable's underlying data manager (DefaultTableModel) so its rows can be modified.
            // A JTable only displays data visually; the model is what actually holds the rows and columns.
            // Casting it with (DefaultTableModel) unlocks the addRow() method used inside the while loop below
            // to push each student's Object[] array directly onto the screen.
            DefaultTableModel model = (DefaultTableModel) table.getModel(); // table.getModel() allows us to connect to jTable1 and modify it.
            // Declares a variable named row that will hold an array of Object items.
            Object[] row;
            // For every matching student returned in rs, it creates an Object array with 11 slots
            while (rs.next()) {
                row = new Object[14];
                // Retrieves the values from the database and places them into the array.
                row[0] = rs.getInt(1);
                row[1] = rs.getInt(2);
                row[2] = rs.getString(3);
                row[3] = rs.getString(4);
                row[4] = rs.getDouble(5);
                row[5] = rs.getString(6);
                row[6] = rs.getDouble(7);
                row[7] = rs.getString(8);
                row[8] = rs.getDouble(9);
                row[9] = rs.getString(10);
                row[10] = rs.getDouble(11);
                row[11] = rs.getString(12);
                row[12] = rs.getDouble(13);
                row[13] = rs.getDouble(14);

                // Adds the contents of the row array as a new row in the JTable.
                model.addRow(row);
            }
        } catch (SQLException ex) {
            System.getLogger(AcademicRecords.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    // Works out the student's CGWA (Cumulative General Weighted Average).
    // Returns 0.0 if the student has no grades or something goes wrong.
    public double getCGWA(int sid) {
        // Starts at 0.0 so there is a value to return even if the query finds nothing.
        double cgwa = 0.0;
        // A Statement runs plain SQL commands with no blanks to fill in.
        Statement st;

        try {
            // Creates the Statement object from the connection.
            st = con.createStatement();
            // "avg(average)" avg() is an SQL function that takes the average of the "average" column
            // "from score" from the score row
            // "where student_id = sid" -> only this student's semesters
            ResultSet rs = st.executeQuery("select avg(average) from score where student_id = "+sid+"");
            // rs.next() moves to the first row and returns true if there is one. avg() always
            // returns one row, so this is true even for a student with no scores.
            if (rs.next()) {
                // Read column 1 as a double (decimal number).
                // If the student has no scores, avg() returns NULL, and getDouble turns NULL
                // into 0.0, which is why the result is 0.0 in that case.
                cgwa = rs.getDouble(1);
            }
        } catch (SQLException ex) {
            System.getLogger(AcademicRecords.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return cgwa;
    }
}