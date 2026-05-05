package DAO;

import Database.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SachBanChayDAO {
    public List<Object[]> getTopSachBanChay(String condition, List<String> params) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT ct.MaSach, " +
                     "COALESCE(s.TenSach, 'Sách không tồn tại') as TenSach, " +
                     "SUM(ct.SoLuong) as TongSL, " +
                     "SUM(ct.ThanhTien) as DoanhThu " +
                     "FROM chitiethoadon ct " + 
                     "LEFT JOIN sach s ON TRIM(ct.MaSach) = TRIM(s.MaSach) " + 
                     "LEFT JOIN hoadon hd ON ct.MaHD = hd.MaHD " +
                     "WHERE " + condition + " " +
                     "GROUP BY ct.MaSach, s.TenSach " +
                     "ORDER BY TongSL DESC"; 
        
        try (Connection c = DBConnection.getConnection(); 
             PreparedStatement p = c.prepareStatement(sql)) {
            
            if (params != null && !params.isEmpty()) {
                for (int i = 0; i < params.size(); i++) {
                    p.setObject(i + 1, params.get(i));
                }
            }
            
            ResultSet r = p.executeQuery();
            while (r.next()) {
                list.add(new Object[]{
                    r.getString("MaSach"),
                    r.getString("TenSach"),
                    r.getInt("TongSL"),
                    r.getDouble("DoanhThu")
                });
            }
        } catch (Exception e) {
            System.err.println("Lỗi kết nối hoặc SQL: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }
}