package DAO;

import Database.DBConnection;
import java.sql.*;
import java.util.*;

public class DoanhThuDAO {
    // 1. Lấy danh sách hóa đơn theo điều kiện
    public List<Object[]> getDanhSachHoaDon(String condition, List<String> params) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT h.MaHD, k.TenKH, h.NgayLap, h.TongTien " +
                     "FROM hoadon h JOIN khachhang k ON h.MaKH = k.MaKH " +
                     "WHERE " + condition + " ORDER BY h.NgayLap DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) ps.setString(i + 1, params.get(i));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Object[]{rs.getString(1), rs.getString(2), rs.getTimestamp(3), rs.getDouble(4)});
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // 2. Thống kê theo nhóm (Sách/Thể loại/NXB)
    public List<Object[]> getThongKeNhom(String type, String condition, List<String> params) {
        List<Object[]> list = new ArrayList<>();
        String col = type.equals("SACH") ? "s.TenSach" : (type.equals("THELOAI") ? "tl.TenTL" : "nxb.TenNXB");
        String join = "JOIN sach s ON ct.MaSach = s.MaSach " +
                      (type.equals("THELOAI") ? "JOIN theloai tl ON s.MaTL = tl.MaTL " : 
                      (type.equals("NXB") ? "JOIN nhaxuatban nxb ON s.MaNXB = nxb.MaNXB " : ""));

        String sql = "SELECT " + col + ", SUM(ct.SoLuong), SUM(ct.SoLuong * ct.DonGia) " +
                     "FROM chitiethoadon ct " + join + " JOIN hoadon h ON ct.MaHD = h.MaHD " +
                     "WHERE " + condition + " GROUP BY " + col + " ORDER BY 3 DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) ps.setString(i + 1, params.get(i));
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(new Object[]{rs.getString(1), rs.getInt(2), rs.getDouble(3)});
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // 3. Tổng doanh thu
    public double getTongDT(String condition, List<String> params) {
        double tong = 0;
        String sql = "SELECT SUM(TongTien) FROM hoadon WHERE " + condition;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) ps.setString(i + 1, params.get(i));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) tong = rs.getDouble(1);
        } catch (Exception e) { e.printStackTrace(); }
        return tong;
    }

    // 4. Chi tiết hóa đơn (Double-click)
    public List<Object[]> getChiTietHoaDon(String maHD) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT s.TenSach, ct.SoLuong, ct.DonGia, (ct.SoLuong * ct.DonGia) " +
                     "FROM chitiethoadon ct JOIN sach s ON ct.MaSach = s.MaSach WHERE ct.MaHD = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maHD);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(new Object[]{rs.getString(1), rs.getInt(2), rs.getDouble(3), rs.getDouble(4)});
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
}