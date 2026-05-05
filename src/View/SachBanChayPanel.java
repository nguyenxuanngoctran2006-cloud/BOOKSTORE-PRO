package View;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import DAO.SachBanChayDAO;

public class SachBanChayPanel extends JPanel {
    private SachBanChayDAO sbcDAO = new SachBanChayDAO();
    private JTable table;
    private DefaultTableModel tableModel;
    private DecimalFormat df = new DecimalFormat("#,###");
    private SimpleDateFormat sdfIn = new SimpleDateFormat("dd/MM/yyyy");
    private SimpleDateFormat sdfSql = new SimpleDateFormat("yyyy-MM-dd");

    private String currentCondition = "1=1";
    private List<String> currentParams = new ArrayList<>();

    public SachBanChayPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(240, 245, 250));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // --- THANH CÔNG CỤ (Tiêu đề + Nút bấm) ---
        JPanel topWrapper = new JPanel(new BorderLayout(10, 10));
        topWrapper.setBackground(Color.WHITE);
        topWrapper.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(210, 220, 230), 1), 
            new EmptyBorder(15, 20, 15, 20)));

        // 1. Tiêu đề lớn
        JLabel lblTitle = new JLabel("TOP CÁC SÁCH BÁN CHẠY");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(41, 128, 185));
        topWrapper.add(lblTitle, BorderLayout.NORTH);

        // 2. Hàng nút bấm
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnPanel.setOpaque(false);

        JButton btnAll = createBtn("TẤT CẢ", new Color(44, 62, 80));
        JButton btnDay = createBtn("NGÀY", new Color(52, 152, 219));
        JButton btnMonth = createBtn("THÁNG", new Color(52, 152, 219));
        JButton btnYear = createBtn("NĂM", new Color(52, 152, 219)); // Thêm nút năm
        JButton btnRange = createBtn("KHOẢNG THỜI GIAN", new Color(230, 126, 34));

        btnPanel.add(btnAll);
        btnPanel.add(btnDay);
        btnPanel.add(btnMonth);
        btnPanel.add(btnYear);
        btnPanel.add(btnRange);
        
        topWrapper.add(btnPanel, BorderLayout.SOUTH);

        // --- BẢNG DỮ LIỆU ---
        tableModel = new DefaultTableModel(new String[]{"Mã Sách", "Tên Sách", "Số Lượng", "Doanh Thu (VNĐ)"}, 0);
        table = new JTable(tableModel);
        styleTable(table);

        add(topWrapper, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Sự kiện
        btnAll.addActionListener(e -> { 
            currentCondition = "1=1"; 
            currentParams.clear(); 
            loadData(); 
        });
        btnDay.addActionListener(e -> filterDay());
        btnMonth.addActionListener(e -> filterMonth());
        btnYear.addActionListener(e -> filterYear());
        btnRange.addActionListener(e -> filterRange());

        loadData();
    }

    private void filterDay() {
        String input = JOptionPane.showInputDialog(this, "Nhập ngày (dd/mm/yyyy):", sdfIn.format(new java.util.Date()));
        if (input != null && !input.isEmpty()) {
            try {
                currentCondition = "DATE(hd.NgayLap) = ?";
                currentParams.clear();
                currentParams.add(sdfSql.format(sdfIn.parse(input)));
                loadData();
            } catch (Exception e) { JOptionPane.showMessageDialog(this, "Sai định dạng ngày!"); }
        }
    }

    private void filterMonth() {
        String m = JOptionPane.showInputDialog(this, "Nhập tháng (1-12):");
        String y = JOptionPane.showInputDialog(this, "Nhập năm:", "2026");
        if (m != null && y != null) {
            currentCondition = "MONTH(hd.NgayLap) = ? AND YEAR(hd.NgayLap) = ?";
            currentParams.clear();
            currentParams.add(m); currentParams.add(y);
            loadData();
        }
    }
    
    private void filterYear() {
        String y = JOptionPane.showInputDialog(this, "Nhập năm:", "2026");
        if (y != null) {
            currentCondition = "YEAR(hd.NgayLap) = ?";
            currentParams.clear();
            currentParams.add(y);
            loadData();
        }
    }

    private void filterRange() {
        JTextField f1 = new JTextField("01/01/2026");
        JTextField f2 = new JTextField("31/12/2026");
        Object[] msg = {"Từ ngày:", f1, "Đến ngày:", f2};
        if (JOptionPane.showConfirmDialog(this, msg, "Lọc theo khoảng", 2) == 0) {
            try {
                currentCondition = "DATE(hd.NgayLap) BETWEEN ? AND ?";
                currentParams.clear();
                currentParams.add(sdfSql.format(sdfIn.parse(f1.getText())));
                currentParams.add(sdfSql.format(sdfIn.parse(f2.getText())));
                loadData();
            } catch (Exception e) { JOptionPane.showMessageDialog(this, "Sai ngày!"); }
        }
    }

    private void styleTable(JTable t) {
        t.setRowHeight(40);
        t.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        // Header
        JTableHeader h = t.getTableHeader();
        h.setBackground(new Color(41, 128, 185));
        h.setForeground(Color.WHITE);
        h.setFont(new Font("Segoe UI", Font.BOLD, 14));
        h.setPreferredSize(new Dimension(0, 40));

        // Căn chỉnh cột
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);

        t.getColumnModel().getColumn(0).setPreferredWidth(100); // Mã sách
        t.getColumnModel().getColumn(1).setPreferredWidth(350); // Tên sách
        
        t.getColumnModel().getColumn(2).setCellRenderer(centerRenderer); // Số lượng căn giữa
        t.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);  // Doanh thu căn phải
        
        // Hiệu ứng sọc dòng cho bảng
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(245, 248, 250));
                }
                // Căn chỉnh nội dung dựa theo cột
                if (column == 2) setHorizontalAlignment(JLabel.CENTER);
                else if (column == 3) setHorizontalAlignment(JLabel.RIGHT);
                else setHorizontalAlignment(JLabel.LEFT);
                
                return c;
            }
        });
    }

    private JButton createBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(140, 35));
        b.setBorder(new LineBorder(bg.darker(), 1));
        return b;
    }

    public void loadData() {
        tableModel.setRowCount(0);
        List<Object[]> data = sbcDAO.getTopSachBanChay(currentCondition, currentParams);
        for (Object[] r : data) {
            tableModel.addRow(new Object[]{ 
                r[0], // Mã
                r[1], // Tên
                r[2], // Số lượng (đã bỏ chữ "cuốn")
                df.format(r[3]) // Doanh thu
            });
        }
    }
}