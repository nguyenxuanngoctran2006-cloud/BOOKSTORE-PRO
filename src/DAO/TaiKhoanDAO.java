package DAO;
import Database.DBConnection;
import java.sql.*;

public class TaiKhoanDAO {
	public String[] dangNhapHieuQua(String user, String pass) {
	    String sql = "SELECT tk.MaNV, nv.ChucVu FROM taikhoan tk " +
	                 "JOIN nhanvien nv ON tk.MaNV = nv.MaNV " +
	                 "WHERE tk.TenDangNhap = ? AND tk.MatKhau = ?";
	    try (Connection con = Database.DBConnection.getConnection();
	         PreparedStatement ps = con.prepareStatement(sql)) {
	        ps.setString(1, user);
	        ps.setString(2, pass);
	        ResultSet rs = ps.executeQuery();
	        if (rs.next()) {
	            return new String[]{rs.getString("MaNV"), rs.getString("ChucVu")};
	        }
	    } catch (Exception e) { e.printStackTrace(); }
	    return null; 
	}
}