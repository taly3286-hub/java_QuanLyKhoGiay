package com.quanlykho.view;

import com.quanlykho.util.Session;
import com.quanlykho.util.GiaoDienUngDung;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Cửa sổ chính với điều hướng cố định và nội dung thay đổi trong cùng khung. */
public class MainFrame extends JFrame {

    static {
        GiaoDienUngDung.caiDat();
    }

    private static final Color XANH_DAM_HON = new Color(42, 76, 53);
    private static final Color XANH_NHAT = new Color(220, 239, 223);
    private static final Color XANH_NUT = new Color(199, 225, 203);
    private static final Color NEN = new Color(242, 248, 243);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentDeck = new JPanel(cardLayout);
    private final Map<String, JPanel> pages = new LinkedHashMap<>();
    private final Map<String, Supplier<? extends JPanel>> pageFactories = new LinkedHashMap<>();
    private final Map<String, JButton> navigationButtons = new LinkedHashMap<>();
    private final JLabel lblTieuDe = new JLabel();
    private final JLabel lblMoTa = new JLabel();
    private String currentPage = "";

    public MainFrame() {
        setTitle("Quản lý kho giấy");
        setSize(1280, 760);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setPageFactories();
        setLayout(new BorderLayout());
        add(taoThanhBen(), BorderLayout.WEST);
        add(taoKhuVucChinh(), BorderLayout.CENTER);
        chuyenTrang("Tổng quan");
    }

    private void setPageFactories() {
        pageFactories.put("Tổng quan", DashboardPanel::new);
        pageFactories.put("Sản phẩm giấy", QuanLyGiay::new);
        pageFactories.put("Nhà cung cấp", QuanLyNhaCungCap::new);
        pageFactories.put("Nhập kho", QuanLyPhieuNhap::new);
        pageFactories.put("Xuất kho", QuanLyPhieuXuat::new);
        pageFactories.put("Tồn kho", QuanLyTonKho::new);
        pageFactories.put("Thống kê", QuanLyThongKe::new);
    }

    private JPanel taoThanhBen() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(new Color(226, 240, 227));
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBorder(new EmptyBorder(24, 14, 18, 14));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("QUẢN LÝ KHO GIẤY");
        brand.setIcon(taoLogoCongTy());
        brand.setIconTextGap(7);
        brand.setFont(new Font("Dialog", Font.BOLD, 13));
        brand.setForeground(XANH_DAM_HON);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.setBorder(new EmptyBorder(0, 0, 0, 0));
        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(30));

        JLabel section = new JLabel("CHỨC NĂNG");
        section.setFont(new Font("Dialog", Font.BOLD, 11));
        section.setForeground(new Color(105, 130, 109));
        section.setAlignmentX(Component.LEFT_ALIGNMENT);
        section.setBorder(new EmptyBorder(0, 10, 9, 0));
        sidebar.add(section);

        for (String name : pageFactories.keySet()) {
            JButton button = new JButton(name);
            Icon icon = taoBieuTuongChucNang(name);
            if (icon != null) {
                button.setIcon(icon);
                button.setIconTextGap(10);
            }
            button.setFont(new Font("Dialog", Font.PLAIN, 14));
            button.setForeground(XANH_DAM_HON);
            button.setBackground(new Color(226, 240, 227));
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setOpaque(true);
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            button.setPreferredSize(new Dimension(200, 44));
            button.setMargin(new Insets(0, 12, 0, 8));
            button.addActionListener(e -> chuyenTrang(name));
            navigationButtons.put(name, button);
            sidebar.add(button);
            sidebar.add(Box.createVerticalStrut(5));
        }

        sidebar.add(Box.createVerticalGlue());
        JLabel signedIn = new JLabel(Session.getHoTen() == null || Session.getHoTen().isBlank()
                ? Session.getTenDangNhap() : Session.getHoTen());
        signedIn.setFont(new Font("Dialog", Font.BOLD, 13));
        signedIn.setForeground(XANH_DAM_HON);
        signedIn.setAlignmentX(Component.LEFT_ALIGNMENT);
        signedIn.setBorder(new EmptyBorder(8, 10, 10, 0));
        sidebar.add(signedIn);

        JButton btnDangXuat = new JButton("Đăng xuất");
        btnDangXuat.setBackground(XANH_NUT);
        btnDangXuat.setForeground(XANH_DAM_HON);
        btnDangXuat.setFont(new Font("Dialog", Font.BOLD, 13));
        btnDangXuat.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnDangXuat.setPreferredSize(new Dimension(200, 38));
        btnDangXuat.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnDangXuat.setFocusPainted(false);
        btnDangXuat.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDangXuat.addActionListener(e -> dangXuat());
        sidebar.add(btnDangXuat);
        return sidebar;
    }

    private Icon taoLogoCongTy() {
        var resource = MainFrame.class.getResource("/com/quanlykho/icons/brand-mark.png");
        if (resource == null) {
            return null;
        }
        Image logo = new ImageIcon(resource).getImage();
        return new Icon() {
            @Override
            public void paintIcon(Component component, Graphics graphics, int x, int y) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g2.drawImage(logo, x, y, 36, 23, component);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 36;
            }

            @Override
            public int getIconHeight() {
                return 23;
            }
        };
    }

    private Icon taoBieuTuongChucNang(String tenTrang) {
        String tepBieuTuong = switch (tenTrang) {
            case "Sản phẩm giấy" -> "goods.png";
            case "Nhà cung cấp" -> "supplier.png";
            case "Nhập kho" -> "inbound.png";
            case "Xuất kho" -> "outbound.png";
            case "Tồn kho" -> "inventory.png";
            case "Thống kê" -> "reports.png";
            default -> null;
        };
        if (tepBieuTuong == null) {
            return null;
        }

        var resource = MainFrame.class.getResource("/com/quanlykho/icons/" + tepBieuTuong);
        if (resource == null) {
            return null;
        }

        ImageIcon image = new ImageIcon(resource);
        Image scaledImage = image.getImage().getScaledInstance(22, 22, Image.SCALE_SMOOTH);
        return new ImageIcon(scaledImage);
    }

    private JPanel taoKhuVucChinh() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(NEN);

        JPanel topbar = new JPanel(new BorderLayout(16, 0));
        topbar.setBackground(Color.WHITE);
        topbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(224, 235, 225)),
                new EmptyBorder(13, 24, 13, 22)
        ));

        JPanel labels = new JPanel();
        labels.setOpaque(false);
        labels.setLayout(new BoxLayout(labels, BoxLayout.Y_AXIS));
        lblTieuDe.setFont(new Font("Dialog", Font.BOLD, 20));
        lblTieuDe.setForeground(XANH_DAM_HON);
        lblMoTa.setFont(new Font("Dialog", Font.PLAIN, 12));
        lblMoTa.setForeground(new Color(106, 124, 109));
        labels.add(lblTieuDe);
        labels.add(Box.createVerticalStrut(3));
        labels.add(lblMoTa);

        JButton btnLamMoi = new JButton("Làm mới");
        btnLamMoi.setBackground(XANH_NUT);
        btnLamMoi.setForeground(XANH_DAM_HON);
        btnLamMoi.setFont(new Font("Dialog", Font.BOLD, 12));
        btnLamMoi.setPreferredSize(new Dimension(100, 38));
        btnLamMoi.setFocusPainted(false);
        btnLamMoi.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLamMoi.addActionListener(e -> lamMoiTrangHienTai());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(btnLamMoi);

        topbar.add(labels, BorderLayout.WEST);
        topbar.add(actions, BorderLayout.EAST);

        contentDeck.setBackground(NEN);
        root.add(topbar, BorderLayout.NORTH);
        root.add(contentDeck, BorderLayout.CENTER);
        return root;
    }

    private void chuyenTrang(String name) {
        JPanel page = pages.get(name);
        boolean daTaoMoi = page == null;
        if (page == null) {
            Supplier<? extends JPanel> factory = pageFactories.get(name);
            if (factory == null) {
                return;
            }
            page = factory.get();
            pages.put(name, page);
            contentDeck.add(page, name);
        }

        cardLayout.show(contentDeck, name);
        currentPage = name;
        lblTieuDe.setText(name);
        lblMoTa.setText(moTaTrang(name));
        navigationButtons.forEach((pageName, button) -> {
            boolean selected = pageName.equals(name);
            button.setBackground(selected ? XANH_NHAT : new Color(226, 240, 227));
            button.setFont(new Font("Dialog", selected ? Font.BOLD : Font.PLAIN, 14));
        });
        if (!daTaoMoi) {
            lamMoiTrangHienTai();
        }
    }

    private String moTaTrang(String name) {
        return switch (name) {
            case "Tổng quan" -> "Số liệu kho và danh sách sản phẩm giấy hiện có";
            case "Sản phẩm giấy" -> "Tìm kiếm, thêm và cập nhật sản phẩm giấy";
            case "Nhà cung cấp" -> "Quản lý thông tin nhà cung cấp";
            case "Nhập kho" -> "Lập phiếu nhập và cập nhật số lượng tồn";
            case "Xuất kho" -> "Lập phiếu xuất và cập nhật số lượng tồn";
            case "Tồn kho" -> "Theo dõi số lượng giấy sắp hết";
            case "Thống kê" -> "Báo cáo nhập, xuất và giá trị tồn kho";
            default -> "";
        };
    }

    private void lamMoiTrangHienTai() {
        JPanel page = pages.get(currentPage);
        if (page instanceof DashboardPanel panel) panel.refreshData();
        else if (page instanceof QuanLyGiay panel) panel.refreshData();
        else if (page instanceof QuanLyNhaCungCap panel) panel.refreshData();
        else if (page instanceof QuanLyPhieuNhap panel) panel.refreshData();
        else if (page instanceof QuanLyPhieuXuat panel) panel.refreshData();
        else if (page instanceof QuanLyTonKho panel) panel.refreshData();
        else if (page instanceof QuanLyThongKe panel) panel.refreshData();
    }

    private void dangXuat() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn đăng xuất?",
                "Xác nhận đăng xuất",
                JOptionPane.YES_NO_OPTION
        );
        if (choice == JOptionPane.YES_OPTION) {
            Session.clear();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
