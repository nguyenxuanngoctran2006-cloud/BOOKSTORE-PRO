package View;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import DAO.NXBDAO;
import java.util.List;

public class NXBPanel extends JPanel {
    private NXBDAO nxbDAO = new NXBDAO();
    private JTextField txtMa, txtTen, txtDC, txtSDT, txtTimKiem;
    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnThem, btnSua, btnXoa, btnMoi, btnTimKiem;

    public NXBPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // --- BÊN TRÁI: NHẬP LIỆU ---
        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setPreferredSize(new Dimension(350, 0));
        leftPanel.setBorder(BorderFactory.createCompoundBorder(
            new TitledBorder(new LineBorder(new Color(200, 200, 200)), " QUẢN LÝ NHÀ XUẤT BẢN ", 0, 0, new Font("Segoe UI", Font.BOLD, 16), new Color(41, 128, 185)),
            new EmptyBorder(20, 15, 20, 15)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(8, 5, 8, 5); gbc.weightx = 1.0;

        addInput(leftPanel, "Mã NXB:", txtMa = new JTextField(), 0, gbc);
        addInput(leftPanel, "Tên NXB:", txtTen = new JTextField(), 2, gbc);
        addInput(leftPanel, "Địa chỉ:", txtDC = new JTextField(), 4, gbc);
        addInput(leftPanel, "Số điện thoại:", txtSDT = new JTextField(), 6, gbc);

        JPanel pnlBtns = new JPanel(new GridLayout(2, 2, 10, 10));
        pnlBtns.setOpaque(false);
        btnThem = createBtn("Thêm", new Color(40, 167, 69));
        btnSua = createBtn("Sửa", new Color(255, 193, 7));
        btnXoa = createBtn("Xóa", new Color(220, 53, 69));
        btnMoi = createBtn("Mới", new Color(108, 117, 125));
        pnlBtns.add(btnThem); pnlBtns.add(btnSua); pnlBtns.add(btnXoa); pnlBtns.add(btnMoi);
        
        gbc.gridy = 8; gbc.insets = new Insets(25, 5, 0, 5);
        leftPanel.add(pnlBtns, gbc);

        // --- BÊN PHẢI: TÌM KIẾM & BẢNG ---
        JPanel rightPanel = new JPanel(new BorderLayout(0, 15));
        rightPanel.setOpaque(false);

        // Thanh tìm kiếm chuyên nghiệp
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);
        
        txtTimKiem = new JTextField();
        txtTimKiem.setPreferredSize(new Dimension(0, 40));
        txtTimKiem.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        txtTimKiem.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(200, 200, 200)), new EmptyBorder(0, 15, 0, 15)));
        txtTimKiem.setToolTipText("Tìm theo tên, địa chỉ hoặc SĐT...");

        btnTimKiem = createBtn("Tìm Kiếm", new Color(41, 128, 185));
        btnTimKiem.setPreferredSize(new Dimension(120, 0));

        searchPanel.add(txtTimKiem, BorderLayout.CENTER);
        searchPanel.add(btnTimKiem, BorderLayout.EAST);

        // Bảng dữ liệu
        String[] cols = {"Mã NXB", "Tên Nhà Xuất Bản", "Địa Chỉ", "SĐT"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 15));
        table.getTableHeader().setBackground(new Color(41, 128, 185));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 45));
        table.setRowHeight(45);

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(new BoldRenderer());
        }

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(new LineBorder(new Color(230, 230, 230)));

        rightPanel.add(searchPanel, BorderLayout.NORTH);
        rightPanel.add(sp, BorderLayout.CENTER);

        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);

        loadTable(); 
        addEvents();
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
        for (Object[] row : nxbDAO.getAllNXB()) tableModel.addRow(row);
    }

    private void addEvents() {
        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (r >= 0) {
                txtMa.setText(table.getValueAt(r, 0).toString());
                txtTen.setText(table.getValueAt(r, 1).toString());
                txtDC.setText(table.getValueAt(r, 2).toString());
                txtSDT.setText(table.getValueAt(r, 3).toString());
                txtMa.setEditable(false);
            }
        });

        btnThem.addActionListener(e -> {
            if(nxbDAO.themNXB(txtMa.getText().trim(), txtTen.getText().trim(), txtDC.getText().trim(), txtSDT.getText().trim())) {
                loadTable(); btnMoi.doClick();
                JOptionPane.showMessageDialog(this, "Thêm thành công!");
            }
        });

        btnSua.addActionListener(e -> {
            if(nxbDAO.suaNXB(txtMa.getText().trim(), txtTen.getText().trim(), txtDC.getText().trim(), txtSDT.getText().trim())) {
                loadTable();
                JOptionPane.showMessageDialog(this, "Đã cập nhật!");
            }
        });

        btnXoa.addActionListener(e -> {
            int check = JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn xóa?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if(check == JOptionPane.YES_OPTION && nxbDAO.xoaNXB(txtMa.getText().trim())) {
                loadTable(); btnMoi.doClick();
            }
        });

        btnMoi.addActionListener(e -> {
            txtMa.setText(""); txtTen.setText(""); txtDC.setText(""); txtSDT.setText(""); txtTimKiem.setText("");
            txtMa.setEditable(true); table.clearSelection();
            loadTable();
        });

        // Sự kiện tìm kiếm
        btnTimKiem.addActionListener(e -> thucHienTimKiem());
        txtTimKiem.addActionListener(e -> thucHienTimKiem()); // Enter để tìm
    }

    private void thucHienTimKiem() {
        String keyword = txtTimKiem.getText().trim();
        tableModel.setRowCount(0);
        List<Object[]> results = nxbDAO.searchNXB(keyword);
        for (Object[] row : results) tableModel.addRow(row);
        
        if (results.isEmpty() && !keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy kết quả nào!");
        }
    }

    class BoldRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            super.getTableCellRendererComponent(t, v, s, f, r, c);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
            setBackground(s ? new Color(52, 152, 219) : (r % 2 == 0 ? Color.WHITE : new Color(245, 248, 250)));
            setForeground(s ? Color.WHITE : new Color(44, 62, 80));
            return this;
        }
    }
}