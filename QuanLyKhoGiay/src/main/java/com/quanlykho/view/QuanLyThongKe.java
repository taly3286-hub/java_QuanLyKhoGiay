
package com.quanlykho.view;

import com.quanlykho.connection.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class QuanLyThongKe extends JPanel {

    private JLabel lblSoMatHang;
    private JLabel lblSoPhieuNhap;
    private JLabel lblSoPhieuXuat;
    private JLabel lblTongTon;
    private JLabel lblGiaTriTon;

    private JTable table;
    private DefaultTableModel model;

    public QuanLyThongKe() {
        setLayout(new BorderLayout());
        taoGiaoDien();
        taiThongKe();
        taiBangChiTiet();
    }

    private void taoGiaoDien() {

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        // Tiêu đề
        JLabel lblTieuDe = new JLabel(
                "Tổng hợp nhập, xuất và tồn kho",
                SwingConstants.CENTER
        );

        lblTieuDe.setFont(new Font("Dialog", Font.BOLD, 25));
        lblTieuDe.setForeground(new Color(55, 92, 68));

        mainPanel.add(lblTieuDe, BorderLayout.NORTH);

        // Các thẻ thống kê
        JPanel panelThongKe = new JPanel(new GridLayout(1, 4, 12, 12));

        lblSoMatHang = new JLabel("0");
        lblSoPhieuNhap = new JLabel("0");
        lblSoPhieuXuat = new JLabel("0");
        lblTongTon = new JLabel("0");

        panelThongKe.add(
                taoThe("Tổng sản phẩm giấy", lblSoMatHang,
                        new Color(174, 216, 181))
        );

        panelThongKe.add(
                taoThe("Tổng phiếu nhập", lblSoPhieuNhap,
                        new Color(132, 183, 141))
        );

        panelThongKe.add(
                taoThe("Tổng phiếu xuất", lblSoPhieuXuat,
                        new Color(196, 222, 199))
        );

        panelThongKe.add(
                taoThe("Tổng số lượng tồn", lblTongTon,
                        new Color(99, 148, 109))
        );

        lblGiaTriTon = new JLabel("Tổng giá trị giấy tồn kho: 0 VND");
        lblGiaTriTon.setFont(new Font("Dialog", Font.BOLD, 17));
        lblGiaTriTon.setForeground(new Color(55, 92, 68));

        JPanel panelGiaTri = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelGiaTri.add(lblGiaTriTon);

        // Bang chi tiết
        model = new DefaultTableModel(
                new String[]{
                    "Mã giấy",
                    "Tên giấy",
                    "Loại giấy",
                    "Tổng nhập",
                    "Tổng xuất",
                    "Tồn hiện tại"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(28);
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(1, 1));
        table.setGridColor(new Color(216, 222, 218));
        int[] doRongCot = {65, 320, 150, 130, 130, 140};
        for (int i = 0; i < doRongCot.length; i++) {
            var cot = table.getColumnModel().getColumn(i);
            cot.setPreferredWidth(doRongCot[i]);
            cot.setWidth(doRongCot[i]);
        }

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(
                BorderFactory.createTitledBorder(
                        "Báo cáo nhập - xuất - tồn theo sản phẩm giấy"
                )
        );

        // Gom số liệu phía trên bảng để các vùng không chèn lên nhau.
        JPanel tongHop = new JPanel(new BorderLayout(0, 10));
        tongHop.setOpaque(false);
        tongHop.add(panelThongKe, BorderLayout.NORTH);
        tongHop.add(panelGiaTri, BorderLayout.SOUTH);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);
        content.add(tongHop, BorderLayout.NORTH);
        content.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(content, BorderLayout.CENTER);

        // Nut lam moi
        JButton btnLamMoi = new JButton("Cập nhật thống kê");

        btnLamMoi.addActionListener(e -> {
            taiThongKe();
            taiBangChiTiet();
        });

        JPanel panelNut = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelNut.add(btnLamMoi);

        mainPanel.add(panelNut, BorderLayout.SOUTH);

        add(mainPanel);
    }

    // Tao the thong ke
    private JPanel taoThe(
            String tieuDe, JLabel lblSo, Color mau) {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, mau),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblTen = new JLabel(tieuDe);
        lblTen.setFont(new Font("Dialog", Font.PLAIN, 14));

        lblSo.setFont(new Font("Dialog", Font.BOLD, 26));
        lblSo.setForeground(new Color(55, 92, 68));

        panel.add(lblTen);
        panel.add(Box.createVerticalStrut(12));
        panel.add(lblSo);

        return panel;
    }

    // Tai cac so lieu tong quan
    private void taiThongKe() {

        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM GIAY) AS SoMatHang, "
                + "(SELECT COUNT(*) FROM PHIEUNHAP) AS SoPhieuNhap, "
                + "(SELECT COUNT(*) FROM PHIEUXUAT) AS SoPhieuXuat, "
                + "(SELECT COALESCE(SUM(SoLuongTon), 0) FROM GIAY) AS TongTon, "
                + "(SELECT COALESCE(SUM(SoLuongTon * DonGia), 0) FROM GIAY) AS GiaTriTon";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                lblSoMatHang.setText(
                        String.valueOf(rs.getInt("SoMatHang"))
                );

                lblSoPhieuNhap.setText(
                        String.valueOf(rs.getInt("SoPhieuNhap"))
                );

                lblSoPhieuXuat.setText(
                        String.valueOf(rs.getInt("SoPhieuXuat"))
                );

                lblTongTon.setText(
                        String.valueOf(rs.getInt("TongTon"))
                );

                java.text.NumberFormat nf =
                        java.text.NumberFormat.getInstance(
                                new java.util.Locale("vi", "VN")
                        );

                lblGiaTriTon.setText(
                        "Tổng giá trị giấy tồn kho: "
                        + nf.format(rs.getBigDecimal("GiaTriTon"))
                        + " VND"
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi tải thống kê: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    // Tai bao cáo nhap xuat ton tung mat hang
    private void taiBangChiTiet() {

        model.setRowCount(0);

        String sql = "SELECT "
                + "g.MaGiay, g.TenGiay, l.TenLoai, "
                + "COALESCE(n.TongNhap, 0) AS TongNhap, "
                + "COALESCE(x.TongXuat, 0) AS TongXuat, "
                + "g.SoLuongTon "
                + "FROM GIAY g "
                + "JOIN LOAIGIAY l ON g.MaLoai = l.MaLoai "
                + "LEFT JOIN ("
                + "SELECT MaGiay, SUM(SoLuong) AS TongNhap "
                + "FROM CTPHIEUNHAP GROUP BY MaGiay"
                + ") n ON g.MaGiay = n.MaGiay "
                + "LEFT JOIN ("
                + "SELECT MaGiay, SUM(SoLuong) AS TongXuat "
                + "FROM CTPHIEUXUAT GROUP BY MaGiay"
                + ") x ON g.MaGiay = x.MaGiay "
                + "ORDER BY g.MaGiay";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("MaGiay"),
                    rs.getString("TenGiay"),
                    rs.getString("TenLoai"),
                    rs.getInt("TongNhap"),
                    rs.getInt("TongXuat"),
                    rs.getInt("SoLuongTon")
                });
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi tải báo cáo chi tiết: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    public void refreshData() {
        taiThongKe();
        taiBangChiTiet();
    }
}
