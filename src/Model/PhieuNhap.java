package Model;

import java.sql.Date;

public class PhieuNhap {
    private String maPN;
    private String maSach;
    private int soLuongNhap;
    private Date ngayNhap;

    public PhieuNhap() {}

    public PhieuNhap(String maPN, String maSach, int soLuongNhap, Date ngayNhap) {
        this.maPN = maPN;
        this.maSach = maSach;
        this.soLuongNhap = soLuongNhap;
        this.ngayNhap = ngayNhap;
    }

    public String getMaPN() { return maPN; }
    public void setMaPN(String maPN) { this.maPN = maPN; }

    public String getMaSach() { return maSach; }
    public void setMaSach(String maSach) { this.maSach = maSach; }

    public int getSoLuongNhap() { return soLuongNhap; }
    public void setSoLuongNhap(int soLuongNhap) { this.soLuongNhap = soLuongNhap; }

    public Date getNgayNhap() { return ngayNhap; }
    public void setNgayNhap(Date ngayNhap) { this.ngayNhap = ngayNhap; }
}