package DAO;

import Database.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NXBDAO {
    public List<Object[]> getAllNXB() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT * FROM nhaxuatban"; 
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString("MaNXB"), 
                    rs.getString("TenNXB"), 
                    rs.getString("DiaChi"), 
                    rs.getString("SDT") 
                });
            }
        } catch (Exception e) { 
            e.printStackTrace(); 
        }
        return list;
    }

    public boolean themNXB(String ma, String ten, String dc, String dt) {
        String sql = "INSERT INTO nhaxuatban (MaNXB, TenNXB, DiaChi, SDT) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection(); 
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ma);
            ps.setString(2, ten);
            ps.setString(3, dc);
            ps.setString(4, dt);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { return false; }
    }

    public boolean suaNXB(String ma, String ten, String dc, String dt) {
        String sql = "UPDATE nhaxuatban SET TenNXB=?, DiaChi=?, SDT=? WHERE MaNXB=?";
        try (Connection con = DBConnection.getConnection(); 
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ten);
            ps.setString(2, dc);
            ps.setString(3, dt);
            ps.setString(4, ma);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { return false; }
    }

    public boolean xoaNXB(String ma) {
        String sql = "DELETE FROM nhaxuatban WHERE MaNXB=?";
        try (Connection con = DBConnection.getConnection(); 
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ma);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { return false; }
    }
    
    public List<Object[]> searchNXB(String keyword) {
        List<Object[]> list = new ArrayList<>();
        // Tìm kiếm khớp với Tên, Địa chỉ HOẶC Số điện thoại
        String sql = "SELECT * FROM nhaxuatban WHERE TenNXB LIKE ? OR DiaChi LIKE ? OR SDT LIKE ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String query = "%" + keyword + "%";
            ps.setString(1, query);
            ps.setString(2, query);
            ps.setString(3, query);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{
                        rs.getString("MaNXB"), 
                        rs.getString("TenNXB"), 
                        rs.getString("DiaChi"), 
                        rs.getString("SDT")
                    });
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
}