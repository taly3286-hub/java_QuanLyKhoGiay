
package com.quanlykho.view;

import com.quanlykho.connection.DBConnection;
import com.quanlykho.dao.PhieuXuatDAO;
import com.quanlykho.util.Session;
import com.quanlykho.util.GiaoDienUngDung;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuanLyPhieuXuat extends JPanel {

    private JComboBox<ComboItem> cboGiay;
    private JTextField txtSoLuong, txtDonGia, txtNguoiNhan;
    private JTextField txtDiaChi;
    private JTextArea txtGhiChu;
    private JTable table;
    private DefaultTableModel model;

    private final List<PhieuXuatDAO.ChiTietXuat> danhSach =
            new ArrayList<>();

    private final PhieuXuatDAO dao = new PhieuXuatDAO();

    public QuanLyPhieuXuat() {
        setLayout(new BorderLayout());

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        main.setBackground(Color.WHITE);

        JLabel title = new JLabel("Tạo phiếu xuất kho");
        title.setFont(new Font("Dialog", Font.BOLD, 24));
        title.setForeground(new Color(55, 92, 68));

        JPanel top = new JPanel(new GridBagLayout());
        top.setBackground(Color.WHITE);

        txtNguoiNhan = new JTextField();
        txtDiaChi = new JTextField();
        txtGhiChu = new JTextArea(2, 20);
        txtGhiChu.setLineWrap(true);
        txtGhiChu.setWrapStyleWord(true);
        txtGhiChu.setFont(new Font("Dialog", Font.PLAIN, 15));
        JScrollPane ghiChuScroll = new JScrollPane(txtGhiChu);
        ghiChuScroll.setPreferredSize(new Dimension(200, 56));
        addFormRow(top, 0, "Tên người nhận:", txtNguoiNhan);
        addFormRow(top, 1, "Địa chỉ:", txtDiaChi);
        addFormRow(top, 2, "Ghi chú:", ghiChuScroll);

        JPanel input = new JPanel(new GridLayout(2, 3, 10, 8));
        input.setBackground(Color.WHITE);

        cboGiay = new JComboBox<>();
        txtSoLuong = new JTextField();
        txtDonGia = new JTextField();

        input.add(formLabel("Tên giấy:"));
        input.add(formLabel("Số lượng xuất:"));
        input.add(formLabel("Đơn giá:"));

        input.add(cboGiay);
        input.add(txtSoLuong);
        input.add(txtDonGia);
        cboGiay.setFont(new Font("Dialog", Font.PLAIN, 15));
        txtSoLuong.setFont(new Font("Dialog", Font.PLAIN, 15));
        txtDonGia.setFont(new Font("Dialog", Font.PLAIN, 15));

        JButton btnThem = new JButton("THÊM GIẤY");
        JButton btnXoa = new JButton("XÓA DÒNG");
        JButton btnLuu = new JButton("LƯU PHIẾU XUẤT");

        btnThem.setBackground(new Color(207, 230, 211));
        btnThem.setForeground(new Color(55, 92, 68));

        btnXoa.setBackground(new Color(252, 231, 229));
        btnXoa.setForeground(new Color(156, 60, 55));
        GiaoDienUngDung.caiDatNutXoa(btnXoa);

        btnLuu.setBackground(new Color(199, 225, 203));
        btnLuu.setForeground(new Color(42, 76, 53));
        btnThem.setFont(new Font("Dialog", Font.BOLD, 14));
        btnXoa.setFont(new Font("Dialog", Font.BOLD, 14));
        btnLuu.setFont(new Font("Dialog", Font.BOLD, 14));

        model = new DefaultTableModel(
                new String[]{"Mã giấy", "Tên giấy", "Số lượng",
                    "Đơn giá", "Thành tiền"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setFont(new Font("Dialog", Font.PLAIN, 15));
        table.getTableHeader().setFont(new Font("Dialog", Font.BOLD, 14));
        table.setRowHeight(32);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(btnThem);
        buttons.add(btnXoa);
        buttons.add(btnLuu);

        JPanel header = new JPanel(new BorderLayout(10, 10));
        header.setBackground(Color.WHITE);
        header.add(title, BorderLayout.NORTH);
        header.add(top, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setBackground(Color.WHITE);
        center.add(input, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);

        main.add(header, BorderLayout.NORTH);
        main.add(center, BorderLayout.CENTER);
        main.add(buttons, BorderLayout.SOUTH);

        add(main, BorderLayout.CENTER);

        loadGiay();

        btnThem.addActionListener(e -> themGiay());
        btnXoa.addActionListener(e -> xoaDong());
        btnLuu.addActionListener(e -> luuPhieu());
    }

    private JLabel formLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Dialog", Font.PLAIN, 15));
        return label;
    }

    private void addFormRow(JPanel panel, int row, String text, JComponent field) {
        JLabel label = formLabel(text);
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.WEST;
        labelConstraints.insets = new Insets(5, 0, 5, 12);
        panel.add(label, labelConstraints);

        if (!(field instanceof JScrollPane)) {
            field.setFont(new Font("Dialog", Font.PLAIN, 15));
            field.setPreferredSize(new Dimension(200, 38));
        }
        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.weightx = 1;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.insets = new Insets(5, 0, 5, 0);
        panel.add(field, fieldConstraints);
    }

    private static class ComboItem {
        int id;
        String name;
        int tonKho;

        ComboItem(int id, String name, int tonKho) {
            this.id = id;
            this.name = name;
            this.tonKho = tonKho;
        }

        @Override
        public String toString() {
            return name + " (Tồn: " + tonKho + ")";
        }
    }

    private void loadGiay() {
        cboGiay.removeAllItems();

        String sql = "SELECT MaGiay, TenGiay, SoLuongTon FROM GIAY";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                cboGiay.addItem(new ComboItem(
                        rs.getInt("MaGiay"),
                        rs.getString("TenGiay"),
                        rs.getInt("SoLuongTon")));
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi tải danh sách giấy: " + e.getMessage());
        }
    }

    private void themGiay() {
        try {
            ComboItem giay = (ComboItem) cboGiay.getSelectedItem();

            if (giay == null) {
                JOptionPane.showMessageDialog(this,
                        "Không có giấy trong danh sách!");
                return;
            }

            int soLuong = Integer.parseInt(txtSoLuong.getText().trim());
            BigDecimal donGia = new BigDecimal(
                    txtDonGia.getText().trim());

            if (soLuong <= 0 || donGia.compareTo(BigDecimal.ZERO) < 0) {
                JOptionPane.showMessageDialog(this,
                        "Số lượng phải lớn hơn 0, đơn giá không âm!");
                return;
            }

            // Kiểm tra ton kho hien tai trong database
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "SELECT SoLuongTon FROM GIAY WHERE MaGiay = ?")) {

                ps.setInt(1, giay.id);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        JOptionPane.showMessageDialog(this,
                                "Không tìm thấy giấy!");
                        return;
                    }

                    int tonKho = rs.getInt("SoLuongTon");
                    int daChon = 0;

                    for (int i = 0; i < danhSach.size(); i++) {
                        if (danhSach.get(i).getMaGiay() == giay.id) {
                            daChon += danhSach.get(i).getSoLuong();
                        }
                    }

                    if (soLuong + daChon > tonKho) {
                        JOptionPane.showMessageDialog(this,
                                "Không đủ tồn kho! Hiện còn: "
                                + tonKho + ", đã chọn: " + daChon);
                        return;
                    }
                }
            }

            BigDecimal thanhTien = donGia.multiply(
                    BigDecimal.valueOf(soLuong));

            danhSach.add(new PhieuXuatDAO.ChiTietXuat(
                    giay.id, soLuong, donGia));

            model.addRow(new Object[]{
                giay.id, giay.name, soLuong, donGia, thanhTien
            });

            txtSoLuong.setText("");
            txtDonGia.setText("");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Số lượng và đơn giá phải là số hợp lệ!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi: " + e.getMessage());
        }
    }

    private void xoaDong() {
        int row = table.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                    "Hãy chọn dòng cần xóa!");
            return;
        }

        danhSach.remove(row);
        model.removeRow(row);
    }

    private void luuPhieu() {
        if (txtNguoiNhan.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Vui lòng nhập tên người nhận!");
            return;
        }

        if (danhSach.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Hãy thêm ít nhất một loại giấy!");
            return;
        }

        int maTK = Session.getMaTK();

        if (maTK <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Không xác định được tài khoản. "
                    + "Vui lòng đăng nhập lại!");
            return;
        }

        boolean success = dao.themPhieuXuat(
                maTK,
                txtNguoiNhan.getText().trim(),
                txtGhiChu.getText().trim(),
                danhSach
        );

        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Xuất kho thành công! Tồn kho đã được cập nhật.");

            danhSach.clear();
            model.setRowCount(0);
            txtNguoiNhan.setText("");
            txtDiaChi.setText("");
            txtGhiChu.setText("");
            loadGiay();

        } else {
            JOptionPane.showMessageDialog(this,
                    "Xuất kho thất bại! Hãy kiểm tra cửa sổ Output.");
        }
    }

    public void refreshData() {
        loadGiay();
    }
}
