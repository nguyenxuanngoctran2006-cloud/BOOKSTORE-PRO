package View;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JPanel mainView;
    private JPanel sidebar;
    
    private final Color primaryColor = new Color(13, 110, 253);  
    private final Color hoverColor = new Color(60, 141, 255);    
    private final Color selectedColor = new Color(0, 80, 200);   
    private final int sidebarWidth = 260; 

    private JButton lastSelectedButton = null; 
    private String currentMaNV;
    private String currentChucVu;

    public MainFrame(String maNV, String chucVu) {
        this.currentMaNV = maNV;
        this.currentChucVu = chucVu;

        setTitle("HỆ THỐNG QUẢN LÝ NHÀ SÁCH - [" + chucVu + ": " + maNV + "]");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1300, 850); // Tăng nhẹ chiều rộng để bảng hiển thị thoải mái hơn
        setLocationRelativeTo(null);

        contentPane = new JPanel();
        contentPane.setBackground(Color.WHITE);
        contentPane.setLayout(new BorderLayout(0, 0));
        setContentPane(contentPane);

        // --- 1. SIDEBAR ---
        sidebar = new JPanel();
        sidebar.setBackground(primaryColor);
        sidebar.setPreferredSize(new Dimension(sidebarWidth, 700));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(30, 0, 30, 0)); 
        contentPane.add(sidebar, BorderLayout.WEST);

        setupLogo();
        setupMenuByRole(); 
        setupLogout();

        // --- 2. MAIN VIEW ---
        mainView = new JPanel();
        mainView.setBackground(new Color(245, 247, 250));
        mainView.setLayout(new BorderLayout());
        contentPane.add(mainView, BorderLayout.CENTER);
        
        showWelcomeScreen();
    }

    private void setupLogo() {
        JLabel lblLogo = new JLabel("BOOKSTORE PRO");
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT); 
        lblLogo.setBorder(new EmptyBorder(0, 0, 40, 0));
        sidebar.add(lblLogo);
    }

    private void setupMenuByRole() {
        String cv = currentChucVu.toLowerCase();
        List<String> menus = new ArrayList<>();

        if (cv.contains("admin") || cv.contains("quản lý")) {
            menus.add("Bán hàng");
            menus.add("Hóa đơn"); // Xem lịch sử
            menus.add("Tồn kho");
            menus.add("Quản lý sách");
            menus.add("Thể loại");
            menus.add("Nhà xuất bản");
            menus.add("Khách hàng");
            menus.add("Nhân viên");
            menus.add("Nhập sách");
            menus.add("Doanh thu");
            menus.add("Sách sắp hết");
            menus.add("Sách bán chạy");
        } 
        else if (cv.contains("nhân viên bán hàng")) {
            menus.add("Bán hàng");
            menus.add("Sách bán chạy");
            menus.add("Hóa đơn"); 
            menus.add("Khách hàng");
            menus.add("Tồn kho");
            menus.add("Sách sắp hết");
        }
        else if (cv.contains("kho")) {
            menus.add("Nhập sách");
            menus.add("Quản lý sách");
            menus.add("Tồn kho");
            menus.add("Thể loại");
            menus.add("Nhà xuất bản");
        }

        for (String item : menus) {
            JButton btn = createMenuButton(item, Color.WHITE);
            btn.addActionListener(e -> {
                updateSelectedButton(btn);
                handleMenuTransition(item); 
            });
            sidebar.add(btn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        }
    }

    private void handleMenuTransition(String menuName) {
        mainView.removeAll();
        
        switch (menuName) {
            case "Bán hàng": 
                // Truyền currentMaNV vào để đúng với constructor của BanHangPanel
                mainView.add(new BanHangPanel(currentMaNV), BorderLayout.CENTER); 
                break;
                
            case "Hóa đơn":
                // HoaDonPanel không cần tham số nên giữ nguyên
                HoaDonPanel hdp = new HoaDonPanel();
                hdp.loadHoaDon(); 
                mainView.add(hdp, BorderLayout.CENTER);
                break;

            case "Quản lý sách": mainView.add(new SachPanel(), BorderLayout.CENTER); break;
            case "Thể loại": mainView.add(new TheLoaiPanel(), BorderLayout.CENTER); break;
            case "Nhà xuất bản": mainView.add(new NXBPanel(), BorderLayout.CENTER); break;
            case "Khách hàng": mainView.add(new KhachHangPanel(), BorderLayout.CENTER); break;
            case "Nhân viên": mainView.add(new NhanVienPanel(), BorderLayout.CENTER); break;
            case "Nhập sách": mainView.add(new NhapSachPanel(), BorderLayout.CENTER); break;
            case "Tồn kho": mainView.add(new TonKhoPanel(), BorderLayout.CENTER); break;
            case "Doanh thu": mainView.add(new DoanhThuPanel(), BorderLayout.CENTER); break;
            case "Sách sắp hết": mainView.add(new SapHetPanel(), BorderLayout.CENTER); break;
            case "Sách bán chạy": mainView.add(new SachBanChayPanel(), BorderLayout.CENTER); break;
            default: showWelcomeScreen(); break;
        }
        
        mainView.revalidate();
        mainView.repaint();
    }
    private void setupLogout() {
        sidebar.add(Box.createVerticalGlue());
        JButton btnLogout = createMenuButton("Đăng xuất", new Color(255, 100, 100));
        btnLogout.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Bạn muốn đăng xuất?", "Xác nhận", JOptionPane.YES_NO_OPTION) == 0) {
                dispose();
                // new LoginForm().setVisible(true); // Mở lại form đăng nhập nếu có
            }
        });
        sidebar.add(btnLogout);
        sidebar.add(Box.createRigidArea(new Dimension(0, 20)));
    }

    private void showWelcomeScreen() {
        mainView.removeAll();
        JPanel pnlWelcome = new JPanel(new GridBagLayout());
        pnlWelcome.setOpaque(false);
        
        JLabel lblTitle = new JLabel("XIN CHÀO, " + currentChucVu.toUpperCase());
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 32));
        
        JLabel lblHint = new JLabel("Vui lòng chọn chức năng từ Sidebar để bắt đầu");
        lblHint.setFont(new Font("Segoe UI", Font.ITALIC, 18));
        lblHint.setForeground(Color.GRAY);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; pnlWelcome.add(lblTitle, gbc);
        gbc.gridy = 1; gbc.insets = new Insets(10,0,0,0); pnlWelcome.add(lblHint, gbc);

        mainView.add(pnlWelcome, BorderLayout.CENTER);
        mainView.revalidate();
        mainView.repaint();
    }

    private void updateSelectedButton(JButton clickedButton) {
        if (lastSelectedButton != null) {
            lastSelectedButton.setBackground(primaryColor);
            lastSelectedButton.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        }
        clickedButton.setBackground(selectedColor);
        clickedButton.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lastSelectedButton = clickedButton;
    }

    private JButton createMenuButton(String text, Color textColor) {
        JButton btn = new JButton("  " + text);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(sidebarWidth - 20, 48)); 
        btn.setPreferredSize(new Dimension(sidebarWidth - 20, 48));
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 17)); 
        btn.setForeground(textColor);
        btn.setBackground(primaryColor);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (btn != lastSelectedButton) btn.setBackground(hoverColor);
            }
            public void mouseExited(MouseEvent e) {
                if (btn != lastSelectedButton) btn.setBackground(primaryColor);
                else btn.setBackground(selectedColor);
            }
        });
        return btn;
    }
}