package View;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.List;
import java.util.Map;
import DAO.TonKhoDAO;

public class TonKhoPanel extends JPanel {
    private TonKhoDAO tkDAO = new TonKhoDAO();
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel lblTongSoLuong, lblTongGiaTri;
    private DecimalFormat df = new DecimalFormat("#,### VNĐ");

    public TonKhoPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(25, 25, 25, 25));

        // --- 1. PHẦN THÔNG KÊ NHANH (CARDS) ---
        JPanel pnlHeader = new JPanel(new GridLayout(1, 2, 20, 0));
        pnlHeader.setOpaque(false);

        lblTongSoLuong = createStatCard(pnlHeader, "TỔNG SỐ LƯỢNG TỒN", "0 quyển", new Color(52, 152, 219));
        lblTongGiaTri = createStatCard(pnlHeader, "TỔNG GIÁ TRỊ KHO", "0 VNĐ", new Color(46, 204, 113));
        
        add(pnlHeader, BorderLayout.NORTH);

        // --- 2. BẢNG DỮ LIỆU ---
        String[] cols = {"Mã Sách", "Tên Sách", "Số Lượng", "Đơn Giá Nhập", "Thành Tiền Tồn"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        setupTableStyle();

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new LineBorder(new Color(230, 230, 230)));
        add(scrollPane, BorderLayout.CENTER);

        loadData();
    }

    private void loadData() {
        // Cập nhật thẻ thống kê
        Map<String, Double> stats = tkDAO.getThongKeTongQuan();
        lblTongSoLuong.setText(String.format("%.0f quyển", stats.getOrDefault("TongSL", 0.0)));
        lblTongGiaTri.setText(df.format(stats.getOrDefault("TongVon", 0.0)));

        // Đổ dữ liệu vào bảng
        tableModel.setRowCount(0);
        List<Object[]> data = tkDAO.getTatCaTonKho();
        for (Object[] row : data) {
            row[3] = df.format(row[3]); // Định dạng tiền cho đơn giá
            row[4] = df.format(row[4]); // Định dạng tiền cho thành tiền
            tableModel.addRow(row);
        }
    }

    private void setupTableStyle() {
        table.setRowHeight(60);
        TableColumnModel cm = table.getColumnModel();
        cm.getColumn(0).setPreferredWidth(100);
        cm.getColumn(1).setPreferredWidth(350); // Tên sách rộng nhất
        cm.getColumn(2).setPreferredWidth(100);
        cm.getColumn(3).setPreferredWidth(150);
        cm.getColumn(4).setPreferredWidth(180);

        // Renderer chữ đậm và tự xuống dòng
        MultiLineBoldRenderer renderer = new MultiLineBoldRenderer();
        for (int i = 0; i < table.getColumnCount(); i++) {
            cm.getColumn(i).setCellRenderer(renderer);
        }

        JTableHeader h = table.getTableHeader();
        h.setFont(new Font("Segoe UI", Font.BOLD, 16));
        h.setBackground(new Color(41, 128, 185));
        h.setForeground(Color.WHITE);
        h.setPreferredSize(new Dimension(0, 50));
    }

    // Hàm tạo thẻ thống kê xịn
    private JLabel createStatCard(JPanel parent, String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(new LineBorder(new Color(230, 230, 230), 1), new EmptyBorder(15, 20, 15, 20)));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitle.setForeground(new Color(127, 140, 141));

        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblValue.setForeground(color);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);
        parent.add(card);
        return lblValue;
    }

    // Renderer hoàn hảo: Chữ đậm + Xuống dòng + Cảnh báo hết hàng
    class MultiLineBoldRenderer extends JTextArea implements TableCellRenderer {
        public MultiLineBoldRenderer() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(true);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setMargin(new Insets(10, 15, 10, 15));
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            setText(v != null ? v.toString() : "");
            
            // Lấy số lượng để kiểm tra cảnh báo (cột index 2)
            int soLuong = Integer.parseInt(t.getValueAt(r, 2).toString());

            if (s) {
                setBackground(new Color(52, 152, 219));
                setForeground(Color.WHITE);
            } else {
                // TÔ MÀU ĐỎ NẾU SÁCH SẮP HẾT (< 5 quyển)
                if (soLuong < 5) {
                    setBackground(new Color(255, 235, 238));
                    setForeground(new Color(192, 57, 43));
                } else {
                    setBackground(r % 2 == 0 ? Color.WHITE : new Color(245, 248, 250));
                    setForeground(new Color(44, 62, 80));
                }
            }

            // Tự động tính toán chiều cao hàng
            int width = t.getColumnModel().getColumn(c).getWidth();
            setSize(new Dimension(width, 1000));
            int prefHeight = getPreferredSize().height;
            if (t.getRowHeight(r) != prefHeight) {
                t.setRowHeight(r, Math.max(prefHeight, 60));
            }
            return this;
        }
    }
}