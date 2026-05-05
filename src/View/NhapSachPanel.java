package View;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import DAO.NhapSachDAO;
import java.util.*;
import java.util.List;
import java.text.SimpleDateFormat;

public class NhapSachPanel extends JPanel {
    private NhapSachDAO nsDAO = new NhapSachDAO();
    private JTextField txtMaPN, txtSoLuong, txtNgay, txtMaSachHienThi, txtTimKiem;
    private JComboBox<String> cbTenSach;
    private Map<String, String> mapSach = new HashMap<>(); 
    private JTable table;
    private DefaultTableModel tableModel;
    private JButton btnThem, btnMoi, btnTimKiem;
    
    private SimpleDateFormat guiDateStr = new SimpleDateFormat("dd/MM/yyyy");
    private SimpleDateFormat dbDateStr = new SimpleDateFormat("yyyy-MM-dd");

    public NhapSachPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // --- BÊN TRÁI: NHẬP LIỆU ---
        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setPreferredSize(new Dimension(360, 0));
        leftPanel.setBorder(BorderFactory.createCompoundBorder(
            new TitledBorder(new LineBorder(new Color(200, 200, 200)), " THÔNG TIN NHẬP HÀNG ", 0, 0, 
                new Font("Segoe UI", Font.BOLD, 18), new Color(41, 128, 185)),
            new EmptyBorder(15, 15, 15, 15)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(8, 5, 8, 5); gbc.weightx = 1.0;

        addInput(leftPanel, "Mã phiếu nhập:", txtMaPN = new JTextField(), 0, gbc);
        
        JLabel lbl = new JLabel("Chọn tên sách:");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        gbc.gridy = 2; leftPanel.add(lbl, gbc);
        cbTenSach = new JComboBox<>();
        cbTenSach.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cbTenSach.setPreferredSize(new Dimension(0, 42));
        gbc.gridy = 3; leftPanel.add(cbTenSach, gbc);

        addInput(leftPanel, "Mã sách tự động:", txtMaSachHienThi = new JTextField(), 4, gbc);
        txtMaSachHienThi.setEditable(false);
        txtMaSachHienThi.setBackground(new Color(236, 240, 241));

        addInput(leftPanel, "Số lượng nhập:", txtSoLuong = new JTextField(), 6, gbc);
        addInput(leftPanel, "Ngày nhập (Ngày/Tháng/Năm):", txtNgay = new JTextField(), 8, gbc);
        txtNgay.setText(guiDateStr.format(new java.util.Date()));

        JPanel pnlBtns = new JPanel(new GridLayout(1, 2, 12, 12));
        pnlBtns.setOpaque(false);
        btnThem = createBtn("XÁC NHẬN", new Color(40, 167, 69));
        btnMoi = createBtn("LÀM MỚI", new Color(108, 117, 125));
        pnlBtns.add(btnThem); pnlBtns.add(btnMoi);
        gbc.gridy = 10; gbc.insets = new Insets(30, 5, 0, 5);
        leftPanel.add(pnlBtns, gbc);

        // --- BÊN PHẢI: TÌM KIẾM & BẢNG ---
        JPanel rightPanel = new JPanel(new BorderLayout(0, 15));
        rightPanel.setOpaque(false);

        // Thanh Tìm Kiếm
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);
        
        txtTimKiem = new JTextField();
        txtTimKiem.setPreferredSize(new Dimension(0, 42));
        txtTimKiem.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        txtTimKiem.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(200, 200, 200)), new EmptyBorder(0, 15, 0, 15)));
        txtTimKiem.setToolTipText("Tìm theo tên sách hoặc ngày (yyyy-mm-dd)...");

        btnTimKiem = createBtn("TÌM KIẾM", new Color(41, 128, 185));
        btnTimKiem.setPreferredSize(new Dimension(130, 0));
        
        searchPanel.add(txtTimKiem, BorderLayout.CENTER);
        searchPanel.add(btnTimKiem, BorderLayout.EAST);

        // Bảng
        String[] cols = {"Mã PN", "Tên Sách", "Số Lượng", "Ngày Nhập"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        setupTableStyle();

        rightPanel.add(searchPanel, BorderLayout.NORTH);
        rightPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);

        loadComboboxSach();
        loadTable();
        addEvents();
    }

    private void setupTableStyle() {
        table.setRowHeight(60);
        TableColumnModel cm = table.getColumnModel();
        cm.getColumn(0).setPreferredWidth(100);
        cm.getColumn(1).setPreferredWidth(280); 
        cm.getColumn(2).setPreferredWidth(90);  
        cm.getColumn(3).setPreferredWidth(140); 

        MultiLineRenderer renderer = new MultiLineRenderer();
        for (int i = 0; i < table.getColumnCount(); i++) {
            cm.getColumn(i).setCellRenderer(renderer);
        }

        JTableHeader h = table.getTableHeader();
        h.setFont(new Font("Segoe UI", Font.BOLD, 16));
        h.setBackground(new Color(41, 128, 185));
        h.setForeground(Color.WHITE);
        h.setPreferredSize(new Dimension(0, 48));
    }

    private void loadComboboxSach() {
        cbTenSach.removeAllItems();
        mapSach.clear();
        List<String[]> list = nsDAO.getDanhSachSach();
        for (String[] s : list) {
            cbTenSach.addItem(s[1]); 
            mapSach.put(s[1], s[0]); 
        }
        if(cbTenSach.getItemCount() > 0) txtMaSachHienThi.setText(mapSach.get(cbTenSach.getSelectedItem()));
    }

    public void loadTable() {
        tableModel.setRowCount(0);
        List<Object[]> list = nsDAO.getAllPhieuNhapFull();
        for (Object[] row : list) {
            if (row[3] != null) row[3] = guiDateStr.format((java.util.Date) row[3]);
            tableModel.addRow(row);
        }
    }

    private void thucHienTimKiem() {
        String keyword = txtTimKiem.getText().trim();
        tableModel.setRowCount(0);
        List<Object[]> list = nsDAO.searchPhieuNhap(keyword);
        for (Object[] row : list) {
            if (row[3] != null) row[3] = guiDateStr.format((java.util.Date) row[3]);
            tableModel.addRow(row);
        }
    }

    private void addEvents() {
        cbTenSach.addActionListener(e -> {
            String selected = (String) cbTenSach.getSelectedItem();
            if(selected != null) txtMaSachHienThi.setText(mapSach.get(selected));
        });

        btnThem.addActionListener(e -> {
            try {
                String dbDate = dbDateStr.format(guiDateStr.parse(txtNgay.getText().trim()));
                if(nsDAO.themPhieuNhap(txtMaPN.getText().trim(), txtMaSachHienThi.getText(), 
                   Integer.parseInt(txtSoLuong.getText().trim()), dbDate)) {
                    loadTable();
                    JOptionPane.showMessageDialog(this, "Đã cập nhật kho hàng!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi định dạng ngày (dd/mm/yyyy) hoặc số lượng!");
            }
        });
        
        btnMoi.addActionListener(e -> {
            txtMaPN.setText(""); txtSoLuong.setText(""); txtTimKiem.setText("");
            txtNgay.setText(guiDateStr.format(new java.util.Date()));
            loadTable();
        });

        btnTimKiem.addActionListener(e -> thucHienTimKiem());
        txtTimKiem.addActionListener(e -> thucHienTimKiem()); // Nhấn Enter để tìm
    }

    // Các class phụ trợ (MultiLineRenderer, addInput, createBtn) giữ nguyên như code của bạn...
    class MultiLineRenderer extends JTextArea implements TableCellRenderer {
        public MultiLineRenderer() {
            setLineWrap(true); setWrapStyleWord(true); setOpaque(true);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setMargin(new Insets(10, 15, 10, 15));
        }
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            setText(v != null ? v.toString() : "");
            setBackground(s ? new Color(52, 152, 219) : (r % 2 == 0 ? Color.WHITE : new Color(245, 248, 250)));
            setForeground(s ? Color.WHITE : new Color(44, 62, 80));
            int width = t.getColumnModel().getColumn(c).getWidth();
            setSize(new Dimension(width, 1000));
            int prefHeight = getPreferredSize().height;
            if (t.getRowHeight(r) != prefHeight) {
                t.setRowHeight(r, Math.max(prefHeight, 60));
            }
            return this;
        }
    }

    private void addInput(JPanel p, String label, JTextField txt, int y, GridBagConstraints gbc) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        gbc.gridy = y; p.add(lbl, gbc);
        txt.setFont(new Font("Segoe UI", Font.BOLD, 14));
        txt.setPreferredSize(new Dimension(0, 40));
        gbc.gridy = y + 1; p.add(txt, gbc);
    }

    private JButton createBtn(String t, Color c) {
        JButton b = new JButton(t); b.setBackground(c); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14)); b.setFocusable(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }
}