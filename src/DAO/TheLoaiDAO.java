package DAO;

import Database.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TheLoaiDAO {
    public List<Object[]> getAllTheLoai() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT * FROM theloai";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{rs.getString("MaTL"), rs.getString("TenTL")});
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public List<Object[]> searchTheLoai(String ten) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT * FROM theloai WHERE TenTL LIKE ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + ten + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Object[]{rs.getString("MaTL"), rs.getString("TenTL")});
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public boolean themTheLoai(String ma, String ten) {
        String sql = "INSERT INTO theloai VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ma); ps.setString(2, ten);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { return false; }
    }

    public boolean suaTheLoai(String ma, String ten) {
        String sql = "UPDATE theloai SET TenTL=? WHERE MaTL=?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ten); ps.setString(2, ma);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { return false; }
    }

    public boolean xoaTheLoai(String ma) {
        String sql = "DELETE FROM theloai WHERE MaTL=?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ma);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { return false; }
    }
}