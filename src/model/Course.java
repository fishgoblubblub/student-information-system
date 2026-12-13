package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import storage.DBConnection;
import ui.Home;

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
            ResultSet rs = st.executeQuery("select max(id) from course");
            // rs.next() moves to the next row and returns true if one exists.
            // This query returns exactly one row, so the loop runs once.
            while (rs.next()) {
                // Read column number 1 (SQL columns start counting at 1, not 0) as an int.
                // If the table is empty, SQL returns NULL and getInt gives 0.
                id = rs.getInt(1);
            }
            // Catches any database error.
        } catch (SQLException ex) {
            System.getLogger(model.Course.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return id + 1;
    }

    // Checks whether a student with this ID exists in the "student" table.
    // If so, it also copies the ID into the Student ID box of the Course tab (Home.jTextField11).
    // If not, it shows a "Student ID does not exist" pop-up. Returns true when the student exists.
    public boolean getID(int id) {
        try {
            ps = con.prepareStatement("select * from student where id = ?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Home.jTextField11.setText(String.valueOf(rs.getInt(1)));
                return true;
            } else {
                JOptionPane.showMessageDialog(null, "Student ID does not exist");
            }
        } catch (SQLException ex) {
            System.getLogger(Course.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return false;
    }

    // Counts how many semesters of courses this student already has saved.
    // Shows a pop-up when the count reaches 8 (all semesters of the 4 years are done). Returns the count.
    public int countSemester(int id) {
        // Start at 0 so there is always a value to return, even if the query fails.
        int total = 0;
        try {
            // count(*) is an SQL function that counts the matching rows. "as 'total'" just names
            // that result column. "where student_id = ?" limits the count to this one student,
            // and the ? is filled in on the next line.
            ps = con.prepareStatement("select count(*) as 'total' from course where student_id = ?");
            // Puts the student ID into the ?
            ps.setInt(1, id);
            // Run the query. The result comes back in a ResultSet.
            ResultSet rs = ps.executeQuery();
            // count(*) always returns exactly one row, so this loop runs once.
            while (rs.next()) {
                // Read column 1 as an int.
                total = rs.getInt(1);
            }
            // 8 semesters = 4 years x 2 semesters, the most a student can have. This pop-up tells
            // the user why there is nothing left to add. (After this, the Courses tab leaves the
            // Year/Semester dropdown empty.)
            if (total == 8) {
                // null = the pop-up isn't attached to any particular window.
                JOptionPane.showMessageDialog(null, "This student has completed all courses");
            }
        } catch (SQLException ex) {
            System.getLogger(Course.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return total;
    }

    // Checks whether the student has already taken the semester or not
    // Returns true if this student already has a course record for that semester.
    public boolean hasTakenSemester(int sid, String semester) {
        try {
            // Looks for a row that matches BOTH the student ID and the semester (two ? blanks).
            ps = con.prepareStatement("select * from course where student_id = ? and semester = ?");
            ps.setInt(1, sid);
            ps.setString(2, semester);
            ResultSet rs = ps.executeQuery();
            // rs.next() is true when a matching row exists.
            if (rs.next()) {
                return true;
            }
        } catch (SQLException ex) {
            System.getLogger(Course.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return false;
    }

    // Checks whether the student has already taken the course or not
    // Parameter courseNo - the NAME of the column to look in ("course1" ... "course5").
    // Parameter course   - the course name to look for in that column.
    // Returns true if the student already has this course in that column.
    public boolean hasTakenCourse(int sid, String courseNo, String course) {
        // A "?" can only stand in for a value, not a column name, so the column name is joined into the
        // SQL text with "+" while the student ID and course are still filled in as ? blanks.
        // (The column name comes from the program's own code, never typed in by the user.)
        String sql = "select * from course where student_id = ? and " + courseNo + " = ?";
        try {
            ps = con.prepareStatement(sql);
            ps.setInt(1, sid);
            ps.setString(2, course);
            ResultSet rs = ps.executeQuery();
            // rs.next() is true when a matching row exists.
            if (rs.next()) {
                return true;
            }
        } catch (SQLException ex) {
            System.getLogger(Course.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return false;
    }

    // Same as hasTakenCourse above, but ignores the record with ID "excludeId".
    // Needed for Update, otherwise the record being edited would count as a duplicate of itself.
    public boolean hasTakenCourse(int sid, String courseNo, String course, int excludeId) {
        String sql = "select * from course where student_id = ? and " + courseNo + " = ? and id <> ?";
        try {
            ps = con.prepareStatement(sql);
            ps.setInt(1, sid);
            ps.setString(2, course);
            ps.setInt(3, excludeId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return true;
            }
        } catch (SQLException ex) {
            System.getLogger(Course.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return false;
    }

    // Changes the five courses of an existing course record. "id" says which record.
    // The student and semester stay the same.
    public void update(int id, String course1, String course2, String course3,
            String course4, String course5) {
        // "where id=?" limits the change to this one record.
        String sql = "update course set course1=?, course2=?, course3=?, course4=?, course5=? where id=?";
        try {
            ps = con.prepareStatement(sql);
            ps.setString(1, course1);
            ps.setString(2, course2);
            ps.setString(3, course3);
            ps.setString(4, course4);
            ps.setString(5, course5);
            ps.setInt(6, id);
            // executeUpdate() returns how many rows changed; more than 0 means it worked.
            if (ps.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "Courses updated successfully");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                null,
                "SQL Error: " + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
            System.getLogger(Course.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    // Inserts data into course table
    public void insert(int id, int sid, String semester, String course1, String course2,
            String course3, String course4, String course5) {

        // 8 blanks because the course table has 8 columns, in this order:
        // id, student_id, semester, course1, course2, course3, course4, course5.
        String sql = "insert into course values(?,?,?,?,?,?,?,?)";
        try {
            // Sends the SQL command to the database to be pre-compiled.
            ps = con.prepareStatement(sql);

            // Fills each ? by its position (1 = first). setInt is for numbers, setString is for text.
            ps.setInt(1, id);
            ps.setInt(2, sid);
            ps.setString(3, semester);
            ps.setString(4, course1);
            ps.setString(5, course2);
            ps.setString(6, course3);
            ps.setString(7, course4);
            ps.setString(8, course5);

            // executeUpdate() returns how many rows were added; more than 0 means it was saved.
            if (ps.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(null, "Course added successfully");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                null,
                "SQL Error: " + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
            System.getLogger(Course.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }

    // Retrieves all values from the database and loads  info into the on-screen table.
    // Parameter table       - the JTable to fill (jTable2 in Home.java)
    // Parameter searchValue - text to search for. Pass "" to get every student info
    public void getCourseValue(JTable table, String searchValue) {
        // "concat(id, name, email, phone)" Glues each student's id, name, email, and phone number together into 
        // one combined string so a single search box can check all four fields at once.
        // "like ?" checks whether it contains the search text. 
        // "order by id desc" sorts so the newest (highest ID) student is at the top.
        String sql = "select * from course where id like ? or student_id like ? order by id desc";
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
                row = new Object[8];
                // Retrieves the values from the database and places them into the array.
                row[0] = rs.getInt(1);      // ID
                row[1] = rs.getString(2);   // student ID
                row[2] = rs.getString(3);   // semester
                row[3] = rs.getString(4);   // course1
                row[4] = rs.getString(5);   // course2
                row[5] = rs.getString(6);   // course3
                row[6] = rs.getString(7);   // course4
                row[7] = rs.getString(8);   // course5
                // Adds the contents of the row array as a new row in the JTable.
                model.addRow(row);
            }
        } catch (SQLException ex) {
            System.getLogger(Course.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
}
