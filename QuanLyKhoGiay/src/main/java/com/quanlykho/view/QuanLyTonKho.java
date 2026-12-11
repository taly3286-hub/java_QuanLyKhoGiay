
package com.quanlykho.view;

import com.quanlykho.connection.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class QuanLyTonKho extends JPanel {

    private JTextField txtTimKiem;
    private JTable table;
    private DefaultTableModel model;
    private JCheckBox chkSapHet;

    public QuanLyTonKho() {
        setLayout(new BorderLayout());
        taoGiaoDien();
        taiDuLieu();
    }

    private void taoGiaoDien() {

        JPanel mainPanel = new JPanel(new BorderLayout(10, 15));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        // Tiêu đề
        JLabel lblTieuDe = new JLabel(
                "Danh sách tồn kho",
                SwingConstants.CENTER
        );

        lblTieuDe.setFont(new Font("Dialog", Font.BOLD, 25));
        lblTieuDe.setForeground(new Color(55, 92, 68));

        mainPanel.add(lblTieuDe, BorderLayout.NORTH);

        // Khu vực tim kiem
        JPanel panelTimKiem = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 10)
        );

        txtTimKiem = new JTextField(25);
        JButton btnTim = new JButton("Tìm kiếm");
        JButton btnLamMoi = new JButton("Làm mới");

        chkSapHet = new JCheckBox("Chỉ hiển thị giấy sắp hết");

        panelTimKiem.add(new JLabel("Tên giấy:"));
        panelTimKiem.add(txtTimKiem);
        panelTimKiem.add(btnTim);
        panelTimKiem.add(btnLamMoi);
        panelTimKiem.add(chkSapHet);

        // Bang du lieu
        model = new DefaultTableModel(
                new String[]{
                    "Mã giấy",
                    "Tên giấy",
                    "Loại giấy",
                    "Định lượng",
                    "Kích thước",
                    "Đơn vị",
                    "Số lượng tồn",
                    "Tồn tối thiểu",
                    "Đơn giá",
                    "Trạng thái"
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
        table.getTableHeader().setFont(
                new Font("Dialog", Font.BOLD, 12)
        );
        int[] doRongCot = {65, 270, 130, 95, 95, 70, 105, 105, 110, 115};
        for (int i = 0; i < doRongCot.length; i++) {
            var cot = table.getColumnModel().getColumn(i);
            cot.setPreferredWidth(doRongCot[i]);
            cot.setWidth(doRongCot[i]);
        }

        JScrollPane scrollPane = new JScrollPane(table);

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.add(panelTimKiem, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Sự kiện nut
        btnTim.addActionListener(e -> taiDuLieu());
        btnLamMoi.addActionListener(e -> {
            txtTimKiem.setText("");
            chkSapHet.setSelected(false);
            taiDuLieu();
        });

        chkSapHet.addActionListener(e -> taiDuLieu());

        txtTimKiem.addActionListener(e -> taiDuLieu());

        add(mainPanel, BorderLayout.CENTER);
    }

    // Tải dữ liệu ton kho tu MySQL
    private void taiDuLieu() {

        model.setRowCount(0);

        String tuKhoa = txtTimKiem.getText().trim();

        String sql = "SELECT g.MaGiay, g.TenGiay, l.TenLoai, "
                + "g.DinhLuong, g.KichThuoc, g.DonViTinh, "
                + "g.SoLuongTon, g.TonToiThieu, g.DonGia "
                + "FROM GIAY g "
                + "JOIN LOAIGIAY l ON g.MaLoai = l.MaLoai "
                + "WHERE g.TenGiay LIKE ? ";

        if (chkSapHet.isSelected()) {
            sql += "AND g.SoLuongTon <= g.TonToiThieu ";
        }

        sql += "ORDER BY g.MaGiay";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + tuKhoa + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    int soLuongTon = rs.getInt("SoLuongTon");
                    int tonToiThieu = rs.getInt("TonToiThieu");

                    String trangThai;

                    if (soLuongTon <= tonToiThieu) {
                        trangThai = "Sắp hết giấy";
                    } else {
                        trangThai = "Còn trong kho";
                    }

                    model.addRow(new Object[]{
                        rs.getInt("MaGiay"),
                        rs.getString("TenGiay"),
                        rs.getString("TenLoai"),
                        rs.getObject("DinhLuong"),
                        rs.getString("KichThuoc"),
                        rs.getString("DonViTinh"),
                        soLuongTon,
                        tonToiThieu,
                        rs.getBigDecimal("DonGia"),
                        trangThai
                    });
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Lỗi tải dữ liệu tồn kho: " + e.getMessage()
            );
            e.printStackTrace();
        }
    }

    public void refreshData() {
        taiDuLieu();
    }
}
