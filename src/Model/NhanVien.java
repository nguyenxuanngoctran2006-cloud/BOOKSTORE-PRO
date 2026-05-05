package Model;

public class NhanVien {
    private String maNV;
    private String tenNV;
    private String sdt;
    private String chucVu;
    private double luong;

    public NhanVien() {}

    public NhanVien(String maNV, String tenNV, String sdt, String chucVu, double luong) {
        this.maNV = maNV;
        this.tenNV = tenNV;
        this.sdt = sdt;
        this.chucVu = chucVu;
        this.luong = luong;
    }

    public String getMaNV() { return maNV; }
    public void setMaNV(String maNV) { this.maNV = maNV; }

    public String getTenNV() { return tenNV; }
    public void setTenNV(String tenNV) { this.tenNV = tenNV; }

    public String getSdt() { return sdt; }
    public void setSdt(String sdt) { this.sdt = sdt; }

    public String getChucVu() { return chucVu; }
    public void setChucVu(String chucVu) { this.chucVu = chucVu; }

    public double getLuong() { return luong; }
    public void setLuong(double luong) { this.luong = luong; }
}