package model;
import storage.DBConnection;
import java.sql.*;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class StudentInfo {
    // Opens the database connection when a StudentInfo object is created.
    // Every method below uses "con" to send SQL commands.
    Connection con = DBConnection.getConnection();
    // A PreparedStatement is a pre-written SQL command with blanks (?) that will be filled in later.
    PreparedStatement ps;
    
    // Works out the ID for the NEXT new student: the biggest existing ID plus 1.
    // Returns that number as an int.
    public int getMax(){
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
            while (rs.next()){
               // Read column number 1 (SQL columns start counting at 1, not 0) as an int.
               // If the table is empty, SQL returns NULL and getInt gives 0.
               id = rs.getInt(1);
            }
        // Catches any database error.
        } catch (SQLException ex) {
            System.getLogger(StudentInfo.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return id + 1;
    }
    
    // Inserts data into the student table.
    // Saves one new student row. Every parameter is one column value.
    public void insert(int id, String sname, String date, String gender, String email,
            String phone, String father, String mother, String address1, String address2, String imagePath) {
        // The SQL command. Each ? is a placeholder filled in below. There are 11 because the
        // student table has 11 columns, and they must be in the table's column order.
        // Using "?" protects against an SQL injection, an attack where someone types
        // SQL code into a text box to damage the database.
        String sql = "insert into student values(?,?,?,?,?,?,?,?,?,?,?)";
        try {
            // Sends the SQL command to the database.
            ps = con.prepareStatement(sql);
            
            // setInt or setString is a PreparedStatement method that safely inserts a Java String 
            // into a specific ? placeholder in the SQL query before the query runs.
            // Fill each ? by its position (1 = the first ?). The set____ method must match
            // the column type: setInt for numbers, setString for text.
            ps.setInt(1, id);
            ps.setString(2, sname);
            ps.setString(3, date);
            ps.setString(4, gender);
            ps.setString(5, email);
            ps.setString(6, phone);
            ps.setString(7, father);
            ps.setString(8, mother);
            ps.setString(9, address1);
            ps.setString(10, address2);
            ps.setString(11, imagePath);

            // executeUpdate() runs INSERT/UPDATE/DELETE and returns how many rows were
            // changed. More than 0 means the row was saved.
            if (ps.executeUpdate() > 0) {
                // A message dialog window pops up saying "New Student added successfully".
                // null = the popup isn't attached to any particular window.
                JOptionPane.showMessageDialog(null, "New Student added successfully");
            }
        } catch (SQLException ex) {
            System.getLogger(StudentInfo.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
    
    // Checks if a student email address already exists
    // Returns true if some student already has this email, false if not.
    public boolean doesEmailExist(String email){
        try {
            // Sends an SQL command to the database asking for any row where the email column matches a placeholder (?).
            // "select *" = get all columns. "where email = ?" = only rows with this email.
            ps = con.prepareStatement("select * from student where email = ?");
            // Put the email into the ?.
            ps.setString(1, email);
            // Runs the search in the database and stores whatever matching rows it finds inside rs.
            // executeQuery() runs a SELECT and returns the matching rows.
            ResultSet rs = ps.executeQuery();
            
            // Checks if a match was found.
            // If a student with that email already exists in the table, rs.next() evaluates to true, 
            // and the method immediately stops and returns true.
            if(rs.next()){
                return true;
            }
        } catch (SQLException ex) {
            System.getLogger(StudentInfo.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        // No match found.
        return false;
    }
    
    // Checks if a student phone number already exists.
    // Returns true if some student already has this phone number, false if not.
    public boolean doesPhoneExist(String phone){
        try {
            ps = con.prepareStatement("select * from student where phone = ?");
            ps.setString(1, phone);
            ResultSet rs = ps.executeQuery();
            
            if(rs.next()){
                return true;
            }
        } catch (SQLException ex) {
            System.getLogger(StudentInfo.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return false;
    }
    
    // Checks if a student ID already exists.
    public boolean doesIDExist(int id){
        try {
            ps = con.prepareStatement("select * from student where id = ?");
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            
            if(rs.next()){
                return true;
            }
        } catch (SQLException ex) {
            System.getLogger(StudentInfo.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return false;
    }
    
    // Retrieves all values from the database and loads students into the on-screen table.
    // Parameter table       - the JTable to fill (jTable1 in Home.java)
    // Parameter searchValue - text to search for. Pass "" to get every student info
    public void getStudentValue(JTable table, String searchValue){
        // "concat(id, name, email, phone)" Glues each student's id, name, email, and phone number together into 
        // one combined string so a single search box can check all four fields at once.
        // "like ?" checks whether it contains the search text. 
        // "order by id desc" sorts so the newest (highest ID) student is at the top.
        String sql = "select * from student where concat(id, name,email,phone) like ? order by id desc";
        try {
            // Sends the sql string to the database to be pre-compiled.
            ps = con.prepareStatement(sql);
            // % is a wildcard meaning "any characters". "%abc%" = any string that contains "abc".
            // With "" as the searchValue it becomes "%%", which matches everything.
            ps.setString(1,"%"+searchValue+"%");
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
            while(rs.next()){
                row = new Object[11];
                // Retrieves the values from the database and places them into the array.
                row[0] = rs.getInt(1);      // student ID
                row[1] = rs.getString(2);   // name
                row[2] = rs.getString(3);   // date of birth
                row[3] = rs.getString(4);   // gender
                row[4] = rs.getString(5);   // email
                row[5] = rs.getString(6);   // phone
                row[6] = rs.getString(7);   // father's name
                row[7] = rs.getString(8);   // mother's name
                row[8] = rs.getString(9);   // address line 1
                row[9] = rs.getString(10);  // address line 2
                row[10] = rs.getString(11); // image file path
                // Adds the contents of the row array as a new row in the JTable.
                model.addRow(row);
            }
        } catch (SQLException ex) {
            System.getLogger(StudentInfo.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
    
    // Updates Student Value
    // Changes the details of an existing student. "id" says which student; the other parameters are the new values.
    public void update(int id, String sname, String date, String gender, String email,
            String phone, String father, String mother, String address1, String address2, String imagePath){
        // The SQL "update" command: "set" lists each column to change (name=?, email=?, ...) and
        // "where id=?" limits the change to the one student with this ID. Without "where", every student would change.
        // The ID is the last ?, so it is set last (11).
        String sql = "update student set name=?,date_of_birth=?,gender=?,email=?,phone=?,"
                + "father_name=?, mother_name=?,address1=?, address2=?,image_path=? where id=?";
        try {
            // Sends the SQL command to the database to be pre-compiled.
            ps = con.prepareStatement(sql);
            // Fills each ? by position, in the same order the columns appear in the SQL text above.
            ps.setString(1, sname);
            ps.setString(2, date);
            ps.setString(3, gender);
            ps.setString(4, email);
            ps.setString(5, phone);
            ps.setString(6, father);
            ps.setString(7, mother);
            ps.setString(8, address1);
            ps.setString(9, address2);
            ps.setString(10, imagePath);
            ps.setInt(11, id);
            
            // executeUpdate() returns how many rows were changed; more than 0 means the update worked.
            if(ps.executeUpdate()>0){
                JOptionPane.showMessageDialog(null, "Student data updated successfully");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "SQL Error: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
            System.getLogger(StudentInfo.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
    
    // Deletes student data
    public void delete(int id){
        int confirmDelete = JOptionPane.showConfirmDialog(null, "Student's courses and grades will also be deleted", "Student Delete", JOptionPane.OK_CANCEL_OPTION);
        // Only deletes if the user clicks the ok option
        if(confirmDelete == JOptionPane.OK_OPTION){
            try {
                // Prepares the SQL "delete" command that removes the one student with this ID (filled in on the next line).
                ps = con.prepareStatement("delete from student where id = ?");
                ps.setInt(1, id);
                // executeUpdate() returns how many rows were changed; more than 0 means the update worked.
                if(ps.executeUpdate()>0){
                    JOptionPane.showMessageDialog(null, "Student data deleted successfully");
                }
            } catch (SQLException ex) {
                System.getLogger(StudentInfo.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            }
        }
    }
}