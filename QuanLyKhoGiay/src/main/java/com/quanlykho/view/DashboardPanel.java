package com.quanlykho.view;

import com.quanlykho.connection.DBConnection;
import com.quanlykho.dao.GiayDAO;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;

/** Dashboard tổng quan với số liệu và danh sách giấy lấy từ MySQL. */
public class DashboardPanel extends JPanel {

    private static final Color XANH_DAM = new Color(55, 92, 68);
    private static final Color XANH_NEN = new Color(242, 248, 243);
    private static final Color XANH_NHAT = new Color(220, 239, 223);

    private final GiayDAO giayDAO = new GiayDAO();
    private final JTextField txtTimKiem = new JTextField(22);
    private final JTable table = new JTable();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Mã giấy", "Tên giấy", "Loại giấy", "Đơn vị tính",
                "Số lượng tồn", "Tồn tối thiểu", "Đơn giá"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JLabel lblTrangThai = new JLabel(" ");
    private final JLabel lblSanPham = new JLabel("—");
    private final JLabel lblNhaCungCap = new JLabel("—");
    private final JLabel lblPhieuNhap = new JLabel("—");
    private final JLabel lblTongTon = new JLabel("—");
    private SwingWorker<KetQuaTaiDuLieu, Void> worker;
    private int maYeuCauTaiDuLieu;

    private record KetQuaTaiDuLieu(
            DefaultTableModel sanPham,
            String loiSanPham,
            boolean coThongKe,
            long soSanPham,
            long soNhaCungCap,
            long soPhieuNhap,
            long tongTon,
            String loiThongKe
    ) { }

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 18));
        setBackground(XANH_NEN);
        setBorder(new EmptyBorder(22, 26, 24, 26));
        taoGiaoDien();
        refreshData();
    }

    private void taoGiaoDien() {
        JPanel cards = new JPanel(new GridLayout(1, 4, 14, 0));
        cards.setOpaque(false);
        cards.add(taoTheThongKe("Sản phẩm giấy", lblSanPham, "Danh mục giấy hiện có"));
        cards.add(taoTheThongKe("Nhà cung cấp", lblNhaCungCap, "Danh sách nhà cung cấp"));
        cards.add(taoTheThongKe("Phiếu nhập", lblPhieuNhap, "Tổng phiếu nhập kho"));
        cards.add(taoTheThongKe("Tổng tồn kho", lblTongTon, "Tổng số lượng giấy"));

        JLabel title = new JLabel("Sản phẩm giấy trong kho");
        title.setFont(new Font("Dialog", Font.BOLD, 19));
        title.setForeground(XANH_DAM);
        JLabel subtitle = new JLabel("Danh sách giấy được cập nhật trực tiếp từ kho.");
        subtitle.setFont(new Font("Dialog", Font.PLAIN, 13));
        subtitle.setForeground(new Color(101, 119, 105));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(title);
        heading.add(Box.createVerticalStrut(4));
        heading.add(subtitle);

        txtTimKiem.setFont(new Font("Dialog", Font.PLAIN, 13));
        txtTimKiem.setPreferredSize(new Dimension(250, 36));
        txtTimKiem.putClientProperty("JComponent.roundRect", true);
        JButton btnTim = taoNut("Tìm kiếm", false);
        JButton btnTaiLai = taoNut("Làm mới", true);
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        search.setOpaque(false);
        search.add(new JLabel("Tên giấy"));
        search.add(txtTimKiem);
        search.add(btnTim);
        search.add(btnTaiLai);

        JPanel listHeader = new JPanel(new BorderLayout(0, 12));
        listHeader.setOpaque(false);
        listHeader.add(heading, BorderLayout.NORTH);
        listHeader.add(search, BorderLayout.SOUTH);

        table.setModel(tableModel);
        table.setFont(new Font("Dialog", Font.PLAIN, 13));
        table.setRowHeight(31);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setFont(new Font("Dialog", Font.BOLD, 12));
        table.getTableHeader().setReorderingAllowed(false);
        int[] doRongCot = {70, 285, 125, 80, 110, 110, 120};
        for (int i = 0; i < doRongCot.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(doRongCot[i]);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(221, 232, 223)));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel products = new JPanel(new BorderLayout(0, 12));
        products.setBackground(Color.WHITE);
        products.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 235, 225)),
                new EmptyBorder(18, 20, 15, 20)
        ));
        products.add(listHeader, BorderLayout.NORTH);
        products.add(scroll, BorderLayout.CENTER);
        lblTrangThai.setFont(new Font("Dialog", Font.PLAIN, 12));
        lblTrangThai.setForeground(new Color(101, 119, 105));
        products.add(lblTrangThai, BorderLayout.SOUTH);

        add(cards, BorderLayout.NORTH);
        add(products, BorderLayout.CENTER);

        btnTim.addActionListener(e -> taiSanPham());
        txtTimKiem.addActionListener(e -> taiSanPham());
        btnTaiLai.addActionListener(e -> {
            txtTimKiem.setText("");
            refreshData();
        });
    }

    private JPanel taoTheThongKe(String title, JLabel value, String description) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 235, 225)),
                new EmptyBorder(15, 17, 15, 17)
        ));

        JLabel lblTieuDe = new JLabel(title);
        lblTieuDe.setFont(new Font("Dialog", Font.PLAIN, 13));
        lblTieuDe.setForeground(new Color(101, 119, 105));
        value.setFont(new Font("Dialog", Font.BOLD, 25));
        value.setForeground(XANH_DAM);
        JLabel lblMoTa = new JLabel(description);
        lblMoTa.setFont(new Font("Dialog", Font.PLAIN, 11));
        lblMoTa.setForeground(new Color(122, 137, 125));

        card.add(lblTieuDe);
        card.add(Box.createVerticalStrut(8));
        card.add(value);
        card.add(Box.createVerticalStrut(5));
        card.add(lblMoTa);
        return card;
    }

    private JButton taoNut(String text, boolean secondary) {
        JButton button = new JButton(text);
        button.setFont(new Font("Dialog", Font.BOLD, 12));
        button.setFocusPainted(false);
        if (secondary) {
            button.setBackground(XANH_NHAT);
            button.setForeground(XANH_DAM);
        }
        return button;
    }

    public void refreshData() {
        taiDuLieu();
    }

    private void taiSanPham() {
        taiDuLieu();
    }

    private void taiDuLieu() {
        int yeuCau = ++maYeuCauTaiDuLieu;
        if (worker != null && !worker.isDone()) {
            worker.cancel(true);
        }
        lblTrangThai.setForeground(new Color(101, 119, 105));
        lblTrangThai.setText("Đang tải dữ liệu từ cơ sở dữ liệu…");
        String tuKhoa = txtTimKiem.getText().trim();

        String sql = "SELECT (SELECT COUNT(*) FROM GIAY) AS SoSanPham, "
                + "(SELECT COUNT(*) FROM NHACUNGCAP) AS SoNhaCungCap, "
                + "(SELECT COUNT(*) FROM PHIEUNHAP) AS SoPhieuNhap, "
                + "(SELECT COALESCE(SUM(SoLuongTon), 0) FROM GIAY) AS TongTon";

        worker = new SwingWorker<>() {
            @Override
            protected KetQuaTaiDuLieu doInBackground() {
                long soSanPham = 0;
                long soNhaCungCap = 0;
                long soPhieuNhap = 0;
                long tongTon = 0;
                String loiThongKe = "";
                boolean coThongKe = false;

                try (Connection conn = DBConnection.getConnection()) {
                    if (conn == null) {
                        throw new IllegalStateException(
                                "Không kết nối được cơ sở dữ liệu.");
                    }
                    try (PreparedStatement ps = conn.prepareStatement(sql);
                         ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            soSanPham = rs.getLong("SoSanPham");
                            soNhaCungCap = rs.getLong("SoNhaCungCap");
                            soPhieuNhap = rs.getLong("SoPhieuNhap");
                            tongTon = rs.getLong("TongTon");
                            coThongKe = true;
                        }
                    }
                } catch (Exception e) {
                    loiThongKe = "Không tải được số liệu tổng quan: "
                            + e.getMessage();
                }

                DefaultTableModel sanPham = null;
                String loiSanPham = "";
                try {
                    sanPham = tuKhoa.isEmpty()
                            ? giayDAO.getAll()
                            : giayDAO.search(tuKhoa);
                } catch (Exception e) {
                    loiSanPham = "Không tải được danh sách sản phẩm giấy: "
                            + ThongDiepLoi.chuanHoa(e.getMessage());
                }

                return new KetQuaTaiDuLieu(sanPham, loiSanPham, coThongKe,
                        soSanPham, soNhaCungCap, soPhieuNhap, tongTon, loiThongKe);
            }

            @Override
            protected void done() {
                if (yeuCau != maYeuCauTaiDuLieu || isCancelled()) {
                    return;
                }
                try {
                    KetQuaTaiDuLieu ketQua = get();
                    if (ketQua.coThongKe()) {
                        lblSanPham.setText(dinhDangSo(ketQua.soSanPham()));
                        lblNhaCungCap.setText(dinhDangSo(ketQua.soNhaCungCap()));
                        lblPhieuNhap.setText(dinhDangSo(ketQua.soPhieuNhap()));
                        lblTongTon.setText(dinhDangSo(ketQua.tongTon()));
                    }

                    if (ketQua.sanPham() == null) {
                        tableModel.setRowCount(0);
                    } else {
                        capNhatBangSanPham(ketQua.sanPham());
                    }

                    String loi = ketQua.loiSanPham();
                    if (!ketQua.loiThongKe().isBlank()) {
                        loi = loi.isBlank()
                                ? ketQua.loiThongKe()
                                : loi + "  •  " + ketQua.loiThongKe();
                    }
                    lblTrangThai.setForeground(loi.isEmpty()
                            ? XANH_DAM : new Color(153, 74, 62));
                    lblTrangThai.setText(ketQua.sanPham() == null
                            ? loi
                            : "Đang hiển thị " + ketQua.sanPham().getRowCount()
                                    + " sản phẩm giấy." + (loi.isEmpty() ? "" : "  •  " + loi));
                } catch (CancellationException e) {
                    // Bỏ qua kết quả của yêu cầu đã được thay thế.
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    lblTrangThai.setForeground(new Color(153, 74, 62));
                    lblTrangThai.setText("Không tải được dữ liệu: "
                            + e.getCause().getMessage());
                }
            }
        };
        worker.execute();
    }

    private String dinhDangSo(long value) {
        return NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"))
                .format(value);
    }

    private void capNhatBangSanPham(DefaultTableModel source) {
        tableModel.setRowCount(0);
        for (int row = 0; row < source.getRowCount(); row++) {
            Object donGia = source.getValueAt(row, 9);
            if (donGia instanceof BigDecimal bigDecimal) {
                donGia = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"))
                        .format(bigDecimal);
            }
            tableModel.addRow(new Object[]{
                source.getValueAt(row, 0),
                source.getValueAt(row, 1),
                source.getValueAt(row, 3),
                source.getValueAt(row, 6),
                source.getValueAt(row, 7),
                source.getValueAt(row, 8),
                donGia
            });
        }
    }
}
