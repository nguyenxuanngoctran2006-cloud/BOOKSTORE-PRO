package View;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import DAO.DoanhThuDAO;

public class DoanhThuPanel extends JPanel {
    private DoanhThuDAO dtDAO = new DoanhThuDAO();
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel lblTongDT;
    private DecimalFormat df = new DecimalFormat("#,###");
    private SimpleDateFormat sdfIn = new SimpleDateFormat("dd/MM/yyyy");
    private SimpleDateFormat sdfSql = new SimpleDateFormat("yyyy-MM-dd");
    
    private String currentCondition = "1=1";
    private List<String> currentParams = new ArrayList<>();
    private String currentView = "Hóa Đơn";

    public DoanhThuPanel() {
        // --- CẤU HÌNH PANEL CHÍNH (Đồng bộ SachPanel) ---
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(240, 245, 250)); 
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // --- 1. THANH ĐIỀU KHIỂN (Màu trắng, viền xám nhẹ) ---
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(210, 220, 230), 1), new EmptyBorder(15, 20, 15, 20)));

        JPanel leftTool = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        leftTool.setOpaque(false);
        
        JButton btnFilter = createBtn("XEM THỐNG KÊ", new Color(40, 167, 69)); 
        btnFilter.setPreferredSize(new Dimension(180, 35));
        
        String[] views = {"Hóa Đơn", "Theo Sách", "Theo Thể Loại", "Theo NXB"};
        JComboBox<String> cbView = new JComboBox<>(views);
        cbView.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cbView.setPreferredSize(new Dimension(140, 32));
        
        JLabel lblMode = new JLabel("CHẾ ĐỘ XEM:");
        lblMode.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        leftTool.add(btnFilter);
        leftTool.add(lblMode);
        leftTool.add(cbView);
        topPanel.add(leftTool, BorderLayout.WEST);

        // --- 2. BẢNG DỮ LIỆU ---
        tableModel = new DefaultTableModel();
        table = new JTable(tableModel);
        styleTable(table);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new LineBorder(new Color(210, 220, 230)));

        // --- 3. PHẦN TỔNG CỘNG (Quan trọng - Nằm ở SOUTH) ---
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false); // Để lộ nền xanh xám của panel chính
        
        lblTongDT = new JLabel("TỔNG CỘNG: 0 VNĐ");
        lblTongDT.setFont(new Font("Segoe UI", Font.BOLD, 30)); // Chữ siêu to
        lblTongDT.setForeground(new Color(46, 204, 113)); // Xanh sáng rực rỡ
        lblTongDT.setHorizontalAlignment(SwingConstants.RIGHT);
        lblTongDT.setBorder(new EmptyBorder(10, 0, 10, 10));
        
        bottomPanel.add(lblTongDT, BorderLayout.CENTER);

        // --- THÊM VÀO PANEL CHÍNH ---
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Sự kiện
        btnFilter.addActionListener(e -> showFilterDialog());
        cbView.addActionListener(e -> {
            currentView = cbView.getSelectedItem().toString();
            updateTable();
        });

        updateTable();
    }

    private void styleTable(JTable t) {
        JTableHeader header = t.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(new Color(41, 128, 185)); // Xanh đậm chuyên nghiệp
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 40));
        
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setFont(new Font("Segoe UI", Font.BOLD, 13)); // Chữ trong bảng đậm
                if (!isSelected) {
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(245, 248, 250));
                }
                return c;
            }
        });
        
        t.setRowHeight(40);
        t.setSelectionBackground(new Color(52, 152, 219));
    }

    private JButton createBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void updateTable() {
        tableModel.setRowCount(0);
        if (currentView.equals("Hóa Đơn")) {
            tableModel.setColumnIdentifiers(new String[]{"Mã Đơn", "Khách Hàng", "Ngày Mua", "Tổng Tiền"});
            for (Object[] r : dtDAO.getDanhSachHoaDon(currentCondition, currentParams)) 
                tableModel.addRow(new Object[]{r[0], r[1], sdfIn.format(r[2]), df.format(r[3])});
        } else {
            tableModel.setColumnIdentifiers(new String[]{"Phân Loại", "Số Lượng", "Doanh Thu"});
            String type = currentView.contains("Sách") ? "SACH" : (currentView.contains("Loại") ? "THELOAI" : "NXB");
            for (Object[] r : dtDAO.getThongKeNhom(type, currentCondition, currentParams)) 
                tableModel.addRow(new Object[]{r[0], r[1], df.format(r[2])});
        }
        lblTongDT.setText("TỔNG CỘNG: " + df.format(dtDAO.getTongDT(currentCondition, currentParams)) + " VNĐ");
    }

    private void showFilterDialog() {
        // Thêm lựa chọn Tháng và Năm vào mảng
        String[] opts = {"Theo Ngày", "Theo Tháng", "Theo Năm", "Khoảng Thời Gian", "Tất cả"};
        int choice = JOptionPane.showOptionDialog(this, "Chọn bộ lọc thống kê:", "Bộ lọc", 0, 3, null, opts, opts[0]);
        if (choice == -1) return;
        
        currentParams.clear();
        try {
            if (choice == 0) { // Theo Ngày
                String s = JOptionPane.showInputDialog(this, "Nhập ngày (dd/mm/yyyy):");
                if (s == null || s.isEmpty()) return;
                currentCondition = "DATE(NgayLap) = ?";
                currentParams.add(sdfSql.format(sdfIn.parse(s)));
                
            } else if (choice == 1) { // Theo Tháng (Mới)
                String m = JOptionPane.showInputDialog(this, "Nhập tháng (MM/yyyy):");
                if (m == null || m.isEmpty()) return;
                // Tách chuỗi để lấy tháng và năm
                String[] parts = m.split("/");
                currentCondition = "MONTH(NgayLap) = ? AND YEAR(NgayLap) = ?";
                currentParams.add(parts[0]); // Tháng
                currentParams.add(parts[1]); // Năm
                
            } else if (choice == 2) { // Theo Năm (Mới)
                String y = JOptionPane.showInputDialog(this, "Nhập năm (yyyy):");
                if (y == null || y.isEmpty()) return;
                currentCondition = "YEAR(NgayLap) = ?";
                currentParams.add(y);
                
            } else if (choice == 3) { // Khoảng Thời Gian
                JTextField f1 = new JTextField("01/01/2026");
                JTextField f2 = new JTextField("30/01/2026");
                Object[] msg = {"Từ ngày:", f1, "Đến ngày:", f2};
                if (JOptionPane.showConfirmDialog(this, msg, "Nhập khoảng thời gian", JOptionPane.OK_CANCEL_OPTION) != 0) return;
                currentCondition = "DATE(NgayLap) BETWEEN ? AND ?";
                currentParams.add(sdfSql.format(sdfIn.parse(f1.getText())));
                currentParams.add(sdfSql.format(sdfIn.parse(f2.getText())));
                
            } else { // Tất cả
                currentCondition = "1=1";
            }
            
            updateTable();
            
        } catch (Exception ex) { 
            JOptionPane.showMessageDialog(this, "Sai định dạng dữ liệu! Vui lòng kiểm tra lại."); 
        }
    }
}