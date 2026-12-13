package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import storage.DBConnection;
import ui.Home;

public class Grades {
    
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
            ResultSet rs = st.executeQuery("select max(id) from score");
            // rs.next() moves to the next row and returns true if one exists.
            // This query returns exactly one row, so the loop runs once.
            while (rs.next()) {
                // Read column number 1 (SQL columns start counting at 1, not 0) as an int.
                // If the table is empty, SQL returns NULL and getInt gives 0.
                id = rs.getInt(1);
            }
            // Catches any database error.
        } catch (SQLException ex) {
            System.getLogger(model.Grades.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return id + 1;
    }
    
    // Looks up the courses a student takes in a given semester (from the "course" table) and fills them into
    // the boxes of the Grades tab, so the user only has to type the scores or grades.
    // Returns true if the student/semester was found; otherwise shows a pop-up and returns false.
    public boolean getDetails(int sid, String sem) {
        try {
            // Looks for the course row that matches both the student ID and the semester (two ? blanks).
            ps = con.prepareStatement("select * from course where student_id = ? and semester = ?");
            ps.setInt(1, sid);
            ps.setString(2, sem);
            ResultSet rs = ps.executeQuery();
            // rs.next() is true when a matching row exists.
            if (rs.next()) {
                // The next lines copy the row's values into boxes on the Home window. This works because those
                // boxes are declared "public static" in Home, so they can be reached as Home.name.
                // Column 2 = student ID, column 3 = semester (the dropdown picks the matching item).
                Home.jTextField14.setText(rs.getString(2));
                Home.jComboBox4.setSelectedItem(rs.getString(3));
                // Here the columns are read by their name in the database instead of by number: course1 to course5.
                Home.jTextCourse1.setText(rs.getString("course1"));
                Home.jTextCourse2.setText(rs.getString("course2"));
                Home.jTextCourse3.setText(rs.getString("course3"));
                Home.jTextCourse4.setText(rs.getString("course4"));
                Home.jTextCourse5.setText(rs.getString("course5"));
                return true;
            } else {
                // Nothing matched: tell the user. null = the pop-up isn't attached to any particular window.
                JOptionPane.showMessageDialog(null, "Student ID or Semester does not exist");
            }
        } catch (SQLException ex) {
            System.getLogger(model.Grades.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return false;
    }
    
    // Checks if a student ID already exists.
    public boolean doesIDExist(int id) {
        try {
            // Asks for the score row with this ID (the ? is filled in on the next line).
            ps = con.prepareStatement("select * from score where id = ?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            // rs.next() is true when a matching row exists.
            if (rs.next()) {
                return true;
            }
        } catch (SQLException ex) {
            System.getLogger(StudentInfo.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return false;
    }
    
    // Checks whether the student id or semester exisats or not.
    // Returns true if this student already has a score record for that semester.
    public boolean doesSidSemesterExist(int sid, String sem) {
        try {
            // Looks for a row that matches both the student ID and the semester (two ? blanks).
            ps = con.prepareStatement("select * from score where student_id = ? and semester = ?");
            ps.setInt(1, sid);
            ps.setString(2, sem);
            ResultSet rs = ps.executeQuery();

            // rs.next() is true when a matching row exists.
            if (rs.next()) {
                return true;
            }
        } catch (SQLException ex) {
            System.getLogger(StudentInfo.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return false;
    }
    
    // Inserts grades into grades table
    public void insert(int id, int sid, String semester, String course1, String course2,
            String course3, String course4, String course5, double score1, double score2, 
            double score3, double score4, double score5, double average) {

        // 14 blanks because the score table has 14 columns, in this order:
        // id, student_id, semester, then each course name followed by its score (5 pairs), then the average.
        String sql = "insert into score values(?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try {
            // Sends the SQL command to the database to be pre-compiled.
            ps = con.prepareStatement(sql);
            
            // Fills each ? by its position (1 = first).
            ps.setInt(1, id);
            ps.setInt(2, sid);
            // Each course name is saved right before its score, matching the table's column order.
            ps.setString(3, semester);
            ps.setString(4, course1);
            ps.setDouble(5, score1);
            ps.setString(6, course2);
            ps.setDouble(7, score2);
            ps.setString(8, course3);
            ps.setDouble(9, score3);
            ps.setString(10, course4);
            ps.setDouble(11, score4);
            ps.setString(12, course5);
            ps.setDouble(13, score5);
            // The semester average (GWA) is the last column.
            ps.setDouble(14, average);
            
            // executeUpdate() returns how many rows were added; more than 0 means it was saved.
            if (ps.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "Grade added successfully");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                null,
                "SQL Error: " + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
            System.getLogger(Grades.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
    
    // Retrieves all values from the database and loads  info into the on-screen table.
    // Parameter table       - the JTable to fill (jTable2 in Home.java)
    // Parameter searchValue - text to search for. Pass "" to get every student info
    public void getGradesValue(JTable table, String searchValue) {
        // "like ?" checks whether it contains the search text. 
        // "order by id desc" sorts so the newest (highest ID) student is at the top.
        String sql = "select * from score where id like ? or student_id like ? order by id desc";
        try {
            // Sends the sql string to the database to be pre-compiled.
            ps = con.prepareStatement(sql);
            // % is a wildcard meaning "any characters". "%abc%" = any string that contains "abc".
            // With "" as the searchValue it becomes "%%", which matches everything.
            ps.setString(1, "%" + searchValue + "%");
            ps.setString(2, "%" + searchValue + "%");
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
            System.getLogger(Course.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
    
    // Updates Grades
    // Changes the five scores and the average of an existing score record. "id" says which record.
    public void update(int id, Double score1, double score2, double score3, double score4, double score5, double average) {
        // The SQL "update" command: "set" lists the columns to change and "where id=?" limits the change to
        // the one record with this ID. Without "where", EVERY record would be changed.
        String sql = "update score set score1=?,score2=?,score3=?,score4=?,score5=?,average=? where id=?";
        try {
            // Sends the SQL command to the database to be pre-compiled.
            ps = con.prepareStatement(sql);
            // Fills each ? by position, in the same order as the columns in the SQL text command above.
            ps.setDouble(1, score1);
            ps.setDouble(2, score2);
            ps.setDouble(3, score3);
            ps.setDouble(4, score4);
            ps.setDouble(5, score5);
            ps.setDouble(6, average);
            ps.setInt(7, id);
            // executeUpdate() returns how many rows were added; more than 0 means it was saved.
            if (ps.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "Grades updated successfully");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                null,
                "SQL Error: " + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
            System.getLogger(Grades.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
}