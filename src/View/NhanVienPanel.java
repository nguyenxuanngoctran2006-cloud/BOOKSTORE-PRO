package View;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import DAO.NhanVienDAO;
import java.util.List;
import java.text.DecimalFormat;

public class NhanVienPanel extends JPanel {
    private NhanVienDAO nvDAO = new NhanVienDAO();
    private JTextField txtMa, txtTen, txtSDT, txtChucVu, txtLuong, txtTimKiem;
    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnThem, btnSua, btnXoa, btnMoi, btnTimKiem;
    private DecimalFormat df = new DecimalFormat("#,###");

    public NhanVienPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // --- BÊN TRÁI: NHẬP LIỆU ---
        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setPreferredSize(new Dimension(320, 0));
        leftPanel.setBorder(BorderFactory.createCompoundBorder(
            new TitledBorder(new LineBorder(new Color(200, 200, 200)), " QUẢN LÝ NHÂN VIÊN ", 0, 0, new Font("Segoe UI", Font.BOLD, 16), new Color(41, 128, 185)),
            new EmptyBorder(15, 15, 15, 15)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(8, 5, 8, 5); gbc.weightx = 1.0;

        addInput(leftPanel, "Mã nhân viên:", txtMa = new JTextField(), 0, gbc);
        addInput(leftPanel, "Tên nhân viên:", txtTen = new JTextField(), 2, gbc);
        addInput(leftPanel, "Số điện thoại:", txtSDT = new JTextField(), 4, gbc);
        addInput(leftPanel, "Chức vụ:", txtChucVu = new JTextField(), 6, gbc);
        addInput(leftPanel, "Lương:", txtLuong = new JTextField(), 8, gbc);

        JPanel pnlBtns = new JPanel(new GridLayout(2, 2, 10, 10));
        pnlBtns.setOpaque(false);
        btnThem = createBtn("Thêm", new Color(40, 167, 69));
        btnSua = createBtn("Sửa", new Color(255, 193, 7));
        btnXoa = createBtn("Xóa", new Color(220, 53, 69));
        btnMoi = createBtn("Mới", new Color(108, 117, 125));
        pnlBtns.add(btnThem); pnlBtns.add(btnSua); pnlBtns.add(btnXoa); pnlBtns.add(btnMoi);
        
        gbc.gridy = 10; gbc.insets = new Insets(25, 5, 0, 5);
        leftPanel.add(pnlBtns, gbc);

        // --- BÊN PHẢI: TÌM KIẾM & BẢNG ---
        JPanel rightPanel = new JPanel(new BorderLayout(0, 15));
        rightPanel.setOpaque(false);

        // Thanh tìm kiếm
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);
        
        txtTimKiem = new JTextField();
        txtTimKiem.setPreferredSize(new Dimension(0, 40));
        txtTimKiem.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        txtTimKiem.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(200, 200, 200)), new EmptyBorder(0, 15, 0, 15)));
        txtTimKiem.setToolTipText("Tìm theo tên, SĐT hoặc chức vụ...");

        btnTimKiem = createBtn("Tìm Kiếm", new Color(41, 128, 185));
        btnTimKiem.setPreferredSize(new Dimension(120, 0));

        searchPanel.add(txtTimKiem, BorderLayout.CENTER);
        searchPanel.add(btnTimKiem, BorderLayout.EAST);

        // Bảng dữ liệu
        String[] cols = {"Mã NV", "Họ Tên", "SĐT", "Chức Vụ", "Lương"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        
        MultiLineRenderer renderer = new MultiLineRenderer();
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        table.getColumnModel().getColumn(0).setPreferredWidth(70);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);
        table.getColumnModel().getColumn(3).setPreferredWidth(125);
        table.getColumnModel().getColumn(4).setPreferredWidth(90);

        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 15));
        table.getTableHeader().setBackground(new Color(41, 128, 185));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 45));

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(new LineBorder(new Color(230, 230, 230)));

        rightPanel.add(searchPanel, BorderLayout.NORTH);
        rightPanel.add(sp, BorderLayout.CENTER);

        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);

        loadTable(); 
        addEvents();
    }

    private void thucHienTimKiem() {
        String keyword = txtTimKiem.getText().trim();
        tableModel.setRowCount(0);
        List<Object[]> results = nvDAO.searchNhanVien(keyword);
        for (Object[] row : results) tableModel.addRow(row);
        
        if (results.isEmpty() && !keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy nhân viên nào khớp!");
        }
    }

    private void addInput(JPanel p, String label, JTextField txt, int y, GridBagConstraints gbc) {
        gbc.gridy = y; p.add(new JLabel(label), gbc);
        gbc.gridy = y + 1; txt.setPreferredSize(new Dimension(0, 35)); p.add(txt, gbc);
    }

    private JButton createBtn(String t, Color c) {
        JButton b = new JButton(t); b.setBackground(c); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13)); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public void loadTable() {
        tableModel.setRowCount(0);
        for (Object[] row : nvDAO.getAllNhanVien()) tableModel.addRow(row);
    }

    private void addEvents() {
        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0) {
                txtMa.setText(table.getValueAt(r, 0).toString());
                txtTen.setText(table.getValueAt(r, 1).toString());
                txtSDT.setText(table.getValueAt(r, 2).toString());
                txtChucVu.setText(table.getValueAt(r, 3).toString());
                txtLuong.setText(table.getValueAt(r, 4).toString());
                txtMa.setEditable(false);
            }
        });

     // Tìm đến phần addEvents() trong file NhanVienPanel.java của bạn và cập nhật 2 nút này:

        btnThem.addActionListener(e -> {
            String ma = txtMa.getText().trim();
            String ten = txtTen.getText().trim();
            String sdt = txtSDT.getText().trim();
            String cv = txtChucVu.getText().trim();
            
            if(ma.isEmpty() || ten.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Mã và Tên không được để trống!");
                return;
            }

            try {
                double luong = Double.parseDouble(txtLuong.getText().trim());
                if(nvDAO.themNV(ma, ten, sdt, cv, luong)) {
                    loadTable(); 
                    btnMoi.doClick();
                    // Thông báo cực kỳ chuyên nghiệp
                    JOptionPane.showMessageDialog(this, "Thêm nhân viên thành công!\n"
                            + "Tài khoản đăng nhập: " + ma + "\nMật khẩu mặc định: 123");
                } else {
                    JOptionPane.showMessageDialog(this, "Lỗi! Mã nhân viên có thể đã tồn tại.");
                }
            } catch (Exception ex) { 
                JOptionPane.showMessageDialog(this, "Lương phải là con số!"); 
            }
        });

        btnXoa.addActionListener(e -> {
            String ma = txtMa.getText().trim();
            if(ma.isEmpty()) return;

            int check = JOptionPane.showConfirmDialog(this, 
                "Xóa nhân viên sẽ xóa luôn tài khoản đăng nhập.\nBạn có chắc chắn muốn xóa?", 
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                
            if(check == JOptionPane.YES_OPTION) {
                if(nvDAO.xoaNV(ma)) {
                    loadTable(); 
                    btnMoi.doClick();
                    JOptionPane.showMessageDialog(this, "Đã xóa nhân viên và tài khoản liên quan!");
                } else {
                    JOptionPane.showMessageDialog(this, "Không thể xóa nhân viên này (có thể liên quan đến hóa đơn cũ)!");
                }
            }
        });

        btnSua.addActionListener(e -> {
            try {
                double luong = Double.parseDouble(txtLuong.getText().trim());
                if(nvDAO.suaNV(txtMa.getText().trim(), txtTen.getText().trim(), txtSDT.getText().trim(), txtChucVu.getText().trim(), luong)) {
                    loadTable();
                    JOptionPane.showMessageDialog(this, "Đã cập nhật!");
                }
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Lương phải là số!"); }
        });
        btnMoi.addActionListener(e -> {
            txtMa.setText(""); txtTen.setText(""); txtSDT.setText(""); txtChucVu.setText(""); txtLuong.setText(""); txtTimKiem.setText("");
            txtMa.setEditable(true); table.clearSelection();
            loadTable();
        });

        btnTimKiem.addActionListener(e -> thucHienTimKiem());
        txtTimKiem.addActionListener(e -> thucHienTimKiem());
    }

    class MultiLineRenderer extends JTextArea implements TableCellRenderer {
        public MultiLineRenderer() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(true);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setMargin(new Insets(4, 10, 4, 10));
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            if (c == 4 && v != null) {
                try {
                    double val = Double.parseDouble(v.toString());
                    setText(df.format(val));
                } catch (Exception e) { setText(v.toString()); }
            } else {
                setText(v != null ? v.toString() : "");
            }

            if (s) {
                setBackground(new Color(52, 152, 219));
                setForeground(Color.WHITE);
            } else {
                setBackground(r % 2 == 0 ? Color.WHITE : new Color(245, 248, 250));
                setForeground(new Color(44, 62, 80));
            }

            setSize(t.getColumnModel().getColumn(c).getWidth(), getPreferredSize().height);
            if (t.getRowHeight(r) < 50) t.setRowHeight(r, 50);

            return this;
        }
    }
}