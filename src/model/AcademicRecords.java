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
            ps = con.prepareStatement("select * from score where student_id = ?");
            ps.setInt(1, sid);
            ResultSet rs = ps.executeQuery();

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

    public double getCGWA(int sid) {
        double cgwa = 0.0;
        Statement st;

        try {
            st = con.createStatement();
            ResultSet rs = st.executeQuery("select avg(average) from score where student_id = " + sid + "");
            if (rs.next()) {
                cgwa = rs.getDouble(1);
            }
        } catch (SQLException ex) {
            System.getLogger(AcademicRecords.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return cgwa;
    }
}
