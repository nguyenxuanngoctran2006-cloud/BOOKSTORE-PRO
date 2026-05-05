package DAO;

import Database.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SachDAO {

    public List<Object[]> getAllSach() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT * FROM Sach";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString("MaSach"), rs.getString("TenSach"), rs.getString("TacGia"),
                    rs.getDouble("GiaNhap"), rs.getDouble("GiaBan"), rs.getInt("SoLuong"),
                    rs.getInt("NamXuatBan"), rs.getString("MaTL"), rs.getString("MaNXB")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public boolean themSach(String ma, String ten, String tg, double gn, double gb, int sl, int nxb, String tl, String nxbId) {
        String sql = "INSERT INTO Sach VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ma); ps.setString(2, ten); ps.setString(3, tg);
            ps.setDouble(4, gn); ps.setDouble(5, gb); ps.setInt(6, sl);
            ps.setInt(7, nxb); ps.setString(8, tl); ps.setString(9, nxbId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { return false; }
    }

    public boolean suaSach(String ma, String ten, String tg, double gn, double gb, int sl, int nxb, String tl, String nxbId) {
        String sql = "UPDATE Sach SET TenSach=?, TacGia=?, GiaNhap=?, GiaBan=?, SoLuong=?, NamXuatBan=?, MaTL=?, MaNXB=? WHERE MaSach=?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ten); ps.setString(2, tg); ps.setDouble(3, gn);
            ps.setDouble(4, gb); ps.setInt(5, sl); ps.setInt(6, nxb);
            ps.setString(7, tl); ps.setString(8, nxbId); ps.setString(9, ma);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { return false; }
    }

    public boolean xoaSach(String ma) {
        String sql = "DELETE FROM Sach WHERE MaSach=?";
        try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ma);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { return false; }
    }

    public List<Object[]> timSach(String keyword) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT s.* FROM Sach s " +
                     "LEFT JOIN theloai tl ON s.MaTL = tl.MaTL " +
                     "LEFT JOIN nhaxuatban nxb ON s.MaNXB = nxb.MaNXB " +
                     "WHERE s.TenSach LIKE ? OR s.TacGia LIKE ? " +
                     "OR tl.TenTL LIKE ? OR nxb.TenNXB LIKE ?";
        try (Connection con = DBConnection.getConnection(); 
             PreparedStatement ps = con.prepareStatement(sql)) {
            String p = "%" + keyword + "%";
            ps.setString(1, p); ps.setString(2, p); ps.setString(3, p); ps.setString(4, p);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getString("MaSach"), rs.getString("TenSach"), rs.getString("TacGia"),
                    rs.getDouble("GiaNhap"), rs.getDouble("GiaBan"), rs.getInt("SoLuong"),
                    rs.getInt("NamXuatBan"), rs.getString("MaTL"), rs.getString("MaNXB")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
}