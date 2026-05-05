package DAO;

import Database.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KhachHangDAO {
    public List<Object[]> getAllKhachHang() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT * FROM khachhang";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString("MaKH"), 
                    rs.getString("TenKH"), 
                    rs.getString("SDT"), 
                    rs.getString("DiaChi")
                });
            }
        } catch (Exception e) { 
            e.printStackTrace(); 
        }
        return list;
    }

    public boolean themKH(String ma, String ten, String dt, String dc) {
        String sql = "INSERT INTO khachhang (MaKH, TenKH, SDT, DiaChi) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection(); 
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ma);
            ps.setString(2, ten);
            ps.setString(3, dt);
            ps.setString(4, dc);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { return false; }
    }

    public boolean suaKH(String ma, String ten, String dt, String dc) {
        String sql = "UPDATE khachhang SET TenKH=?, SDT=?, DiaChi=? WHERE MaKH=?";
        try (Connection con = DBConnection.getConnection(); 
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ten);
            ps.setString(2, dt);
            ps.setString(3, dc);
            ps.setString(4, ma);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { return false; }
    }

    public boolean xoaKH(String ma) {
        String sql = "DELETE FROM khachhang WHERE MaKH=?";
        try (Connection con = DBConnection.getConnection(); 
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ma);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { return false; }
    }
    
    public List<Object[]> searchKhachHang(String keyword) {
        List<Object[]> list = new ArrayList<>();
        // Tìm kiếm khớp với Tên, Số điện thoại HOẶC Địa chỉ
        String sql = "SELECT * FROM khachhang WHERE TenKH LIKE ? OR SDT LIKE ? OR DiaChi LIKE ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String query = "%" + keyword + "%";
            ps.setString(1, query);
            ps.setString(2, query);
            ps.setString(3, query);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getString("MaKH"), 
                        rs.getString("TenKH"), 
                        rs.getString("SDT"), 
                        rs.getString("DiaChi")
                    });
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
}