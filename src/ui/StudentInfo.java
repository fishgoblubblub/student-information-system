package ui;
import storage.DBConnection;
import java.sql.*;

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
                    } catch (SQLException ex) {
            System.getLogger(StudentInfo.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
    }
}
