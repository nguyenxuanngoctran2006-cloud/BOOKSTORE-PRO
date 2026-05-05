package View;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import DAO.TheLoaiDAO;
import java.util.List;

public class TheLoaiPanel extends JPanel {
    private TheLoaiDAO tlDAO = new TheLoaiDAO();
    private JTextField txtMaTL, txtTenTL, txtTimKiem;
    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnThem, btnSua, btnXoa, btnMoi, btnTimKiem;

    public TheLoaiPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // --- PANEL NHẬP LIỆU (BÊN TRÁI) ---
        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setPreferredSize(new Dimension(350, 0));
        leftPanel.setBorder(BorderFactory.createCompoundBorder(
            new TitledBorder(new LineBorder(new Color(200, 200, 200)), " THÔNG TIN THỂ LOẠI ", 0, 0, new Font("Segoe UI", Font.BOLD, 16), new Color(41, 128, 185)),
            new EmptyBorder(20, 20, 20, 20)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(10, 5, 10, 5); gbc.weightx = 1.0;

        gbc.gridx = 0; gbc.gridy = 0; leftPanel.add(new JLabel("Mã thể loại:"), gbc);
        gbc.gridy = 1; txtMaTL = new JTextField(); txtMaTL.setPreferredSize(new Dimension(0, 35)); leftPanel.add(txtMaTL, gbc);
        
        gbc.gridy = 2; leftPanel.add(new JLabel("Tên thể loại:"), gbc);
        gbc.gridy = 3; txtTenTL = new JTextField(); txtTenTL.setPreferredSize(new Dimension(0, 35)); leftPanel.add(txtTenTL, gbc);

        // Nút bấm chức năng
        JPanel pnlBtns = new JPanel(new GridLayout(2, 2, 10, 10));
        pnlBtns.setOpaque(false);
        btnThem = createBtn("Thêm", new Color(40, 167, 69));
        btnSua = createBtn("Sửa", new Color(255, 193, 7));
        btnXoa = createBtn("Xóa", new Color(220, 53, 69));
        btnMoi = createBtn("Mới", new Color(108, 117, 125));
        pnlBtns.add(btnThem); pnlBtns.add(btnSua); pnlBtns.add(btnXoa); pnlBtns.add(btnMoi);
        
        gbc.gridy = 4; gbc.insets = new Insets(30, 5, 10, 5); leftPanel.add(pnlBtns, gbc);

        // --- PANEL DỮ LIỆU (BÊN PHẢI) ---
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
        // Placeholder text (giả lập)
        txtTimKiem.setToolTipText("Nhập tên thể loại để tìm kiếm...");

        btnTimKiem = createBtn("Tìm Kiếm", new Color(41, 128, 185));
        btnTimKiem.setPreferredSize(new Dimension(120, 0));
        
        searchPanel.add(txtTimKiem, BorderLayout.CENTER);
        searchPanel.add(btnTimKiem, BorderLayout.EAST);

        // Bảng hiển thị
        String[] cols = {"Mã Thể Loại", "Tên Thể Loại"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 15));
        table.getTableHeader().setBackground(new Color(41, 128, 185));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 45));
        table.setRowHeight(50);

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(new BoldRenderer());
        }

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(new LineBorder(new Color(230, 230, 230)));

        rightPanel.add(searchPanel, BorderLayout.NORTH);
        rightPanel.add(sp, BorderLayout.CENTER);

        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);

        loadTable(); addEvents();
    }

    private JButton createBtn(String t, Color c) {
        JButton b = new JButton(t); b.setBackground(c); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13)); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        for (Object[] row : tlDAO.getAllTheLoai()) tableModel.addRow(row);
    }

    private void addEvents() {
        // Click bảng
        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0) {
                txtMaTL.setText(table.getValueAt(r, 0).toString());
                txtTenTL.setText(table.getValueAt(r, 1).toString());
                txtMaTL.setEditable(false);
            }
        });

        // Nút Thêm
        btnThem.addActionListener(e -> {
            String ma = txtMaTL.getText().trim();
            String ten = txtTenTL.getText().trim();
            if(ma.isEmpty() || ten.isEmpty()){
                JOptionPane.showMessageDialog(this, "Vui lòng nhập đủ thông tin!");
                return;
            }
            if(tlDAO.themTheLoai(ma, ten)) {
                loadTable(); btnMoi.doClick();
                JOptionPane.showMessageDialog(this, "Đã thêm thể loại!");
            } else JOptionPane.showMessageDialog(this, "Lỗi: Trùng mã!");
        });

        // Nút Sửa
        btnSua.addActionListener(e -> {
            if(tlDAO.suaTheLoai(txtMaTL.getText().trim(), txtTenTL.getText().trim())) {
                loadTable();
                JOptionPane.showMessageDialog(this, "Đã cập nhật!");
            }
        });

        // Nút Xóa
        btnXoa.addActionListener(e -> {
            String ma = txtMaTL.getText().trim();
            if(ma.isEmpty()) return;
            int check = JOptionPane.showConfirmDialog(this, "Xóa thể loại này sẽ ảnh hưởng đến sách. Tiếp tục?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if(check == JOptionPane.YES_OPTION && tlDAO.xoaTheLoai(ma)) {
                loadTable(); btnMoi.doClick();
            }
        });

        // Nút Mới (Làm mới)
        btnMoi.addActionListener(e -> {
            txtMaTL.setText(""); txtTenTL.setText(""); txtTimKiem.setText("");
            txtMaTL.setEditable(true);
            table.clearSelection();
            loadTable();
        });

        // --- SỰ KIỆN TÌM KIẾM ---
        btnTimKiem.addActionListener(e -> thucHienTimKiem());
        
        txtTimKiem.addActionListener(e -> thucHienTimKiem()); // Nhấn Enter để tìm
    }

    private void thucHienTimKiem() {
        String keyword = txtTimKiem.getText().trim();
        tableModel.setRowCount(0);
        List<Object[]> data = tlDAO.searchTheLoai(keyword);
        for (Object[] row : data) tableModel.addRow(row);
        
        if (data.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy thể loại nào khớp!");
        }
    }

    class BoldRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            super.getTableCellRendererComponent(t, v, s, f, r, c);
            setFont(new Font("Segoe UI", Font.BOLD, 14)); 
            setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20)); 
            if (s) {
                setBackground(new Color(52, 152, 219)); 
                setForeground(Color.WHITE);
            } else {
                setBackground(r % 2 == 0 ? Color.WHITE : new Color(245, 248, 250));
                setForeground(new Color(44, 62, 80));
            }
            return this;
        }
    }
}