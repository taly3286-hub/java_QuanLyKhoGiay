package com.quanlykho.view;

import com.quanlykho.dao.GiayDAO;
import com.quanlykho.util.GiaoDienUngDung;
import java.awt.*;
import java.math.BigDecimal;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Màn hình quản lý sản phẩm giấy, dùng chung biểu mẫu thêm và sửa. */
public class QuanLyGiay extends JPanel {

    private static final String[] COT_HANG = {
        "Mã giấy", "Tên giấy", "Mã loại", "Loại giấy", "Định lượng",
        "Kích thước", "Đơn vị tính", "Số lượng tồn", "Tồn tối thiểu", "Đơn giá"
    };

    private final GiayDAO dao = new GiayDAO();
    private final DefaultTableModel tableModel = new DefaultTableModel(COT_HANG, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTextField txtTimKiem = new JTextField();
    private final JTable table = new JTable(tableModel);
    private final JLabel lblTrangThai = new JLabel(" ");
    private Map<String, Integer> danhSachLoai;
    private JButton btnSua;
    private JButton btnXoa;

    public QuanLyGiay() {
        setLayout(new BorderLayout(0, 14));
        setBackground(new Color(242, 248, 243));
        setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Danh sách sản phẩm giấy");
        title.setFont(new Font("Dialog", Font.BOLD, 20));
        title.setForeground(new Color(42, 76, 53));
        JLabel subtitle = new JLabel("Tìm kiếm, thêm hoặc cập nhật thông tin sản phẩm giấy.");
        subtitle.setFont(new Font("Dialog", Font.PLAIN, 13));
        subtitle.setForeground(new Color(101, 119, 105));
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);

        JPanel searchLine = new JPanel(new BorderLayout(10, 0));
        searchLine.setOpaque(false);
        JLabel searchLabel = new JLabel("Tên giấy");
        searchLabel.setLabelFor(txtTimKiem);
        searchLine.add(searchLabel, BorderLayout.WEST);
        txtTimKiem.setPreferredSize(new Dimension(220, 36));
        searchLine.add(txtTimKiem, BorderLayout.CENTER);

        JButton btnTim = taoNut("Tìm kiếm", false);
        JButton btnHienTatCa = taoNut("Hiện tất cả", false);
        JPanel searchActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchActions.setOpaque(false);
        searchActions.add(btnTim);
        searchActions.add(btnHienTatCa);
        searchLine.add(searchActions, BorderLayout.EAST);

        JButton btnThem = taoNut("Thêm giấy", false);
        btnSua = taoNut("Sửa giấy", false);
        btnXoa = taoNut("Xóa giấy", true);
        btnSua.setEnabled(false);
        btnXoa.setEnabled(false);
        JPanel recordActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        recordActions.setOpaque(false);
        recordActions.add(btnThem);
        recordActions.add(btnSua);
        recordActions.add(btnXoa);

        JPanel toolbar = new JPanel(new BorderLayout(0, 10));
        toolbar.setOpaque(false);
        toolbar.add(searchLine, BorderLayout.NORTH);
        toolbar.add(recordActions, BorderLayout.SOUTH);

        JPanel top = new JPanel(new BorderLayout(0, 14));
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(toolbar, BorderLayout.CENTER);

        table.setFont(new Font("Dialog", Font.PLAIN, 13));
        table.setRowHeight(32);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Dialog", Font.BOLD, 12));
        table.getTableHeader().setReorderingAllowed(false);
        int[] doRongCot = {65, 250, 65, 120, 80, 75, 70, 90, 95, 100};
        for (int i = 0; i < doRongCot.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(doRongCot[i]);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 235, 225)),
                BorderFactory.createEmptyBorder(1, 1, 1, 1)));
        scroll.getViewport().setBackground(Color.WHITE);

        lblTrangThai.setFont(new Font("Dialog", Font.PLAIN, 12));
        lblTrangThai.setForeground(new Color(101, 119, 105));

        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(lblTrangThai, BorderLayout.SOUTH);

        btnThem.addActionListener(e -> moFormHang(false, -1));
        btnSua.addActionListener(e -> suaHang());
        btnXoa.addActionListener(e -> xoaHang());
        btnTim.addActionListener(e -> timKiem());
        txtTimKiem.addActionListener(e -> timKiem());
        btnHienTatCa.addActionListener(e -> {
            txtTimKiem.setText("");
            taiDanhSach();
        });
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean daChonHang = table.getSelectedRow() >= 0;
                btnSua.setEnabled(daChonHang);
                btnXoa.setEnabled(daChonHang);
            }
        });

        taiDanhSachLoai();
        taiDanhSach();
    }

    private JButton taoNut(String nhan, boolean nutXoa) {
        JButton button = new JButton(nhan);
        button.setFont(new Font("Dialog", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setMargin(new Insets(7, 14, 7, 14));
        if (nutXoa) {
            button.setBackground(new Color(252, 231, 229));
            button.setForeground(new Color(156, 60, 55));
            GiaoDienUngDung.caiDatNutXoa(button);
        } else {
            button.setBackground(new Color(207, 230, 211));
            button.setForeground(new Color(42, 76, 53));
        }
        return button;
    }

    private void addFormRow(JPanel panel, int row, int column,
            String label, JComponent field) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = row;
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.LINE_START;

        gbc.gridx = column;
        gbc.weightx = 0.18;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = column + 1;
        gbc.weightx = 0.32;
        field.setPreferredSize(new Dimension(220, 36));
        panel.add(field, gbc);
    }

    private void taiDanhSachLoai() {
        try {
            danhSachLoai = dao.getLoaiGiay();
        } catch (Exception e) {
            danhSachLoai = Map.of();
            hienThiLoi(e);
        }
    }

    private void taiDanhSach() {
        try {
            hienThiBang(dao.getAll());
        } catch (Exception e) {
            tableModel.setRowCount(0);
            lblTrangThai.setForeground(new Color(153, 74, 62));
            lblTrangThai.setText(ThongDiepLoi.chuanHoa(e.getMessage()));
        }
    }

    private void timKiem() {
        try {
            hienThiBang(dao.search(txtTimKiem.getText().trim()));
        } catch (Exception e) {
            hienThiLoi(e);
        }
    }

    private void hienThiBang(DefaultTableModel duLieu) {
        tableModel.setRowCount(0);
        for (int row = 0; row < duLieu.getRowCount(); row++) {
            Object[] values = new Object[duLieu.getColumnCount()];
            for (int column = 0; column < values.length; column++) {
                values[column] = duLieu.getValueAt(row, column);
            }
            tableModel.addRow(values);
        }
        table.clearSelection();
        lblTrangThai.setForeground(new Color(101, 119, 105));
        lblTrangThai.setText("Đang hiển thị " + tableModel.getRowCount() + " sản phẩm giấy.");
    }

    private void suaHang() {
        int row = table.getSelectedRow();
        if (row < 0) {
            thongBao("Vui lòng chọn sản phẩm giấy cần sửa.");
            return;
        }
        moFormHang(true, row);
    }

    private void xoaHang() {
        int row = table.getSelectedRow();
        if (row < 0) {
            thongBao("Vui lòng chọn sản phẩm giấy cần xóa.");
            return;
        }

        int maHang = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn có chắc chắn muốn xóa sản phẩm giấy này?",
                "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (dao.delete(maHang)) {
                thongBao("Xóa sản phẩm giấy thành công.");
                taiDanhSach();
            }
        } catch (Exception e) {
            hienThiLoi(e);
        }
    }

    /** Mở cùng một biểu mẫu cho thao tác thêm và cập nhật sản phẩm giấy. */
    private void moFormHang(boolean sua, int row) {
        if (danhSachLoai == null || danhSachLoai.isEmpty()) {
            taiDanhSachLoai();
        }
        if (danhSachLoai == null || danhSachLoai.isEmpty()) {
            thongBao("Chưa có loại giấy để chọn. Vui lòng kiểm tra danh sách loại giấy.");
            return;
        }

        JTextField txtMaHang = new JTextField();
        txtMaHang.setEditable(false);
        JTextField txtTenHang = new JTextField();
        JComboBox<String> cboLoaiHang = new JComboBox<>(
                danhSachLoai.keySet().toArray(String[]::new));
        JTextField txtDinhLuong = new JTextField();
        JTextField txtKichThuoc = new JTextField();
        JTextField txtDonVi = new JTextField();
        JTextField txtTonToiThieu = new JTextField();
        JTextField txtDonGia = new JTextField();

        if (sua) {
            txtMaHang.setText(giaTri(row, 0));
            txtTenHang.setText(giaTri(row, 1));
            cboLoaiHang.setSelectedItem(giaTri(row, 3));
            txtDinhLuong.setText(giaTri(row, 4));
            txtKichThuoc.setText(giaTri(row, 5));
            txtDonVi.setText(giaTri(row, 6));
            txtTonToiThieu.setText(giaTri(row, 8));
            txtDonGia.setText(giaTri(row, 9));
        }

        JPanel form = new JPanel(new GridBagLayout());
        addFormRow(form, 0, 0, "Mã giấy", txtMaHang);
        addFormRow(form, 0, 2, "Tên giấy", txtTenHang);
        addFormRow(form, 1, 0, "Loại giấy", cboLoaiHang);
        addFormRow(form, 1, 2, "Định lượng (gsm)", txtDinhLuong);
        addFormRow(form, 2, 0, "Kích thước", txtKichThuoc);
        addFormRow(form, 2, 2, "Đơn vị tính", txtDonVi);
        addFormRow(form, 3, 0, "Tồn tối thiểu", txtTonToiThieu);
        addFormRow(form, 3, 2, "Đơn giá", txtDonGia);

        JLabel title = new JLabel(sua ? "Cập nhật thông tin sản phẩm giấy" : "Thêm sản phẩm giấy mới");
        title.setFont(new Font("Dialog", Font.BOLD, 19));
        title.setForeground(new Color(42, 76, 53));
        JLabel subtitle = new JLabel("Nhập đầy đủ thông tin vào biểu mẫu bên dưới.");
        subtitle.setForeground(new Color(101, 119, 105));
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(title);
        heading.add(Box.createVerticalStrut(4));
        heading.add(subtitle);

        JPanel formCard = new JPanel(new BorderLayout());
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 235, 225)),
                new EmptyBorder(10, 12, 10, 12)));
        formCard.add(form, BorderLayout.CENTER);

        JButton btnHuy = new JButton("Hủy");
        JButton btnLuu = new JButton(sua ? "Lưu thay đổi" : "Thêm giấy");
        for (JButton button : new JButton[]{btnHuy, btnLuu}) {
            button.setFont(new Font("Dialog", Font.BOLD, 13));
            button.setFocusPainted(false);
            button.setMargin(new Insets(7, 14, 7, 14));
        }
        btnLuu.setBackground(new Color(199, 225, 203));
        btnLuu.setForeground(new Color(42, 76, 53));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(btnHuy);
        actions.add(btnLuu);

        JPanel dialogContent = new JPanel(new BorderLayout(0, 16));
        dialogContent.setBorder(new EmptyBorder(20, 22, 18, 22));
        dialogContent.add(heading, BorderLayout.NORTH);
        dialogContent.add(formCard, BorderLayout.CENTER);
        dialogContent.add(actions, BorderLayout.SOUTH);

        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner,
                sua ? "Sửa sản phẩm giấy" : "Thêm sản phẩm giấy",
                Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setContentPane(dialogContent);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setSize(790, 440);
        dialog.setMinimumSize(new Dimension(700, 410));
        dialog.setLocationRelativeTo(this);

        btnHuy.addActionListener(e -> dialog.dispose());
        btnLuu.addActionListener(e -> {
            if (!kiemTraDuLieu(txtTenHang, cboLoaiHang, txtDinhLuong,
                    txtKichThuoc, txtDonVi, txtTonToiThieu, txtDonGia)) {
                return;
            }
            try {
                String tenLoai = (String) cboLoaiHang.getSelectedItem();
                Integer maLoai = danhSachLoai.get(tenLoai);
                if (maLoai == null) {
                    thongBao(dialog, "Không xác định được loại giấy đã chọn.");
                    return;
                }
                Integer dinhLuong = txtDinhLuong.getText().trim().isEmpty()
                        ? null : Integer.valueOf(txtDinhLuong.getText().trim());
                int tonToiThieu = Integer.parseInt(txtTonToiThieu.getText().trim());
                double donGia = new BigDecimal(txtDonGia.getText().trim()).doubleValue();
                boolean daLuu = sua
                        ? dao.update(Integer.parseInt(txtMaHang.getText()),
                                txtTenHang.getText().trim(), maLoai, dinhLuong,
                                txtKichThuoc.getText().trim(), txtDonVi.getText().trim(),
                                tonToiThieu, donGia)
                        : dao.insert(txtTenHang.getText().trim(), maLoai, dinhLuong,
                                txtKichThuoc.getText().trim(), txtDonVi.getText().trim(),
                                tonToiThieu, donGia);

                if (daLuu) {
                    dialog.dispose();
                    txtTimKiem.setText("");
                    taiDanhSach();
                    thongBao(sua ? "Cập nhật sản phẩm giấy thành công." : "Thêm sản phẩm giấy thành công.");
                } else {
                    thongBao(dialog, "Chưa lưu được sản phẩm giấy. Vui lòng thử lại.");
                }
            } catch (Exception ex) {
                thongBao(dialog, ThongDiepLoi.chuanHoa(ex.getMessage()));
            }
        });
        dialog.setVisible(true);
    }

    private boolean kiemTraDuLieu(JTextField txtTenHang, JComboBox<String> cboLoaiHang,
            JTextField txtDinhLuong, JTextField txtKichThuoc, JTextField txtDonVi,
            JTextField txtTonToiThieu, JTextField txtDonGia) {
        if (txtTenHang.getText().trim().isEmpty()) {
            thongBao("Vui lòng nhập tên giấy.");
            txtTenHang.requestFocusInWindow();
            return false;
        }
        if (cboLoaiHang.getSelectedItem() == null) {
            thongBao("Vui lòng chọn loại giấy.");
            return false;
        }
        if (txtKichThuoc.getText().trim().isEmpty()
                || txtDonVi.getText().trim().isEmpty()) {
            thongBao("Vui lòng nhập kích thước và đơn vị tính.");
            return false;
        }
        try {
            if (!txtDinhLuong.getText().trim().isEmpty()
                    && Integer.parseInt(txtDinhLuong.getText().trim()) <= 0) {
                thongBao("Định lượng phải lớn hơn 0.");
                return false;
            }
            if (Integer.parseInt(txtTonToiThieu.getText().trim()) < 0) {
                thongBao("Tồn tối thiểu không được âm.");
                return false;
            }
            if (new BigDecimal(txtDonGia.getText().trim()).compareTo(BigDecimal.ZERO) < 0) {
                thongBao("Đơn giá không được âm.");
                return false;
            }
        } catch (NumberFormatException e) {
            thongBao("Định lượng, tồn tối thiểu và đơn giá phải là số hợp lệ.");
            return false;
        }
        return true;
    }

    private String giaTri(int row, int column) {
        Object value = tableModel.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private void thongBao(String message) {
        JOptionPane.showMessageDialog(this, message);
    }

    private void thongBao(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message);
    }

    private void hienThiLoi(Exception e) {
        JOptionPane.showMessageDialog(this, ThongDiepLoi.chuanHoa(e.getMessage()),
                "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    public void refreshData() {
        taiDanhSachLoai();
        taiDanhSach();
    }
}
