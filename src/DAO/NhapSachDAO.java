package DAO;

import Database.DBConnection;
import java.sql.*;
import java.util.*;

public class NhapSachDAO {
    public List<Object[]> getAllPhieuNhapFull() {
        List<Object[]> list = new ArrayList<>();
        // Sử dụng JOIN để lấy tên thay vì mã
        String sql = "SELECT pn.MaPN, s.TenSach, pn.SoLuongNhap, pn.NgayNhap " +
                     "FROM phieunhap pn JOIN sach s ON pn.MaSach = s.MaSach";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString("MaPN"), 
                    rs.getString("TenSach"), 
                    rs.getInt("SoLuongNhap"), 
                    rs.getDate("NgayNhap") // Trả về java.sql.Date
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public List<String[]> getDanhSachSach() {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT MaSach, TenSach FROM sach";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new String[]{rs.getString("MaSach"), rs.getString("TenSach")});
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public boolean themPhieuNhap(String maPN, String maSach, int sl, String ngay) {
        String sql = "INSERT INTO phieunhap (MaPN, MaSach, SoLuongNhap, NgayNhap) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection(); 
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maPN);
            ps.setString(2, maSach);
            ps.setInt(3, sl);
            ps.setString(4, ngay);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { 
            e.printStackTrace(); 
            return false; 
        }
    }
    
    public List<Object[]> searchPhieuNhap(String keyword) {
        List<Object[]> list = new ArrayList<>();
        // Tìm kiếm theo TenSach HOẶC NgayNhap
        String sql = "SELECT pn.MaPN, s.TenSach, pn.SoLuongNhap, pn.NgayNhap " +
                     "FROM phieunhap pn JOIN sach s ON pn.MaSach = s.MaSach " +
                     "WHERE s.TenSach LIKE ? OR pn.NgayNhap LIKE ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String query = "%" + keyword + "%";
            ps.setString(1, query);
            ps.setString(2, query);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getString("MaPN"), 
                        rs.getString("TenSach"), 
                        rs.getInt("SoLuongNhap"), 
                        rs.getDate("NgayNhap")
                    });
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
}