package View;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;
import DAO.SapHetDAO;

public class SapHetPanel extends JPanel {
    private SapHetDAO shDAO = new SapHetDAO();
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel lblCanhBao;
    private int nguongToiThieu = 10; // Ngưỡng để cảnh báo sắp hết

    public SapHetPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(25, 25, 25, 25));

        // --- 1. THANH CẢNH BÁO (HEADER) ---
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(new Color(231, 76, 60)); // Màu đỏ cảnh báo
        pnlHeader.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        lblCanhBao = new JLabel("DANH SÁCH SÁCH CẦN NHẬP THÊM GẤP (TỒN KHO < " + nguongToiThieu + ")");
        lblCanhBao.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblCanhBao.setForeground(Color.WHITE);
        lblCanhBao.setIcon(UIManager.getIcon("OptionPane.warningIcon"));
        
        pnlHeader.add(lblCanhBao, BorderLayout.WEST);
        add(pnlHeader, BorderLayout.NORTH);

        // --- 2. BẢNG DỮ LIỆU ---
        String[] cols = {"Mã Sách", "Tên Sách", "Số Lượng Hiện Tại", "Tình Trạng"};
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
        tableModel.setRowCount(0);
        List<Object[]> data = shDAO.getDanhSachSapHet(nguongToiThieu);
        
        for (Object[] row : data) {
            Object[] fullRow = new Object[4];
            fullRow[0] = row[0]; // MaSach
            fullRow[1] = row[1]; // TenSach
            fullRow[2] = row[2]; // SoLuong
            
            int sl = (int) row[2];
            if (sl == 0) fullRow[3] = "HẾT HÀNG";
            else if (sl <= 5) fullRow[3] = "CỰC THẤP";
            else fullRow[3] = "SẮP HẾT";
            
            tableModel.addRow(fullRow);
        }
        
        // Cập nhật số lượng đầu mục sách sắp hết lên tiêu đề
        lblCanhBao.setText("CẦN NHẬP THÊM GẤP: " + data.size() + " ĐẦU SÁCH (TỒN KHO < " + nguongToiThieu + ")");
    }

    private void setupTableStyle() {
        table.setRowHeight(65);
        TableColumnModel cm = table.getColumnModel();
        cm.getColumn(0).setPreferredWidth(120);
        cm.getColumn(1).setPreferredWidth(450); // Ưu tiên tên sách rộng để xuống dòng
        cm.getColumn(2).setPreferredWidth(150);
        cm.getColumn(3).setPreferredWidth(150);

        // Renderer chữ đậm + Tự xuống dòng + Màu sắc tình trạng
        MultiLineAlertRenderer renderer = new MultiLineAlertRenderer();
        for (int i = 0; i < table.getColumnCount(); i++) {
            cm.getColumn(i).setCellRenderer(renderer);
        }

        JTableHeader h = table.getTableHeader();
        h.setFont(new Font("Segoe UI", Font.BOLD, 16));
        h.setBackground(new Color(52, 73, 94));
        h.setForeground(Color.WHITE);
        h.setPreferredSize(new Dimension(0, 50));
    }

    class MultiLineAlertRenderer extends JTextArea implements TableCellRenderer {
        public MultiLineAlertRenderer() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(true);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setMargin(new Insets(12, 15, 12, 15));
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            setText(v != null ? v.toString() : "");
            
            // Mặc định màu nền
            if (s) {
                setBackground(new Color(52, 152, 219));
                setForeground(Color.WHITE);
            } else {
                setBackground(r % 2 == 0 ? Color.WHITE : new Color(245, 248, 250));
                setForeground(new Color(44, 62, 80));
                
                // Tô màu riêng cho cột "Tình Trạng" (index 3)
                if (c == 3) {
                    String status = v.toString();
                    if (status.equals("HẾT HÀNG")) setForeground(Color.RED);
                    else if (status.equals("CỰC THẤP")) setForeground(new Color(230, 126, 34));
                }
            }

            // Tính toán chiều cao hàng tự động
            int width = t.getColumnModel().getColumn(c).getWidth();
            setSize(new Dimension(width, 1000));
            int prefHeight = getPreferredSize().height;
            if (t.getRowHeight(r) != prefHeight) {
                t.setRowHeight(r, Math.max(prefHeight, 65));
            }
            return this;
        }
    }
}