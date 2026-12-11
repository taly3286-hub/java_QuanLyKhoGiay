
package com.quanlykho.view;

import com.quanlykho.dao.NhaCungCapDAO;
import com.quanlykho.util.GiaoDienUngDung;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class QuanLyNhaCungCap extends JPanel {

    private JTextField txtMaNCC;
    private JTextField txtTenNCC;
    private JTextField txtSoDienThoai;
    private JTextField txtDiaChi;
    private JTextField txtEmail;
    private JTextField txtTimKiem;

    private JTable table;
    private DefaultTableModel tableModel;

    private final NhaCungCapDAO dao = new NhaCungCapDAO();

    public QuanLyNhaCungCap() {
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("QUẢN LÝ NHÀ CUNG CẤP");
        title.setFont(new Font("Dialog", Font.BOLD, 25));
        title.setForeground(new Color(55, 92, 68));
        title.setBorder(new EmptyBorder(20, 20, 10, 20));
        add(title, BorderLayout.NORTH);

        // Form thong tin
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createTitledBorder(
            "Thông tin nhà cung cấp"
        ));

        txtMaNCC = new JTextField();
        txtMaNCC.setEditable(false);

        txtTenNCC = new JTextField();
        txtSoDienThoai = new JTextField();
        txtDiaChi = new JTextField();
        txtEmail = new JTextField();

        addFormRow(form, 0, "Mã nhà cung cấp:", txtMaNCC);
        addFormRow(form, 1, "Tên nhà cung cấp:", txtTenNCC);
        addFormRow(form, 2, "Số điện thoại:", txtSoDienThoai);
        addFormRow(form, 3, "Địa chỉ:", txtDiaChi);
        addFormRow(form, 4, "Email:", txtEmail);

        // Nut chuc nang
        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 8, 6)
        );

        JButton btnThem = new JButton("THÊM");
        JButton btnSua = new JButton("SỬA");
        JButton btnXoa = new JButton("XÓA");
        JButton btnMoi = new JButton("LÀM MỚI");

        styleButton(btnThem, new Color(199, 225, 203));
        styleButton(btnSua, new Color(220, 239, 223));
        styleButton(btnXoa, new Color(252, 231, 229));
        styleButton(btnMoi, new Color(220, 239, 223));

        buttons.add(btnThem);
        buttons.add(btnSua);
        buttons.add(btnXoa);
        buttons.add(btnMoi);

        JPanel formArea = new JPanel(new BorderLayout());
        formArea.setBorder(new EmptyBorder(0, 20, 0, 20));
        formArea.add(form, BorderLayout.CENTER);
        formArea.add(buttons, BorderLayout.SOUTH);
        formArea.setMinimumSize(new Dimension(300, 270));

        // Bang danh sach
        tableModel = new DefaultTableModel(
            new String[]{
                "Mã NCC", "Tên nhà cung cấp",
                "Số điện thoại", "Địa chỉ", "Email"
            }, 0
        );

        table = new JTable(tableModel);
        table.setFont(new Font("Dialog", Font.PLAIN, 15));
        table.getTableHeader().setFont(
            new Font("Dialog", Font.BOLD, 15)
        );

        table.setFillsViewportHeight(true);
        table.setRowHeight(34);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder(
            "Danh sách nhà cung cấp"
        ));
        scroll.setMinimumSize(new Dimension(300, 155));

        // Tìm kiếm
        txtTimKiem = new JTextField();
        txtTimKiem.setFont(new Font("Dialog", Font.PLAIN, 15));
        txtTimKiem.setPreferredSize(new Dimension(220, 38));
        txtTimKiem.putClientProperty("JComponent.roundRect", true);

        JButton btnTim = new JButton("Tìm kiếm");
        JButton btnTaiLai = new JButton("Hiện tất cả");

        JPanel searchField = new JPanel(new BorderLayout(8, 0));
        JLabel lblTimKiem = new JLabel("Tên hoặc số điện thoại");
        lblTimKiem.setFont(new Font("Dialog", Font.PLAIN, 15));
        searchField.add(lblTimKiem, BorderLayout.WEST);
        searchField.add(txtTimKiem, BorderLayout.CENTER);

        JPanel searchButtons = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );
        searchButtons.add(btnTim);
        searchButtons.add(btnTaiLai);

        JPanel searchPanel = new JPanel(new BorderLayout(12, 0));
        searchPanel.setBorder(new EmptyBorder(0, 0, 8, 0));
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButtons, BorderLayout.EAST);

        JPanel listArea = new JPanel(new BorderLayout(0, 8));
        listArea.setBorder(new EmptyBorder(0, 20, 15, 20));
        listArea.add(searchPanel, BorderLayout.NORTH);
        listArea.add(scroll, BorderLayout.CENTER);
        listArea.setMinimumSize(new Dimension(300, 190));

        JSplitPane contentSplit = new JSplitPane(
            JSplitPane.VERTICAL_SPLIT, formArea, listArea
        );
        contentSplit.setBorder(null);
        contentSplit.setContinuousLayout(true);
        contentSplit.setResizeWeight(0.58);
        contentSplit.setDividerSize(8);
        contentSplit.setDividerLocation(0.58);
        add(contentSplit, BorderLayout.CENTER);

        // Sự kiện nut
        btnThem.addActionListener(e -> themNCC());
        btnSua.addActionListener(e -> suaNCC());
        btnXoa.addActionListener(e -> xoaNCC());
        btnMoi.addActionListener(e -> lamMoi());

        btnTim.addActionListener(e -> timKiem());

        btnTaiLai.addActionListener(e -> {
            txtTimKiem.setText("");
            taiDanhSach();
        });

        // Chon dong tren bang
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()
                    && table.getSelectedRow() >= 0) {

                int row = table.getSelectedRow();

                txtMaNCC.setText(
                    tableModel.getValueAt(row, 0).toString()
                );

                txtTenNCC.setText(
                    tableModel.getValueAt(row, 1).toString()
                );

                txtSoDienThoai.setText(
                    giaTri(row, 2)
                );

                txtDiaChi.setText(
                    giaTri(row, 3)
                );

                txtEmail.setText(
                    giaTri(row, 4)
                );
            }
        });

        taiDanhSach();
    }

    // Tao mot dong tren form
    private void addFormRow(
        JPanel panel, int row, String label, JTextField field
    ) {

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Dialog", Font.PLAIN, 15));
        field.setFont(new Font("Dialog", Font.PLAIN, 15));
        field.setPreferredSize(new Dimension(300, 38));

        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.WEST;
        labelConstraints.insets = new Insets(6, 8, 6, 12);
        panel.add(lbl, labelConstraints);

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.weightx = 1;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.insets = new Insets(6, 0, 6, 8);
        panel.add(field, fieldConstraints);
    }

    private void styleButton(JButton button, Color color) {
        button.setBackground(color);
        button.setForeground(button.getText().equals("XÓA")
                ? new Color(156, 60, 55)
                : color.getGreen() < 150 ? Color.WHITE : new Color(42, 76, 53));
        button.setFont(new Font("Dialog", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setMargin(new Insets(7, 16, 7, 16));
        if (button.getText().equals("XÓA")) {
            GiaoDienUngDung.caiDatNutXoa(button);
        }
    }

    private String giaTri(int row, int column) {
        Object value = tableModel.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    // Tai danh sach tu MySQL
    private void taiDanhSach() {
        try {
            hienThiBang(dao.getAll());
        } catch (Exception e) {
            hienThiLoi(e);
        }
    }

    // Kiểm tra thong tin
    private boolean kiemTra() {

        if (txtTenNCC.getText().trim().isEmpty()) {
            thongBao("Vui lòng nhập tên nhà cung cấp!");
            txtTenNCC.requestFocus();
            return false;
        }

        String dienThoai = txtSoDienThoai.getText().trim();
        String email = txtEmail.getText().trim();

        if (!dienThoai.isEmpty()
                && !dienThoai.matches("[0-9+() .-]{8,20}")) {
            thongBao("Số điện thoại không hợp lệ!");
            return false;
        }

        if (!email.isEmpty()
                && !email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            thongBao("Email không hợp lệ!");
            return false;
        }

        return true;
    }

    // Them nha cung cap
    private void themNCC() {

        if (!kiemTra()) {
            return;
        }

        try {
            boolean result = dao.insert(
                txtTenNCC.getText().trim(),
                txtSoDienThoai.getText().trim(),
                txtDiaChi.getText().trim(),
                txtEmail.getText().trim()
            );

            if (result) {
                thongBao("Thêm nhà cung cấp thành công!");
                lamMoi();
            }

        } catch (Exception e) {
            hienThiLoi(e);
        }
    }

    // Sua nha cung cap
    private void suaNCC() {

        if (txtMaNCC.getText().isEmpty()) {
            thongBao("Vui lòng chọn nhà cung cấp cần sửa!");
            return;
        }

        if (!kiemTra()) {
            return;
        }

        try {
            boolean result = dao.update(
                Integer.parseInt(txtMaNCC.getText()),
                txtTenNCC.getText().trim(),
                txtSoDienThoai.getText().trim(),
                txtDiaChi.getText().trim(),
                txtEmail.getText().trim()
            );

            if (result) {
                thongBao("Cập nhật nhà cung cấp thành công!");
                lamMoi();
            }

        } catch (Exception e) {
            hienThiLoi(e);
        }
    }

    // Xoa nha cung cap
    private void xoaNCC() {

        if (txtMaNCC.getText().isEmpty()) {
            thongBao("Vui lòng chọn nhà cung cấp cần xóa!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc chắn muốn xóa nhà cung cấp này?",
            "Xác nhận xóa",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean result = dao.delete(
                Integer.parseInt(txtMaNCC.getText())
            );

            if (result) {
                thongBao("Xóa nhà cung cấp thành công!");
                lamMoi();
            }

        } catch (Exception e) {
            hienThiLoi(e);
        }
    }

    // Tìm kiếm
    private void timKiem() {

        try {
            hienThiBang(dao.search(txtTimKiem.getText().trim()));
        } catch (Exception e) {
            hienThiLoi(e);
        }
    }

    private void hienThiBang(DefaultTableModel duLieu) {
        duLieu.setColumnIdentifiers(new String[]{
            "Mã nhà cung cấp", "Tên nhà cung cấp", "Số điện thoại", "Địa chỉ", "Email"
        });
        tableModel = duLieu;
        table.setModel(tableModel);
        table.setRowHeight(30);
    }

    // Làm mới
    private void lamMoi() {
        txtMaNCC.setText("");
        txtTenNCC.setText("");
        txtSoDienThoai.setText("");
        txtDiaChi.setText("");
        txtEmail.setText("");
        txtTimKiem.setText("");

        table.clearSelection();
        taiDanhSach();
    }

    private void thongBao(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private void hienThiLoi(Exception e) {
        JOptionPane.showMessageDialog(
            this,
            ThongDiepLoi.chuanHoa(e.getMessage()),
            "Lỗi",
            JOptionPane.ERROR_MESSAGE
        );
    }

    public void refreshData() {
        taiDanhSach();
    }
}
