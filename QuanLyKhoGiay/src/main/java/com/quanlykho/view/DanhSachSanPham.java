package com.quanlykho.view;

import com.quanlykho.dao.GiayDAO;
import com.quanlykho.util.GiaoDienUngDung;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Danh mục giấy: xem và tìm kiếm toàn bộ sản phẩm giấy trong kho. */
public class DanhSachSanPham extends JFrame {

    static {
        GiaoDienUngDung.caiDat();
    }

    private final GiayDAO giayDAO = new GiayDAO();
    private final JTextField txtTimKiem = new JTextField(24);
    private final JTable table = new JTable();

    public DanhSachSanPham() {
        setTitle("Danh mục sản phẩm giấy");
        setSize(1120, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setBorder(new EmptyBorder(24, 28, 24, 28));

        JLabel title = new JLabel("Danh mục sản phẩm giấy");
        title.setFont(new Font("Dialog", Font.BOLD, 25));
        title.setForeground(new Color(55, 92, 68));

        JLabel subtitle = new JLabel("Danh sách tất cả sản phẩm giấy hiện có trong kho");
        subtitle.setFont(new Font("Dialog", Font.PLAIN, 14));
        subtitle.setForeground(new Color(105, 116, 128));

        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setOpaque(false);
        heading.add(title);
        heading.add(Box.createVerticalStrut(6));
        heading.add(subtitle);

        JButton btnTim = new JButton("Tìm kiếm");
        JButton btnTaiLai = new JButton("Hiện tất cả");
        styleButton(btnTim);
        styleButton(btnTaiLai);

        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        search.setOpaque(false);
        JLabel searchLabel = new JLabel("Tên giấy");
        searchLabel.setFont(new Font("Dialog", Font.PLAIN, 14));
        txtTimKiem.setFont(new Font("Dialog", Font.PLAIN, 14));
        txtTimKiem.setPreferredSize(new Dimension(260, 38));
        txtTimKiem.putClientProperty("JComponent.roundRect", true);
        search.add(searchLabel);
        search.add(txtTimKiem);
        search.add(btnTim);
        search.add(btnTaiLai);

        JPanel north = new JPanel(new BorderLayout(12, 18));
        north.setOpaque(false);
        north.add(heading, BorderLayout.NORTH);
        north.add(search, BorderLayout.SOUTH);

        table.setFont(new Font("Dialog", Font.PLAIN, 13));
        table.setRowHeight(30);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setFont(new Font("Dialog", Font.BOLD, 13));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(225, 231, 237)));

        root.add(north, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);
        setContentPane(root);

        btnTim.addActionListener(e -> timKiem());
        txtTimKiem.addActionListener(e -> timKiem());
        btnTaiLai.addActionListener(e -> {
            txtTimKiem.setText("");
            taiTatCa();
        });
        taiTatCa();
    }

    private void styleButton(JButton button) {
        button.setFont(new Font("Dialog", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setMargin(new Insets(7, 14, 7, 14));
    }

    private void taiTatCa() {
        capNhatBang(giayDAO.getAll());
    }

    private void timKiem() {
        String tuKhoa = txtTimKiem.getText().trim();
        capNhatBang(tuKhoa.isEmpty() ? giayDAO.getAll() : giayDAO.search(tuKhoa));
    }

    private void capNhatBang(DefaultTableModel model) {
        model.setColumnIdentifiers(new String[]{
            "Mã giấy", "Tên giấy", "Mã loại", "Loại giấy", "Định lượng",
            "Kích thước", "Đơn vị", "Tồn kho", "Tồn tối thiểu", "Đơn giá"
        });
        table.setModel(model);
        int[] widths = {70, 170, 75, 130, 95, 110, 85, 85, 110, 120};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }
}
