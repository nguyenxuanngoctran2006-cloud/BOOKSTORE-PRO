package DAO;

import Database.DBConnection;
import java.sql.*;
import java.util.*;

public class HoaDonDAO {
    // Tự động nhảy mã hóa đơn
    public String getNextMaHD() {
        String sql = "SELECT MaHD FROM hoadon ORDER BY MaHD DESC LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                String lastMa = rs.getString("MaHD");
                int num = Integer.parseInt(lastMa.substring(2)) + 1;
                return String.format("HD%03d", num);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return "HD001";
    }

    // Tìm khách hàng bằng SĐT
    public String[] timKhachHangBySdt(String sdt) {
        String sql = "SELECT MaKH, TenKH FROM khachhang WHERE Sdt = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, sdt);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return new String[]{rs.getString("MaKH"), rs.getString("TenKH")};
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    // Tìm kiếm sách cho bảng bên trái
    public List<Object[]> timKiemSach(String kw) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT MaSach, TenSach, SoLuong, GiaBan FROM sach WHERE MaSach LIKE ? OR TenSach LIKE ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + kw + "%");
            ps.setString(2, "%" + kw + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Object[]{rs.getString(1), rs.getString(2), rs.getInt(3), rs.getDouble(4)});
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // Thanh toán và lưu Database
    public boolean thanhToan(String maHD, String maKH, String maNV, double tongTien, List<Object[]> gioHang) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            // 1. Lưu bảng hoadon
            String sqlHD = "INSERT INTO hoadon (MaHD, MaKH, MaNV, NgayLap, TongTien) VALUES (?, ?, ?, NOW(), ?)";
            PreparedStatement psHD = con.prepareStatement(sqlHD);
            psHD.setString(1, maHD);
            psHD.setString(2, maKH);
            psHD.setString(3, maNV);
            psHD.setDouble(4, tongTien);
            psHD.executeUpdate();

            // 2. Lưu chitiethoadon và trừ kho
            String sqlCT = "INSERT INTO chitiethoadon (MaHD, MaSach, SoLuong, DonGia, ThanhTien) VALUES (?, ?, ?, ?, ?)";
            String sqlUp = "UPDATE sach SET SoLuong = SoLuong - ? WHERE MaSach = ?";
            PreparedStatement psCT = con.prepareStatement(sqlCT);
            PreparedStatement psUp = con.prepareStatement(sqlUp);

            for (Object[] item : gioHang) {
                String maSach = item[0].toString();
                int sl = (int) item[1]; // Lấy SL từ Object
                double gia = (double) item[2]; // Lấy giá từ Object
                double thanhTien = sl * gia;

                psCT.setString(1, maHD);
                psCT.setString(2, maSach);
                psCT.setInt(3, sl);
                psCT.setDouble(4, gia);
                psCT.setDouble(5, thanhTien); // Không còn NULL
                psCT.executeUpdate();

                psUp.setInt(1, sl);
                psUp.setString(2, maSach);
                psUp.executeUpdate();
            }

            con.commit();
            return true;
        } catch (Exception e) {
            if (con != null) try { con.rollback(); } catch (SQLException ex) {}
            e.printStackTrace();
            return false;
        }
    }
 // Lấy danh sách hóa đơn để hiển thị lịch sử
    public List<Object[]> getAllHoaDon() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT h.MaHD, k.TenKH, h.NgayLap, h.TongTien FROM hoadon h " +
                     "LEFT JOIN khachhang k ON h.MaKH = k.MaKH ORDER BY h.NgayLap DESC";
        try (Connection con = Database.DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Object[]{rs.getString(1), rs.getString(2), rs.getTimestamp(3), rs.getDouble(4)});
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // Lấy chi tiết của một hóa đơn cụ thể
    public List<Object[]> getChiTiet(String maHD) {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT ct.MaSach, s.TenSach, ct.SoLuong, ct.DonGia, ct.ThanhTien " +
                     "FROM chitiethoadon ct JOIN sach s ON ct.MaSach = s.MaSach WHERE ct.MaHD = ?";
        try (Connection con = Database.DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, maHD);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Object[]{rs.getString(1), rs.getString(2), rs.getInt(3), rs.getDouble(4), rs.getDouble(5)});
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
}