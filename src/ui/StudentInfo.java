package ui;
import storage.DBConnection;
import java.sql.*;
import javax.swing.JOptionPane;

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
    
    //insert data into student table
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
}
