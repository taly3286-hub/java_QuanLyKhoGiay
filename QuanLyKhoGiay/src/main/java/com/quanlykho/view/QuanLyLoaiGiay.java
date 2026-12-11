
package com.quanlykho.view;

import com.quanlykho.dao.LoaiGiayDAO;
import com.quanlykho.util.GiaoDienUngDung;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class QuanLyLoaiGiay extends JFrame {

    static {
        GiaoDienUngDung.caiDat();
    }

    private JTextField txtMaLoai;
    private JTextField txtTenLoai;
    private JTextField txtMoTa;
    private JTextField txtTimKiem;

    private JTable table;
    private DefaultTableModel tableModel;

    private final LoaiGiayDAO dao = new LoaiGiayDAO();

    public QuanLyLoaiGiay() {
        setTitle("QUẢN LÝ LOẠI HÀNG");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // Tiêu đề
        JLabel title = new JLabel("QUẢN LÝ LOẠI HÀNG");
        title.setFont(new Font("Dialog", Font.BOLD, 25));
        title.setForeground(new Color(55, 92, 68));
        title.setBorder(new EmptyBorder(20, 20, 10, 20));

        add(title, BorderLayout.NORTH);

        // Khu vực nhap thong tin
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
            "Thông tin loại hàng"
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtMaLoai = new JTextField();
        txtMaLoai.setEditable(false);

        txtTenLoai = new JTextField();
        txtMoTa = new JTextField();

        addFormRow(formPanel, gbc, 0, "Mã loại:", txtMaLoai);
        addFormRow(formPanel, gbc, 1, "Tên loại hàng:", txtTenLoai);
        addFormRow(formPanel, gbc, 2, "Mô tả:", txtMoTa);

        // Các nút chuc nang
        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 10, 10)
        );

        JButton btnThem = new JButton("THÊM");
        JButton btnSua = new JButton("SỬA");
        JButton btnXoa = new JButton("XÓA");
        JButton btnMoi = new JButton("LÀM MỚI");

        styleButton(btnThem, new Color(199, 225, 203));
        styleButton(btnSua, new Color(220, 239, 223));
        styleButton(btnXoa, new Color(252, 231, 229));
        styleButton(btnMoi, new Color(220, 239, 223));

        buttonPanel.add(btnThem);
        buttonPanel.add(btnSua);
        buttonPanel.add(btnXoa);
        buttonPanel.add(btnMoi);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(new EmptyBorder(0, 20, 0, 20));
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Bang danh sach
        tableModel = new DefaultTableModel(
            new String[]{"Mã loại", "Tên loại hàng", "Mô tả"}, 0
        );

        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(new Font("Dialog", Font.PLAIN, 14));
        table.getTableHeader().setFont(
            new Font("Dialog", Font.BOLD, 14)
        );

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            "Danh sách loại hàng"
        ));

        // Tìm kiếm
        JPanel searchPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 10)
        );

        txtTimKiem = new JTextField(25);
        JButton btnTim = new JButton("TÌM KIẾM");
        JButton btnTaiLai = new JButton("HIỆN TẤT CẢ");

        searchPanel.add(new JLabel("Tìm theo tên:"));
        searchPanel.add(txtTimKiem);
        searchPanel.add(btnTim);
        searchPanel.add(btnTaiLai);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(new EmptyBorder(0, 20, 15, 20));
        bottomPanel.add(searchPanel, BorderLayout.NORTH);
        bottomPanel.add(scrollPane, BorderLayout.CENTER);

        add(topPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Sự kiện cac nut
        btnThem.addActionListener(e -> themLoaiGiay());
        btnSua.addActionListener(e -> suaLoaiGiay());
        btnXoa.addActionListener(e -> xoaLoaiGiay());
        btnMoi.addActionListener(e -> lamMoi());

        btnTim.addActionListener(e -> timKiem());
        btnTaiLai.addActionListener(e -> {
            txtTimKiem.setText("");
            taiDanhSach();
        });

        // Chon mot dong tren bang
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()
                    && table.getSelectedRow() >= 0) {

                int row = table.getSelectedRow();

                txtMaLoai.setText(
                    tableModel.getValueAt(row, 0).toString()
                );

                txtTenLoai.setText(
                    tableModel.getValueAt(row, 1).toString()
                );

                Object moTa = tableModel.getValueAt(row, 2);

                txtMoTa.setText(
                    moTa == null ? "" : moTa.toString()
                );
            }
        });

        taiDanhSach();
    }

    // Them mot dong vao form
    private void addFormRow(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            String label,
            JTextField field) {

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        field.setPreferredSize(new Dimension(300, 32));
        panel.add(field, gbc);
    }

    // Dinh dang nut
    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(button.getText().equals("XÓA")
                ? new Color(156, 60, 55) : new Color(42, 76, 53));
        button.setFont(new Font("Dialog", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setMargin(new Insets(7, 14, 7, 14));
        if (button.getText().equals("XÓA")) {
            GiaoDienUngDung.caiDatNutXoa(button);
        }
    }

    // Tai danh sach tu MySQL
    private void taiDanhSach() {
        try {
            tableModel = dao.getAll();
            table.setModel(tableModel);
        } catch (Exception e) {
            hienThiLoi(e);
        }
    }

    // Them loai giay
    private void themLoaiGiay() {

        String ten = txtTenLoai.getText().trim();
        String moTa = txtMoTa.getText().trim();

        if (ten.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Vui lòng nhập tên loại hàng!"
            );
            txtTenLoai.requestFocus();
            return;
        }

        try {
            if (dao.insert(ten, moTa)) {
                JOptionPane.showMessageDialog(
                    this, "Thêm loại hàng thành công!"
                );
                lamMoi();
            }
        } catch (Exception e) {
            hienThiLoi(e);
        }
    }

    // Sua loai giay
    private void suaLoaiGiay() {

        if (txtMaLoai.getText().isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Vui lòng chọn loại hàng cần sửa trên bảng!"
            );
            return;
        }

        String ten = txtTenLoai.getText().trim();
        String moTa = txtMoTa.getText().trim();

        if (ten.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Tên loại hàng không được để trống!"
            );
            return;
        }

        try {
            int ma = Integer.parseInt(txtMaLoai.getText());

            if (dao.update(ma, ten, moTa)) {
                JOptionPane.showMessageDialog(
                    this, "Cập nhật thành công!"
                );
                lamMoi();
            }
        } catch (Exception e) {
            hienThiLoi(e);
        }
    }

    // Xoa loai giay
    private void xoaLoaiGiay() {

        if (txtMaLoai.getText().isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Vui lòng chọn loại hàng cần xóa!"
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc chắn muốn xóa loại hàng này?",
            "Xác nhận xóa",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int ma = Integer.parseInt(txtMaLoai.getText());

            if (dao.delete(ma)) {
                JOptionPane.showMessageDialog(
                    this, "Xóa loại hàng thành công!"
                );
                lamMoi();
            }
        } catch (Exception e) {
            hienThiLoi(e);
        }
    }

    // Tìm kiếm
    private void timKiem() {

        String tuKhoa = txtTimKiem.getText().trim();

        try {
            table.setModel(dao.search(tuKhoa));
            table.setModel(tableModel);
        } catch (Exception e) {
            hienThiLoi(e);
        }
    }

    // Xoa trang form va tai lai du lieu
    private void lamMoi() {
        txtMaLoai.setText("");
        txtTenLoai.setText("");
        txtMoTa.setText("");
        txtTimKiem.setText("");
        table.clearSelection();
        taiDanhSach();
    }

    // Hien thi loi
    private void hienThiLoi(Exception e) {
        JOptionPane.showMessageDialog(
            this,
            e.getMessage(),
            "Lỗi",
            JOptionPane.ERROR_MESSAGE
        );
    }

    // Chạy riêng man hinh quan ly loai giay
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new QuanLyLoaiGiay().setVisible(true);
        });
    }
}
