package View;

import DAO.TaiKhoanDAO;
import javax.swing.JOptionPane;
import java.awt.Color;
import java.awt.Component;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;

public class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTextField txtname; // Ô trên: Hiện chữ
    private JPasswordField txtpassword; // Ô dưới: Bị ẩn

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                LoginFrame frame = new LoginFrame();
                frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public LoginFrame() {
        setTitle("Hệ Thống Đăng Nhập");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 450);
        setLocationRelativeTo(null);
        
        contentPane = new JPanel();
        contentPane.setBackground(Color.WHITE); 
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        // Tiêu đề
        JLabel lblTitle = new JLabel("ĐĂNG NHẬP");
        lblTitle.setForeground(new Color(13, 110, 253)); // Màu xanh dương
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setBounds(50, 30, 300, 40);
        contentPane.add(lblTitle);

        // Ô nhập Username (Hiện chữ)
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblUser.setBounds(55, 90, 200, 20);
        contentPane.add(lblUser);
        
        txtname = new JTextField(); 
        txtname.setBounds(50, 115, 300, 45);
        txtname.setBorder(new RoundedBorder(15, new Color(200, 200, 200)));
        contentPane.add(txtname);

        // Ô nhập Mật khẩu (Bị ẩn - nằm ở dưới)
        JLabel lblPass = new JLabel("Mật khẩu");
        lblPass.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblPass.setBounds(55, 175, 200, 20);
        contentPane.add(lblPass);

        txtpassword = new JPasswordField();
        txtpassword.setBounds(50, 200, 300, 45);
        txtpassword.setBorder(new RoundedBorder(15, new Color(200, 200, 200)));
        contentPane.add(txtpassword);

        // Nút Đăng nhập - Màu Xanh Dương
        JButton btnLogin = new JButton("ĐĂNG NHẬP");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setBackground(new Color(13, 110, 253)); // Màu xanh Blue hiện đại
        btnLogin.setBounds(50, 280, 300, 45);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        
        // Bo tròn nút bấm
        btnLogin.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, javax.swing.JComponent c) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(c.getBackground());
                g2d.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 20, 20);
                super.paint(g2d, c);
                g2d.dispose();
            }
        });
        contentPane.add(btnLogin);

        btnLogin.addActionListener(e -> {
            String username = txtname.getText().trim();
            String password = new String(txtpassword.getPassword());

            // Kiểm tra rỗng
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!");
                return;
            }

            TaiKhoanDAO dao = new TaiKhoanDAO();
            // Gọi hàm trả về mảng String {MaNV, ChucVu}
            String[] info = dao.dangNhapHieuQua(username, password);

            if (info != null) {
                String maNV = info[0];
                String chucVu = info[1];

                JOptionPane.showMessageDialog(null, "Đăng nhập thành công!\nChào mừng " + chucVu + ": " + maNV);

                dispose(); // Đóng form login

                // TRUYỀN DỮ LIỆU SANG MAINFRAME
                MainFrame mainFrame = new MainFrame(maNV, chucVu);
                mainFrame.setVisible(true);

            } else {
                JOptionPane.showMessageDialog(null, "Sai tài khoản hoặc mật khẩu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    // Class vẽ viền bo tròn
    class RoundedBorder extends AbstractBorder {
        private int radius;
        private Color color;

        RoundedBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(color);
            g2d.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2d.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(4, 15, 4, 15);
        }
    }
}