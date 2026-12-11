package com.quanlykho.view;

import com.quanlykho.dao.AuthDAO;
import com.quanlykho.util.GiaoDienUngDung;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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
        setTitle("Đăng nhập | Quản lý kho giấy");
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

        JLabel brand = new JLabel("KHO GIẤY");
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
        return new LoginSlideshowPanel();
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

    private static class LoginSlideshowPanel extends JPanel {
        private static final String[] SLIDE_PATHS = {
            "/com/quanlykho/images/login-slide-1.png",
            "/com/quanlykho/images/login-slide-2.png",
            "/com/quanlykho/images/login-slide-3.png"
        };

        private final Image[] slides = new Image[SLIDE_PATHS.length];
        private final Timer slideTimer;
        private Timer fadeTimer;
        private int currentSlide;
        private int nextSlide = -1;
        private float fadeProgress;

        LoginSlideshowPanel() {
            setOpaque(true);
            setBackground(XANH_NEN);
            for (int i = 0; i < SLIDE_PATHS.length; i++) {
                var resource = LoginFrame.class.getResource(SLIDE_PATHS[i]);
                if (resource != null) {
                    slides[i] = new ImageIcon(resource).getImage();
                }
            }
            slideTimer = new Timer(4200, e -> chuyenAnhTiepTheo());
            slideTimer.setInitialDelay(2800);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    chonAnhTaiViTri(e.getX(), e.getY());
                }
            });
        }

        @Override
        public void addNotify() {
            super.addNotify();
            slideTimer.start();
        }

        @Override
        public void removeNotify() {
            slideTimer.stop();
            if (fadeTimer != null) {
                fadeTimer.stop();
                fadeTimer = null;
            }
            super.removeNotify();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            veAnh(g, slides[currentSlide], 1f);
            if (nextSlide >= 0) {
                veAnh(g, slides[nextSlide], fadeProgress);
            }
            g.setComposite(AlphaComposite.SrcOver);
            veThanhChiBao(g);
            g.dispose();
        }

        private void veAnh(Graphics2D g, Image image, float opacity) {
            if (image == null || getWidth() <= 0 || getHeight() <= 0) {
                return;
            }
            int imageWidth = image.getWidth(this);
            int imageHeight = image.getHeight(this);
            if (imageWidth <= 0 || imageHeight <= 0) {
                return;
            }
            double scale = Math.max(
                    getWidth() / (double) imageWidth,
                    getHeight() / (double) imageHeight
            );
            int width = (int) Math.ceil(imageWidth * scale);
            int height = (int) Math.ceil(imageHeight * scale);
            int x = (getWidth() - width) / 2;
            int y = (getHeight() - height) / 2;

            g.setComposite(AlphaComposite.SrcOver.derive(opacity));
            g.drawImage(image, x, y, width, height, this);
            g.setComposite(AlphaComposite.SrcOver);
        }

        private void veThanhChiBao(Graphics2D g) {
            int cellWidth = 26;
            int gap = 8;
            int totalWidth = SLIDE_PATHS.length * cellWidth
                    + (SLIDE_PATHS.length - 1) * gap;
            int startX = (getWidth() - totalWidth) / 2;
            int y = getHeight() - 22;

            for (int i = 0; i < SLIDE_PATHS.length; i++) {
                int barWidth = i == currentSlide ? cellWidth : 16;
                int x = startX + i * (cellWidth + gap) + (cellWidth - barWidth) / 2;
                g.setColor(i == currentSlide
                        ? new Color(55, 92, 68, 225)
                        : new Color(91, 121, 98, 145));
                g.fillRoundRect(x, y, barWidth, 4, 4, 4);
            }
        }

        private void chuyenAnhTiepTheo() {
            if (nextSlide >= 0 || SLIDE_PATHS.length < 2) {
                return;
            }
            nextSlide = (currentSlide + 1) % slides.length;
            fadeProgress = 0f;
            fadeTimer = new Timer(35, e -> {
                fadeProgress = Math.min(1f, fadeProgress + 0.08f);
                if (fadeProgress >= 1f) {
                    currentSlide = nextSlide;
                    nextSlide = -1;
                    fadeTimer.stop();
                    fadeTimer = null;
                }
                repaint();
            });
            fadeTimer.start();
            repaint();
        }

        private void chonAnhTaiViTri(int x, int y) {
            if (y < getHeight() - 42) {
                return;
            }
            int cellWidth = 26;
            int gap = 8;
            int totalWidth = SLIDE_PATHS.length * cellWidth
                    + (SLIDE_PATHS.length - 1) * gap;
            int startX = (getWidth() - totalWidth) / 2;
            for (int i = 0; i < SLIDE_PATHS.length; i++) {
                int left = startX + i * (cellWidth + gap);
                if (x >= left && x <= left + cellWidth) {
                    if (fadeTimer != null) {
                        fadeTimer.stop();
                        fadeTimer = null;
                    }
                    currentSlide = i;
                    nextSlide = -1;
                    fadeProgress = 0f;
                    slideTimer.restart();
                    repaint();
                    return;
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
