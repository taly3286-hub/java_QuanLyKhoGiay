package com.quanlykho.view;

import com.quanlykho.dao.AuthDAO;
import com.quanlykho.util.GiaoDienUngDung;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class LoginFrame extends JFrame {

    static {
        GiaoDienUngDung.caiDat();
    }

    private static final Color XANH_DAM = new Color(55, 92, 68);
    private static final Color XANH_PASTEL = new Color(174, 216, 181);
    private static final Color XANH_NEN = new Color(235, 246, 236);

    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final AuthDAO authDAO = new AuthDAO();

    public LoginFrame() {
        setTitle("Đăng nhập | Quản lý kho hàng");
        setSize(940, 600);
        setMinimumSize(new Dimension(900, 570));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel page = new JPanel(new GridBagLayout());
        page.setBackground(XANH_NEN);

        JPanel card = new JPanel(new GridLayout(1, 2, 0, 0));
        card.setPreferredSize(new Dimension(850, 510));
        card.setBorder(BorderFactory.createLineBorder(new Color(222, 235, 224), 1, true));
        card.add(createFormPanel());
        card.add(createArtworkPanel());
        page.add(card);
        setContentPane(page);
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(54, 52, 42, 52));

        JLabel brand = new JLabel("KHO HÀNG");
        brand.setFont(new Font("Dialog", Font.BOLD, 13));
        brand.setForeground(new Color(107, 157, 117));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("Đăng nhập");
        title.setFont(new Font("Dialog", Font.BOLD, 30));
        title.setForeground(XANH_DAM);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Vui lòng đăng nhập để tiếp tục");
        subtitle.setFont(new Font("Dialog", Font.PLAIN, 14));
        subtitle.setForeground(new Color(112, 126, 115));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        styleField(txtUsername);
        styleField(txtPassword);
        txtUsername.setToolTipText("Nhập tên tài khoản");
        txtPassword.setToolTipText("Nhập mật khẩu");

        JButton btnLogin = new JButton("Đăng nhập");
        btnLogin.setFont(new Font("Dialog", Font.BOLD, 15));
        btnLogin.setForeground(XANH_DAM);
        btnLogin.setBackground(XANH_PASTEL);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.addActionListener(e -> login());
        txtUsername.addActionListener(e -> txtPassword.requestFocusInWindow());
        txtPassword.addActionListener(e -> login());
        getRootPane().setDefaultButton(btnLogin);

        panel.add(Box.createVerticalGlue());
        panel.add(brand);
        panel.add(Box.createVerticalStrut(12));
        panel.add(title);
        panel.add(Box.createVerticalStrut(8));
        panel.add(subtitle);
        panel.add(Box.createVerticalStrut(38));
        addField(panel, "Tài khoản", txtUsername);
        panel.add(Box.createVerticalStrut(20));
        addField(panel, "Mật khẩu", txtPassword);
        panel.add(Box.createVerticalStrut(30));
        panel.add(btnLogin);
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private JPanel createArtworkPanel() {
        JPanel panel = new PaperArtworkPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(44, 32, 38, 32));

        JLabel title = new JLabel("Quản lý kho hàng");
        title.setFont(new Font("Dialog", Font.BOLD, 23));
        title.setForeground(XANH_DAM);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Gọn gàng trong từng quy trình");
        subtitle.setFont(new Font("Dialog", Font.PLAIN, 14));
        subtitle.setForeground(new Color(91, 121, 98));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(Box.createVerticalGlue());
        panel.add(title);
        panel.add(Box.createVerticalStrut(8));
        panel.add(subtitle);
        panel.add(Box.createVerticalGlue());
        return panel;
    }

    private void addField(JPanel panel, String labelText, JTextField field) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Dialog", Font.BOLD, 14));
        label.setForeground(new Color(54, 72, 58));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setFont(new Font("Dialog", Font.PLAIN, 15));
        field.setPreferredSize(new Dimension(300, 44));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.putClientProperty("JComponent.roundRect", true);

        panel.add(label);
        panel.add(Box.createVerticalStrut(8));
        panel.add(field);
    }

    private void styleField(JTextField field) {
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(216, 230, 218), 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));
    }

    private void login() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Vui lòng nhập tài khoản và mật khẩu.",
                    "Thiếu thông tin",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (authDAO.login(username, password)) {
            new MainFrame().setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Tài khoản hoặc mật khẩu chưa chính xác.",
                    "Không thể đăng nhập",
                    JOptionPane.ERROR_MESSAGE
            );
            txtPassword.setText("");
            txtPassword.requestFocusInWindow();
        }
    }

    private static class PaperArtworkPanel extends JPanel {
        PaperArtworkPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setPaint(new GradientPaint(0, 0, new Color(225, 241, 226),
                    getWidth(), getHeight(), new Color(190, 222, 195)));
            g.fillRect(0, 0, getWidth(), getHeight());

            g.setColor(new Color(255, 255, 255, 105));
            g.fillOval(getWidth() - 125, 30, 150, 150);
            g.fillOval(-60, getHeight() - 150, 155, 155);

            int x = (getWidth() - 190) / 2;
            int y = (getHeight() - 170) / 2 - 14;
            g.setColor(new Color(73, 115, 80, 35));
            g.fill(new RoundRectangle2D.Float(x + 8, y + 14, 184, 150, 18, 18));

            AffineTransform original = g.getTransform();
            g.rotate(Math.toRadians(-5), getWidth() / 2.0, getHeight() / 2.0);
            g.setColor(new Color(247, 251, 247));
            g.fill(new RoundRectangle2D.Float(x + 18, y + 12, 158, 132, 12, 12));
            g.setColor(new Color(172, 207, 177));
            g.setStroke(new BasicStroke(2f));
            g.draw(new RoundRectangle2D.Float(x + 18, y + 12, 158, 132, 12, 12));
            g.setColor(new Color(119, 166, 127));
            g.fill(new RoundRectangle2D.Float(x + 39, y + 39, 116, 9, 5, 5));
            g.fill(new RoundRectangle2D.Float(x + 39, y + 62, 94, 7, 4, 4));
            g.fill(new RoundRectangle2D.Float(x + 39, y + 82, 108, 7, 4, 4));
            g.setColor(new Color(203, 228, 206));
            g.fill(new RoundRectangle2D.Float(x + 39, y + 105, 74, 7, 4, 4));
            g.setTransform(original);
            g.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
