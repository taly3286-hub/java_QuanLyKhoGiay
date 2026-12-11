
package com.quanlykho.view;

import com.quanlykho.connection.DBConnection;
import com.quanlykho.dao.NhaCungCapDAO;
import com.quanlykho.dao.PhieuNhapDAO;
import com.quanlykho.util.GiaoDienUngDung;
import com.quanlykho.util.Session;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuanLyPhieuNhap extends JPanel {

    private JComboBox<ComboItem> cboNCC, cboGiay;
    private JTextField txtSoLuong, txtDonGia;
    private JTextField txtDiaChi;
    private JTextArea txtGhiChu;
    private JTable table;
    private DefaultTableModel model;

    private final List<PhieuNhapDAO.ChiTietNhap> danhSach =
            new ArrayList<>();

    private final PhieuNhapDAO dao = new PhieuNhapDAO();

    public QuanLyPhieuNhap() {
        setLayout(new BorderLayout());

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        main.setBackground(Color.WHITE);

        JLabel title = new JLabel("Tạo phiếu nhập kho");
        title.setFont(new Font("Dialog", Font.BOLD, 24));
        title.setForeground(new Color(55, 92, 68));

        JPanel top = new JPanel(new GridBagLayout());
        top.setBackground(Color.WHITE);

        cboNCC = new JComboBox<>();
        txtDiaChi = new JTextField();
        txtGhiChu = new JTextArea(2, 20);
        txtGhiChu.setLineWrap(true);
        txtGhiChu.setWrapStyleWord(true);
        JScrollPane ghiChuScroll = new JScrollPane(txtGhiChu);
        ghiChuScroll.setPreferredSize(new Dimension(200, 56));
        addFormRow(top, 0, "Nhà cung cấp:", cboNCC);
        addFormRow(top, 1, "Địa chỉ:", txtDiaChi);
        addFormRow(top, 2, "Ghi chú:", ghiChuScroll);

        JPanel input = new JPanel(new GridLayout(2, 3, 10, 8));
        input.setBackground(Color.WHITE);
        cboGiay = new JComboBox<>();
        txtSoLuong = new JTextField();
        txtDonGia = new JTextField();

        input.add(formLabel("Tên giấy:"));
        input.add(formLabel("Số lượng:"));
        input.add(formLabel("Đơn giá:"));

        input.add(cboGiay);
        input.add(txtSoLuong);
        input.add(txtDonGia);
        cboGiay.setFont(new Font("Dialog", Font.PLAIN, 15));
        txtSoLuong.setFont(new Font("Dialog", Font.PLAIN, 15));
        txtDonGia.setFont(new Font("Dialog", Font.PLAIN, 15));
        txtGhiChu.setFont(new Font("Dialog", Font.PLAIN, 15));

        JButton btnThem = new JButton("THÊM GIẤY");
        JButton btnXoa = new JButton("XÓA DÒNG");
        JButton btnLuu = new JButton("LƯU PHIẾU NHẬP");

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

        loadNCC();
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

    public void refreshData() {
        loadNCC();
        loadGiay();
    }

    // Doi tuong hien thi trong ComboBox
    private static class ComboItem {
        int id;
        String name;

        ComboItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    // Tai danh sach nha cung cap
    private void loadNCC() {
        cboNCC.removeAllItems();

        try {
            new NhaCungCapDAO().ensureDefaultSupplier();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Không thể chuẩn bị nhà cung cấp mặc định: "
                    + e.getMessage());
            return;
        }

        String sql = "SELECT MaNCC, TenNCC FROM NHACUNGCAP "
                + "ORDER BY CASE WHEN UPPER(TRIM(TenNCC)) = UPPER(?) "
                + "THEN 0 ELSE 1 END, TenNCC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, NhaCungCapDAO.DEFAULT_SUPPLIER_NAME);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    cboNCC.addItem(new ComboItem(
                            rs.getInt("MaNCC"),
                            rs.getString("TenNCC")));
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi tải nhà cung cấp: " + e.getMessage());
        }
    }

    // Tai danh sach giay
    private void loadGiay() {
        cboGiay.removeAllItems();

        String sql = "SELECT MaGiay, TenGiay FROM GIAY";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                cboGiay.addItem(new ComboItem(
                        rs.getInt("MaGiay"),
                        rs.getString("TenGiay")));
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Lỗi tải danh sách giấy: " + e.getMessage());
        }
    }

    // Thêm giấy vao bang tam
    private void themGiay() {
        try {
            ComboItem giay = (ComboItem) cboGiay.getSelectedItem();

            if (giay == null) {
                JOptionPane.showMessageDialog(this,
                        "Chưa có giấy trong danh sách!");
                return;
            }

            int soLuong = Integer.parseInt(txtSoLuong.getText().trim());
            BigDecimal donGia = new BigDecimal(
                    txtDonGia.getText().trim());

            if (soLuong <= 0 || donGia.compareTo(BigDecimal.ZERO) < 0) {
                JOptionPane.showMessageDialog(this,
                        "Số lượng phải lớn hơn 0 và đơn giá không âm!");
                return;
            }

            BigDecimal thanhTien = donGia.multiply(
                    BigDecimal.valueOf(soLuong));

            danhSach.add(new PhieuNhapDAO.ChiTietNhap(
                    giay.id, soLuong, donGia));

            model.addRow(new Object[]{
                giay.id,
                giay.name,
                soLuong,
                donGia,
                thanhTien
            });

            txtSoLuong.setText("");
            txtDonGia.setText("");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Số lượng và đơn giá phải là số hợp lệ!");
        }
    }

    // Xoa dong duoc chon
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

    // Luu phieu nhap
    private void luuPhieu() {
        ComboItem ncc = (ComboItem) cboNCC.getSelectedItem();

        if (ncc == null) {
            JOptionPane.showMessageDialog(this,
                    "Chưa có nhà cung cấp!");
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
                    "Không xác định được tài khoản đăng nhập. "
                    + "Vui lòng đăng xuất và đăng nhập lại!");
            return;
        }

        boolean success = dao.themPhieuNhap(
                ncc.id,
                maTK,
                txtGhiChu.getText().trim(),
                danhSach
        );

        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Lưu phiếu nhập thành công!\n"
                    + "Tồn kho đã được cập nhật.");

            danhSach.clear();
            model.setRowCount(0);
            txtDiaChi.setText("");
            txtGhiChu.setText("");

        } else {
            JOptionPane.showMessageDialog(this,
                    "Lưu phiếu nhập thất bại! "
                    + "Hãy kiểm tra cửa sổ Output.");
        }
    }
}
