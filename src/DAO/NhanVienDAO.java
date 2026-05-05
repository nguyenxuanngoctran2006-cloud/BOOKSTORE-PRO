package DAO;

import Database.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NhanVienDAO {

    public List<Object[]> getAllNhanVien() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT * FROM nhanvien";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString("MaNV"), 
                    rs.getString("TenNV"), 
                    rs.getString("SDT"), 
                    rs.getString("ChucVu"),
                    rs.getDouble("Luong")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // THÊM: Tự động tạo tài khoản (Transaction)
    public boolean themNV(String ma, String ten, String sdt, String cv, double luong) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false); 

            // 1. Thêm nhân viên
            String sqlNV = "INSERT INTO nhanvien (MaNV, TenNV, SDT, ChucVu, Luong) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement psNV = con.prepareStatement(sqlNV);
            psNV.setString(1, ma);
            psNV.setString(2, ten);
            psNV.setString(3, sdt);
            psNV.setString(4, cv);
            psNV.setDouble(5, luong);
            psNV.executeUpdate();

            // 2. Tạo tài khoản 
            String sqlTK = "INSERT INTO taikhoan (TenDangNhap, MatKhau, MaNV) VALUES (?, ?, ?)";
            PreparedStatement psTK = con.prepareStatement(sqlTK);
            psTK.setString(1, ma); 
            psTK.setString(2, "123456");
            psTK.setString(3, ma);
            psTK.executeUpdate();

            con.commit();
            return true;
        } catch (Exception e) {
            if (con != null) try { con.rollback(); } catch (SQLException ex) {}
            e.printStackTrace();
            return false;
        }
    }

    public boolean suaNV(String ma, String ten, String dt, String cv, double luong) {
        String sql = "UPDATE nhanvien SET TenNV=?, SDT=?, ChucVu=?, Luong=? WHERE MaNV=?";
        try (Connection con = DBConnection.getConnection(); 
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ten);
            ps.setString(2, dt);
            ps.setString(3, cv);
            ps.setDouble(4, luong);
            ps.setString(5, ma);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { return false; }
    }

    // XÓA: Xóa tài khoản trước, nhân viên sau
    public boolean xoaNV(String ma) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            String sqlTK = "DELETE FROM taikhoan WHERE MaNV = ?";
            PreparedStatement psTK = con.prepareStatement(sqlTK);
            psTK.setString(1, ma);
            psTK.executeUpdate();

            String sqlNV = "DELETE FROM nhanvien WHERE MaNV = ?";
            PreparedStatement psNV = con.prepareStatement(sqlNV);
            psNV.setString(1, ma);
            psNV.executeUpdate();

            con.commit();
            return true;
        } catch (Exception e) {
            if (con != null) try { con.rollback(); } catch (SQLException ex) {}
            return false;
        }
    }

    public List<Object[]> searchNhanVien(String keyword) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT * FROM nhanvien WHERE TenNV LIKE ? OR SDT LIKE ? OR ChucVu LIKE ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String query = "%" + keyword + "%";
            ps.setString(1, query);
            ps.setString(2, query);
            ps.setString(3, query);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString("MaNV"), rs.getString("TenNV"), 
                    rs.getString("SDT"), rs.getString("ChucVu"), rs.getDouble("Luong")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
}