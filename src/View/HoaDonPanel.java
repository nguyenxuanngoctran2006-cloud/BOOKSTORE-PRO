package View;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Collections;
import DAO.HoaDonDAO;

public class HoaDonPanel extends JPanel {
    private HoaDonDAO hdDAO = new HoaDonDAO();
    private JTable tblHD, tblCT;
    private DefaultTableModel modelHD, modelCT;
    private JTextField txtSearch;
    private DecimalFormat df = new DecimalFormat("#,###");
    // CHỈNH TẠI ĐÂY: Bỏ HH:mm để không hiện giờ nữa
    private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy"); 

    public HoaDonPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 247, 250));
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // --- THANH TÌM KIẾM ---
        JPanel pnlSearch = new JPanel(new BorderLayout(10, 10));
        pnlSearch.setOpaque(false);
        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(0, 35));
        JLabel lblSearch = new JLabel(" Tìm kiếm (Tên khách/Ngày): ");
        lblSearch.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        pnlSearch.add(lblSearch, BorderLayout.WEST);
        pnlSearch.add(txtSearch, BorderLayout.CENTER);
        add(pnlSearch, BorderLayout.NORTH);

        // --- PANEL CHÍNH ---
        JPanel pnlMain = new JPanel(new GridLayout(2, 1, 10, 10));
        pnlMain.setOpaque(false);

        // BẢNG TRÊN: DANH SÁCH HÓA ĐƠN
        modelHD = new DefaultTableModel(new String[]{"Mã HD", "Khách Hàng", "Ngày Lập", "Tổng Tiền (VNĐ)"}, 0);
        tblHD = new JTable(modelHD);
        setupTableStyle(tblHD);
        
        JPanel pnlTop = new JPanel(new BorderLayout());
        // Màu xanh đồng bộ (0, 102, 204)
        pnlTop.setBorder(new TitledBorder(new LineBorder(new Color(200, 200, 200)), " DANH SÁCH HÓA ĐƠN ĐÃ XUẤT ", 0, 0, new Font("Segoe UI", Font.BOLD, 14), new Color(0, 102, 204)));
        pnlTop.add(new JScrollPane(tblHD));

        // BẢNG DƯỚI: CHI TIẾT
        modelCT = new DefaultTableModel(new String[]{"Mã Sách", "Tên Sách", "Số Lượng", "Đơn Giá", "Thành Tiền"}, 0);
        tblCT = new JTable(modelCT);
        setupTableStyle(tblCT);
        
        JPanel pnlBottom = new JPanel(new BorderLayout());
        pnlBottom.setBorder(new TitledBorder(new LineBorder(new Color(200, 200, 200)), " CHI TIẾT MẶT HÀNG TRONG HÓA ĐƠN ", 0, 0, new Font("Segoe UI", Font.BOLD, 14), new Color(0, 102, 204)));
        pnlBottom.add(new JScrollPane(tblCT));

        pnlMain.add(pnlTop);
        pnlMain.add(pnlBottom);
        add(pnlMain, BorderLayout.CENTER);

        // --- SỰ KIỆN ---
        tblHD.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int r = tblHD.getSelectedRow();
                if (r != -1) loadChiTiet(tblHD.getValueAt(r, 0).toString());
            }
        });

        txtSearch.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { loadHoaDon(); }
        });

        loadHoaDon();
    }

    public void loadHoaDon() {
        modelHD.setRowCount(0);
        String find = txtSearch.getText().toLowerCase().trim();
        List<Object[]> data = hdDAO.getAllHoaDon();

        // Sắp xếp mã HD từ cao xuống thấp (HD005 -> HD001)
        data.sort((a, b) -> b[0].toString().compareTo(a[0].toString()));

        for (Object[] r : data) {
            String tenKH = r[1].toString().toLowerCase();
            String ngay = sdf.format(r[2]);
            
            // Tìm theo tên khách hoặc ngày (dd/MM/yyyy)
            if (tenKH.contains(find) || ngay.contains(find)) {
                modelHD.addRow(new Object[]{r[0], r[1], ngay, df.format(r[3])});
            }
        }
    }

    private void loadChiTiet(String maHD) {
        modelCT.setRowCount(0);
        for (Object[] r : hdDAO.getChiTiet(maHD)) {
            modelCT.addRow(new Object[]{r[0], r[1], r[2], df.format(r[3]), df.format(r[4])});
        }
    }

    private void setupTableStyle(JTable t) {
        t.setRowHeight(40);
        JTableHeader h = t.getTableHeader();
        h.setFont(new Font("Segoe UI", Font.BOLD, 13));
        h.setBackground(new Color(0, 102, 204)); // Màu xanh Header bảng
        h.setForeground(Color.WHITE);
        
        // Căn giữa nội dung cho các cột Mã và SL cho đẹp
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        t.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        
        t.getColumnModel().getColumn(0).setPreferredWidth(80);
        t.getColumnModel().getColumn(1).setPreferredWidth(200);
        t.getColumnModel().getColumn(2).setPreferredWidth(150);
    }
}