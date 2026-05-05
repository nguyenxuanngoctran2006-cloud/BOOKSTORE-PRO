package DAO;

import Database.DBConnection;
import java.sql.*;
import java.util.*;

public class TonKhoDAO {
    // Lấy toàn bộ danh sách tồn kho hiện tại
    public List<Object[]> getTatCaTonKho() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT MaSach, TenSach, SoLuong, GiaNhap, (SoLuong * GiaNhap) as TongGiaTri FROM sach";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString("MaSach"),
                    rs.getString("TenSach"),
                    rs.getInt("SoLuong"),
                    rs.getDouble("GiaNhap"),
                    rs.getDouble("TongGiaTri")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // Lấy thống kê tổng quan
    public Map<String, Double> getThongKeTongQuan() {
        Map<String, Double> stats = new HashMap<>();
        String sql = "SELECT SUM(SoLuong) as TongSL, SUM(SoLuong * GiaNhap) as TongVon FROM sach";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                stats.put("TongSL", rs.getDouble("TongSL"));
                stats.put("TongVon", rs.getDouble("TongVon"));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return stats;
    }
}