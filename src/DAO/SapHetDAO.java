package DAO;

import Database.DBConnection;
import java.sql.*;
import java.util.*;

public class SapHetDAO {
    // Lấy danh sách sách có số lượng tồn thấp (ngưỡng mặc định là 10)
    public List<Object[]> getDanhSachSapHet(int nguong) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT MaSach, TenSach, SoLuong FROM sach WHERE SoLuong < ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, nguong);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString("MaSach"),
                    rs.getString("TenSach"),
                    rs.getInt("SoLuong")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
}