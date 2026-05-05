package View;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import DAO.SachDAO;
import Database.DBConnection;
import java.sql.*;
import java.util.List;

public class SachPanel extends JPanel {
    private SachDAO sachDAO = new SachDAO();
    private JTextField txtMaSach, txtTenSach, txtTacGia, txtGiaNhap, txtGiaBan, txtSoLuong, txtNamXB, txtTimKiem;
    private JComboBox<String> cbTheLoai, cbNXB;
    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnThem, btnSua, btnXoa, btnLamMoi, btnTim;

    public SachPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(240, 245, 250));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // --- 1. GIAO DIỆN NHẬP LIỆU ---
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(Color.WHITE);
        inputPanel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(210, 220, 230), 1), new EmptyBorder(20, 20, 20, 20)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(8, 10, 8, 10); gbc.weightx = 0.5;
        Font lblF = new Font("Segoe UI", Font.BOLD, 13);

        addLabelText(inputPanel, "Mã sách:", txtMaSach = new JTextField(), 0, 0, gbc, lblF);
        addLabelText(inputPanel, "Tên sách:", txtTenSach = new JTextField(), 2, 0, gbc, lblF);
        addLabelText(inputPanel, "Tác giả:", txtTacGia = new JTextField(), 0, 1, gbc, lblF);
        addLabelText(inputPanel, "Năm XB:", txtNamXB = new JTextField(), 2, 1, gbc, lblF);
        addLabelText(inputPanel, "Giá nhập:", txtGiaNhap = new JTextField(), 0, 2, gbc, lblF);
        addLabelText(inputPanel, "Giá bán:", txtGiaBan = new JTextField(), 2, 2, gbc, lblF);
        addLabelText(inputPanel, "Số lượng:", txtSoLuong = new JTextField(), 0, 3, gbc, lblF);
        
        cbTheLoai = new JComboBox<>(); addLabelComp(inputPanel, "Thể loại:", cbTheLoai, 2, 3, gbc, lblF);
        cbNXB = new JComboBox<>(); addLabelComp(inputPanel, "Nhà XB:", cbNXB, 0, 4, gbc, lblF);

        // --- 2. NÚT BẤM & TÌM KIẾM ---
        JPanel toolBar = new JPanel(new BorderLayout()); toolBar.setOpaque(false);
        JPanel left = new JPanel(new FlowLayout(0, 10, 0)); left.setOpaque(false);
        btnThem = createBtn("Thêm", new Color(40, 167, 69));
        btnSua = createBtn("Sửa", new Color(255, 193, 7));
        btnXoa = createBtn("Xóa", new Color(220, 53, 69));
        btnLamMoi = createBtn("Mới", new Color(108, 117, 125));
        left.add(btnThem); left.add(btnSua); left.add(btnXoa); left.add(btnLamMoi);

        JPanel right = new JPanel(new FlowLayout(2, 10, 0)); right.setOpaque(false);
        txtTimKiem = new JTextField(15); btnTim = createBtn("Tìm", new Color(13, 110, 253));
        right.add(new JLabel("Tìm:")); right.add(txtTimKiem); right.add(btnTim);

        toolBar.add(left, BorderLayout.WEST); toolBar.add(right, BorderLayout.EAST);
        
        JPanel north = new JPanel(new BorderLayout(0, 15)); north.setOpaque(false);
        north.add(inputPanel, BorderLayout.CENTER); north.add(toolBar, BorderLayout.SOUTH);

        // --- 3. BẢNG HIỂN THỊ ---
        tableModel = new DefaultTableModel(new String[]{"Mã", "Tên Sách", "Tác Giả", "Giá Nhập", "Giá Bán", "SL", "Năm XB", "Thể Loại", "Nhà XB"}, 0){
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(41, 128, 185));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));

        // Renderer đa dòng
        MultiLineBoldRenderer renderer = new MultiLineBoldRenderer();
        for(int i=0; i<table.getColumnCount(); i++) table.getColumnModel().getColumn(i).setCellRenderer(renderer);

        // CHỈNH ĐỘ RỘNG CỘT TẠI ĐÂY
        TableColumnModel tcm = table.getColumnModel();
        tcm.getColumn(0).setPreferredWidth(60);  // Mã
        tcm.getColumn(1).setPreferredWidth(220); // Tên Sách (Rộng)
        tcm.getColumn(2).setPreferredWidth(140); // Tác giả
        tcm.getColumn(3).setPreferredWidth(90);  // Giá nhập
        tcm.getColumn(4).setPreferredWidth(90);  // Giá bán
        tcm.getColumn(5).setPreferredWidth(50);  // SL (Đã thu nhỏ xí nữa theo ý bạn)
        tcm.getColumn(6).setPreferredWidth(65);  // Năm XB
        tcm.getColumn(7).setPreferredWidth(125); // Thể loại (Đã nới rộng ra)
        tcm.getColumn(8).setPreferredWidth(125); // Nhà XB

        add(north, BorderLayout.NORTH); add(new JScrollPane(table), BorderLayout.CENTER);

        refreshData();
        addEvents();
    }

    // Renderer xử lý chữ đậm và tự động giãn chiều cao hàng
    class MultiLineBoldRenderer extends JTextArea implements TableCellRenderer {
        public MultiLineBoldRenderer() {
            setLineWrap(true); setWrapStyleWord(true); setOpaque(true);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        }
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            setText(v != null ? v.toString() : "");
            setBackground(s ? new Color(52, 152, 219) : (r % 2 == 0 ? Color.WHITE : new Color(245, 248, 250)));
            setForeground(s ? Color.WHITE : Color.BLACK);
            
            // Căn lề: Số lượng và Mã căn giữa, Giá căn phải, còn lại căn trái
            if(c == 3 || c == 4) setComponentOrientation(ComponentOrientation.RIGHT_TO_LEFT);
            else setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
            
            // Tự động tính toán chiều cao dựa trên độ rộng cột hiện tại
            int width = t.getColumnModel().getColumn(c).getWidth();
            setSize(width, getPreferredSize().height);
            if (t.getRowHeight(r) != getPreferredSize().height) {
                t.setRowHeight(r, Math.max(getPreferredSize().height, 40));
            }
            return this;
        }
    }

    private void addEvents() {
        btnTim.addActionListener(e -> {
            String kw = txtTimKiem.getText().trim();
            fillTable(sachDAO.timSach(kw));
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0) {
                txtMaSach.setText(table.getValueAt(r, 0).toString());
                txtTenSach.setText(table.getValueAt(r, 1).toString());
                txtTacGia.setText(table.getValueAt(r, 2).toString());
                txtGiaNhap.setText(table.getValueAt(r, 3).toString().replace(".", ""));
                txtGiaBan.setText(table.getValueAt(r, 4).toString().replace(".", ""));
                txtSoLuong.setText(table.getValueAt(r, 5).toString());
                txtNamXB.setText(table.getValueAt(r, 6).toString());
                cbTheLoai.setSelectedItem(table.getValueAt(r, 7).toString());
                cbNXB.setSelectedItem(table.getValueAt(r, 8).toString());
                txtMaSach.setEditable(false);
            }
        });

        btnLamMoi.addActionListener(e -> {
            txtMaSach.setText(""); txtTenSach.setText(""); txtTacGia.setText("");
            txtGiaNhap.setText(""); txtGiaBan.setText(""); txtSoLuong.setText("");
            txtNamXB.setText(""); txtMaSach.setEditable(true); refreshData();
        });

        btnThem.addActionListener(e -> {
            try {
                String tl = getMa("SELECT MaTL FROM theloai WHERE TenTL=?", cbTheLoai.getSelectedItem().toString());
                String nxb = getMa("SELECT MaNXB FROM nhaxuatban WHERE TenNXB=?", cbNXB.getSelectedItem().toString());
                if(sachDAO.themSach(txtMaSach.getText(), txtTenSach.getText(), txtTacGia.getText(), 
                   Double.parseDouble(txtGiaNhap.getText()), Double.parseDouble(txtGiaBan.getText()), 
                   Integer.parseInt(txtSoLuong.getText()), Integer.parseInt(txtNamXB.getText()), tl, nxb)) {
                    refreshData(); JOptionPane.showMessageDialog(this, "Thành công!");
                }
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Dữ liệu không hợp lệ!"); }
        });
    }

    private void fillTable(List<Object[]> data) {
        tableModel.setRowCount(0);
        for (Object[] row : data) {
            row[3] = String.format("%,.0f", (Double)row[3]).replace(",", ".");
            row[4] = String.format("%,.0f", (Double)row[4]).replace(",", ".");
            row[7] = getTen("SELECT TenTL FROM theloai WHERE MaTL=?", row[7].toString());
            row[8] = getTen("SELECT TenNXB FROM nhaxuatban WHERE MaNXB=?", row[8].toString());
            tableModel.addRow(row);
        }
    }

    public void refreshData() {
        loadCB("SELECT TenTL FROM theloai", cbTheLoai);
        loadCB("SELECT TenNXB FROM nhaxuatban", cbNXB);
        fillTable(sachDAO.getAllSach());
    }

    private void loadCB(String sql, JComboBox cb) {
        cb.removeAllItems();
        try (Connection c = DBConnection.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) cb.addItem(r.getString(1));
        } catch (Exception e) {}
    }

    private String getMa(String sql, String ten) {
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, ten); ResultSet r = p.executeQuery();
            if (r.next()) return r.getString(1);
        } catch (Exception e) {} return "";
    }

    private String getTen(String sql, String ma) {
        try (Connection c = DBConnection.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, ma); ResultSet r = p.executeQuery();
            if (r.next()) return r.getString(1);
        } catch (Exception e) {} return ma;
    }

    private void addLabelText(JPanel p, String l, JTextField t, int x, int y, GridBagConstraints g, Font f) {
        g.gridx = x; g.gridy = y; JLabel lbl = new JLabel(l); lbl.setFont(f); p.add(lbl, g);
        g.gridx = x+1; t.setPreferredSize(new Dimension(150, 30)); p.add(t, g);
    }

    private void addLabelComp(JPanel p, String l, JComponent c, int x, int y, GridBagConstraints g, Font f) {
        g.gridx = x; g.gridy = y; JLabel lbl = new JLabel(l); lbl.setFont(f); p.add(lbl, g);
        g.gridx = x+1; c.setPreferredSize(new Dimension(150, 30)); p.add(c, g);
    }

    private JButton createBtn(String t, Color c) {
        JButton b = new JButton(t); b.setBackground(c); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12)); b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(85, 32)); b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }
}