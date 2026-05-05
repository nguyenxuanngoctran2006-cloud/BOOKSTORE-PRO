package View;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.text.DecimalFormat;
import DAO.HoaDonDAO;

public class BanHangPanel extends JPanel {
    private HoaDonDAO hdDAO = new HoaDonDAO();
    private JTable tblSach, tblGioHang;
    private DefaultTableModel modelSach, modelGio;
    private JTextField txtMaHD, txtSearch, txtSoLuong, txtSdtKH, txtTenKH;
    private String currentMaKH = "KH000";
    private String currentMaNV;
    private JLabel lblTongTien;
    private double tongTien = 0;
    private DecimalFormat df = new DecimalFormat("#,###");

    public BanHangPanel(String maNV) {
        this.currentMaNV = maNV;
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // --- PANEL TRÁI: CHỌN SÁCH ---
        JPanel pnlLeft = new JPanel(new BorderLayout(10, 10));
        pnlLeft.setOpaque(false); 
        pnlLeft.setPreferredSize(new Dimension(520, 0));
        
        txtSearch = new JTextField();
        JPanel pnlSearch = new JPanel(new BorderLayout(5, 5));
        pnlSearch.setOpaque(false);
        pnlSearch.add(new JLabel("Tìm mã/tên sách: "), BorderLayout.WEST);
        pnlSearch.add(txtSearch, BorderLayout.CENTER);
        
        modelSach = new DefaultTableModel(new String[]{"Mã", "Tên Sách", "Kho", "Giá"}, 0);
        tblSach = new JTable(modelSach);
        setupTableStyle(tblSach);
        
        JPanel pnlAdd = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlAdd.setOpaque(false);
        txtSoLuong = new JTextField("1", 5);
        JButton btnAdd = new JButton("THÊM VÀO GIỎ");
        btnAdd.setBackground(new Color(52, 152, 219)); 
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pnlAdd.add(new JLabel("Số lượng:")); pnlAdd.add(txtSoLuong); pnlAdd.add(btnAdd);

        pnlLeft.add(pnlSearch, BorderLayout.NORTH);
        pnlLeft.add(new JScrollPane(tblSach), BorderLayout.CENTER);
        pnlLeft.add(pnlAdd, BorderLayout.SOUTH);

        // --- PANEL PHẢI: GIỎ HÀNG & THANH TOÁN ---
        JPanel pnlRight = new JPanel(new BorderLayout(10, 10));
        pnlRight.setBackground(Color.WHITE);
        pnlRight.setBorder(new CompoundBorder(new LineBorder(new Color(220,220,220)), new EmptyBorder(15, 15, 15, 15)));

        modelGio = new DefaultTableModel(new String[]{"Mã", "Tên Sách", "SL", "Giá", "T.Tiền"}, 0);
        tblGioHang = new JTable(modelGio);
        setupTableStyle(tblGioHang);
        
        JPanel pnlInfo = new JPanel(new GridBagLayout());
        pnlInfo.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(4, 0, 4, 0); gbc.weightx = 1.0;

        txtMaHD = new JTextField(); txtMaHD.setEditable(false);
        txtSdtKH = new JTextField();
        txtTenKH = new JTextField("Khách vãng lai"); txtTenKH.setEditable(false);
        lblTongTien = new JLabel("TỔNG CỘNG: 0 VNĐ", SwingConstants.RIGHT);
        lblTongTien.setFont(new Font("Segoe UI", Font.BOLD, 22)); 
        lblTongTien.setForeground(new Color(231, 76, 60));

        JButton btnPay = new JButton("XUẤT HÓA ĐƠN");
        btnPay.setBackground(new Color(46, 204, 113)); 
        btnPay.setForeground(Color.WHITE);
        btnPay.setFont(new Font("Segoe UI", Font.BOLD, 16)); 
        btnPay.setPreferredSize(new Dimension(0, 50));

        gbc.gridy = 0; pnlInfo.add(new JLabel("Mã HD:"), gbc);
        gbc.gridy = 1; pnlInfo.add(txtMaHD, gbc);
        gbc.gridy = 2; pnlInfo.add(new JLabel("SĐT Khách:"), gbc);
        gbc.gridy = 3; pnlInfo.add(txtSdtKH, gbc);
        gbc.gridy = 4; pnlInfo.add(new JLabel("Tên khách:"), gbc);
        gbc.gridy = 5; pnlInfo.add(txtTenKH, gbc);
        gbc.gridy = 6; pnlInfo.add(lblTongTien, gbc);
        gbc.gridy = 7; pnlInfo.add(btnPay, gbc);

        pnlRight.add(new JScrollPane(tblGioHang), BorderLayout.CENTER);
        pnlRight.add(pnlInfo, BorderLayout.SOUTH);

        add(pnlLeft, BorderLayout.WEST); add(pnlRight, BorderLayout.CENTER);

        // --- SỰ KIỆN ---
        btnAdd.addActionListener(e -> addToGio());
        btnPay.addActionListener(e -> thanhToan());
        txtSearch.addKeyListener(new KeyAdapter() { public void keyReleased(KeyEvent e) { loadSach(); } });
        txtSdtKH.addKeyListener(new KeyAdapter() { public void keyReleased(KeyEvent e) { timKH(); } });
        
        loadSach(); 
        refreshMaHD();
    }

    private void setupTableStyle(JTable t) {
        t.setRowHeight(55);
        t.getColumnModel().getColumn(0).setPreferredWidth(70);  // Mã nhỏ
        t.getColumnModel().getColumn(1).setPreferredWidth(180); // Tên rộng
        t.getColumnModel().getColumn(2).setPreferredWidth(40);  // SL nhỏ xíu
        MultiLineBoldRenderer r = new MultiLineBoldRenderer();
        for (int i = 0; i < t.getColumnCount(); i++) t.getColumnModel().getColumn(i).setCellRenderer(r);
    }

    private void loadSach() {
        modelSach.setRowCount(0);
        for (Object[] r : hdDAO.timKiemSach(txtSearch.getText().trim())) {
            modelSach.addRow(new Object[]{r[0], r[1], r[2], df.format(r[3])});
        }
    }

    private void timKH() {
        String sdt = txtSdtKH.getText().trim();
        // Nếu trống hoặc nhập 0 -> Reset về vãng lai ngay
        if (sdt.isEmpty() || sdt.equals("0")) {
            currentMaKH = "KH000";
            txtTenKH.setText("Khách vãng lai");
            return;
        }
        // Chỉ tìm khi nhập đủ độ dài SĐT thông thường
        if (sdt.length() >= 10) {
            String[] kh = hdDAO.timKhachHangBySdt(sdt);
            if (kh != null) { 
                currentMaKH = kh[0]; 
                txtTenKH.setText(kh[1]); 
            } else { 
                currentMaKH = "KH000"; 
                txtTenKH.setText("Khách vãng lai (Mới)"); 
            }
        }
    }

    private void addToGio() {
        int r = tblSach.getSelectedRow(); 
        if (r == -1) return;

        String ma = tblSach.getValueAt(r, 0).toString();
        int slThem = Integer.parseInt(txtSoLuong.getText());
        int kho = Integer.parseInt(tblSach.getValueAt(r, 2).toString());
        double gia = Double.parseDouble(tblSach.getValueAt(r, 3).toString().replace(",", ""));

        // Kiểm tra trùng trong giỏ
        for (int i = 0; i < modelGio.getRowCount(); i++) {
            if (modelGio.getValueAt(i, 0).equals(ma)) {
                int slMoi = (int) modelGio.getValueAt(i, 2) + slThem;
                if (slMoi > kho) {
                    JOptionPane.showMessageDialog(this, "Vượt quá tồn kho!");
                    return;
                }
                modelGio.setValueAt(slMoi, i, 2);
                modelGio.setValueAt(df.format(slMoi * gia), i, 4);
                tinhTong(); return;
            }
        }

        if (slThem > kho) {
            JOptionPane.showMessageDialog(this, "Số lượng vượt tồn kho!");
            return;
        }
        modelGio.addRow(new Object[]{ma, tblSach.getValueAt(r, 1), slThem, df.format(gia), df.format(slThem * gia)});
        tinhTong();
    }

    private void tinhTong() {
        tongTien = 0;
        for (int i = 0; i < modelGio.getRowCount(); i++)
            tongTien += Double.parseDouble(modelGio.getValueAt(i, 4).toString().replace(",", ""));
        lblTongTien.setText("TỔNG CỘNG: " + df.format(tongTien) + " VNĐ");
    }

    private void thanhToan() {
        if (modelGio.getRowCount() == 0) return;
        
        List<Object[]> gio = new ArrayList<>();
        for (int i = 0; i < modelGio.getRowCount(); i++) {
            gio.add(new Object[]{
                modelGio.getValueAt(i, 0), 
                modelGio.getValueAt(i, 2), 
                Double.parseDouble(modelGio.getValueAt(i, 3).toString().replace(",", ""))
            });
        }

        if (hdDAO.thanhToan(txtMaHD.getText(), currentMaKH, currentMaNV, tongTien, gio)) {
            JOptionPane.showMessageDialog(this, "Thanh toán thành công!");
            resetForm();
        }
    }

    private void resetForm() {
        modelGio.setRowCount(0);
        txtSdtKH.setText("");
        txtTenKH.setText("Khách vãng lai");
        currentMaKH = "KH000";
        txtSoLuong.setText("1");
        txtSearch.setText("");
        tinhTong();
        loadSach();
        refreshMaHD();
    }

    private void refreshMaHD() { txtMaHD.setText(hdDAO.getNextMaHD()); }

    class MultiLineBoldRenderer extends JTextArea implements TableCellRenderer {
        public MultiLineBoldRenderer() { 
            setLineWrap(true); 
            setWrapStyleWord(true); 
            setFont(new Font("Segoe UI", Font.BOLD, 13)); 
            setMargin(new Insets(8,8,8,8)); 
        }
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            setText(v != null ? v.toString() : "");
            setBackground(s ? new Color(52, 152, 219) : (r % 2 == 0 ? Color.WHITE : new Color(245, 248, 250)));
            setForeground(s ? Color.WHITE : Color.BLACK);
            return this;
        }
    }
}