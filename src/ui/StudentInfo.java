package ui;
import storage.DBConnection;
import java.sql.*;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class StudentInfo {
    Connection con = DBConnection.getConnection();
    PreparedStatement ps;
    
    public int getMax(){
        int id = 0;
        Statement st;
        try {
            st = con.createStatement();
            ResultSet rs = st.executeQuery("select max(id) from student");
            while (rs.next()){
               id = rs.getInt(1);
            }
        } catch (SQLException ex) {
            System.getLogger(StudentInfo.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return id + 1;
    }
    
    // Inserts data into student table
    public void insert(int id, String sname, String date, String gender, String email,
            String phone, String father, String mother, String address1, String address2, String imagePath)
    {
       String sql = "insert into student values(?,?,?,?,?,?,?,?,?,?,?)";
        try {
            ps = con.prepareStatement(sql);
                    ps.setInt(1, id);
                    ps.setString(2,sname);
                    ps.setString(3,date);
                    ps.setString(4,gender);
                    ps.setString(5,email);
                    ps.setString(6,phone);
                    ps.setString(7,father);
                    ps.setString(8,mother);
                    ps.setString(9,address1);
                    ps.setString(10,address2);
                    ps.setString(11,imagePath);
                    
                    if(ps.executeUpdate()>0){
                        JOptionPane.showMessageDialog(null, "New Student added successfully");
                    }
                    } catch (SQLException ex) {
            System.getLogger(StudentInfo.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
    
    // Checks if a student email address already exists
    public boolean doesEmailExist(String email){
        try {
            ps = con.prepareStatement("select * from student where email = ?");
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            
            if(rs.next()){
                return true;
            }
        } catch (SQLException ex) {
            System.getLogger(StudentInfo.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        return false;
    }
    
    // Checks if a student phone number already exists
    public boolean doesPhoneExist(String phone){
        try {
            ps = con.prepareStatement("select * from student where email = ?");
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
    
    // Retrieves all values from the database
    public void getStudentValue(JTable table, String searchValue){
        String sql = "select * from student where concat(name,email,phone) like ? order by id desc";
        try {
            ps = con.prepareStatement(sql);
            ps.setString(1,"%"+searchValue+"%");
            ResultSet rs = ps.executeQuery();
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            Object[] row;
            while(rs.next()){
                row = new Object[11];
                row[0] = rs.getInt(1);
                row[1] = rs.getString(2);
                row[2] = rs.getString(3);
                row[3] = rs.getString(4);
                row[4] = rs.getString(5);
                row[5] = rs.getString(6);
                row[6] = rs.getString(7);
                row[7] = rs.getString(8);
                row[8] = rs.getString(9);
                row[9] = rs.getString(10);
                row[10] = rs.getString(11);
                model.addRow(row);
            }
        } catch (SQLException ex) {
            System.getLogger(StudentInfo.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
}
