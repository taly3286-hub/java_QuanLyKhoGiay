
package com.quanlykho.dao;

import com.quanlykho.connection.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

public class NhaCungCapDAO {

    public static final String DEFAULT_SUPPLIER_NAME = "Công ty giấy bìa ABC";
    private static final String PREVIOUS_DEFAULT_SUPPLIER_NAME = "NHÀ CUNG CẤP";

    /** Tạo nhà cung cấp dùng chung cho các phiếu nhập nếu chưa có. */
    public void ensureDefaultSupplier() {
        String checkSql = "SELECT MaNCC FROM NHACUNGCAP "
                + "WHERE UPPER(TRIM(TenNCC)) = UPPER(?) LIMIT 1";
        String renameSql = "UPDATE NHACUNGCAP SET TenNCC = ? "
                + "WHERE UPPER(TRIM(TenNCC)) = UPPER(?) LIMIT 1";
        String insertSql = "INSERT INTO NHACUNGCAP "
                + "(TenNCC, SoDienThoai, DiaChi, Email) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                throw new SQLException("Không kết nối được MySQL.");
            }

            try (PreparedStatement check = conn.prepareStatement(checkSql)) {
                check.setString(1, DEFAULT_SUPPLIER_NAME);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        return;
                    }
                }
            }

            try (PreparedStatement rename = conn.prepareStatement(renameSql)) {
                rename.setString(1, DEFAULT_SUPPLIER_NAME);
                rename.setString(2, PREVIOUS_DEFAULT_SUPPLIER_NAME);
                if (rename.executeUpdate() > 0) {
                    return;
                }
            }

            try (PreparedStatement insert = conn.prepareStatement(insertSql)) {
                insert.setString(1, DEFAULT_SUPPLIER_NAME);
                insert.setString(2, "");
                insert.setString(3, "");
                insert.setString(4, "");
                insert.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException(
                    "Không thể tạo nhà cung cấp mặc định: " + e.getMessage(), e
            );
        }
    }

    // Lay tat ca nha cung cap
    public DefaultTableModel getAll() {

        DefaultTableModel model = new DefaultTableModel(
            new String[]{
                "Ma NCC", "Ten nha cung cap",
                "So dien thoai", "Dia chi", "Email"
            }, 0
        );

        String sql = "SELECT MaNCC, TenNCC, SoDienThoai, DiaChi, Email "
                   + "FROM NHACUNGCAP ORDER BY MaNCC";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Khong ket noi duoc MySQL!");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("MaNCC"),
                        rs.getString("TenNCC"),
                        rs.getString("SoDienThoai"),
                        rs.getString("DiaChi"),
                        rs.getString("Email")
                    });
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Loi tai danh sach nha cung cap: " + e.getMessage(), e
            );
        }

        return model;
    }

    // Them nha cung cap
    public boolean insert(
        String ten, String dienThoai, String diaChi, String email
    ) {

        String sql = "INSERT INTO NHACUNGCAP "
                   + "(TenNCC, SoDienThoai, DiaChi, Email) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Khong ket noi duoc MySQL!");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, ten);
                ps.setString(2, dienThoai);
                ps.setString(3, diaChi);
                ps.setString(4, email);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Loi them nha cung cap: " + e.getMessage(), e
            );
        }
    }

    // Cap nhat nha cung cap
    public boolean update(
        int maNCC, String ten, String dienThoai,
        String diaChi, String email
    ) {

        String sql = "UPDATE NHACUNGCAP SET TenNCC = ?, "
                   + "SoDienThoai = ?, DiaChi = ?, Email = ? "
                   + "WHERE MaNCC = ?";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Khong ket noi duoc MySQL!");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, ten);
                ps.setString(2, dienThoai);
                ps.setString(3, diaChi);
                ps.setString(4, email);
                ps.setInt(5, maNCC);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Loi cap nhat nha cung cap: " + e.getMessage(), e
            );
        }
    }

    // Xoa nha cung cap
    public boolean delete(int maNCC) {

        String sql = "DELETE FROM NHACUNGCAP WHERE MaNCC = ?";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Khong ket noi duoc MySQL!");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, maNCC);
                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Khong the xoa nha cung cap. Nha cung cap co the "
                + "da duoc su dung trong phieu nhap kho.\n"
                + e.getMessage(), e
            );
        }
    }

    // Tim kiem theo ten hoac so dien thoai
    public DefaultTableModel search(String tuKhoa) {

        DefaultTableModel model = new DefaultTableModel(
            new String[]{
                "Ma NCC", "Ten nha cung cap",
                "So dien thoai", "Dia chi", "Email"
            }, 0
        );

        String sql = "SELECT MaNCC, TenNCC, SoDienThoai, DiaChi, Email "
                   + "FROM NHACUNGCAP "
                   + "WHERE TenNCC LIKE ? OR SoDienThoai LIKE ? "
                   + "ORDER BY MaNCC";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Khong ket noi duoc MySQL!");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                String key = "%" + tuKhoa + "%";
                ps.setString(1, key);
                ps.setString(2, key);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        model.addRow(new Object[]{
                            rs.getInt("MaNCC"),
                            rs.getString("TenNCC"),
                            rs.getString("SoDienThoai"),
                            rs.getString("DiaChi"),
                            rs.getString("Email")
                        });
                    }
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Loi tim kiem nha cung cap: " + e.getMessage(), e
            );
        }

        return model;
    }
}
