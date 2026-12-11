
package com.quanlykho.dao;

import com.quanlykho.connection.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.table.DefaultTableModel;

public class GiayDAO {

    // Lay danh sach giay va ten loai giay
    public DefaultTableModel getAll() {

        DefaultTableModel model = new DefaultTableModel(
            new String[]{
                "Ma giay", "Ten giay", "Ma loai", "Ten loai",
                "Dinh luong", "Kich thuoc", "Don vi",
                "Ton kho", "Ton toi thieu", "Don gia"
            }, 0
        );

        String sql = """
            SELECT g.MaGiay, g.TenGiay, g.MaLoai, l.TenLoai,
                   g.DinhLuong, g.KichThuoc, g.DonViTinh,
                   g.SoLuongTon, g.TonToiThieu, g.DonGia
            FROM GIAY g
            JOIN LOAIGIAY l ON g.MaLoai = l.MaLoai
            ORDER BY g.MaGiay
            """;

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Khong ket noi duoc MySQL!");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("MaGiay"),
                        rs.getString("TenGiay"),
                        rs.getInt("MaLoai"),
                        rs.getString("TenLoai"),
                        rs.getObject("DinhLuong"),
                        rs.getString("KichThuoc"),
                        rs.getString("DonViTinh"),
                        rs.getInt("SoLuongTon"),
                        rs.getInt("TonToiThieu"),
                        rs.getBigDecimal("DonGia")
                    });
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Loi tai danh sach giay: " + e.getMessage(), e
            );
        }

        return model;
    }

    // Lay danh sach loai giay de dua vao ComboBox
    public Map<String, Integer> getLoaiGiay() {

        Map<String, Integer> danhSach = new LinkedHashMap<>();

        String sql = "SELECT MaLoai, TenLoai FROM LOAIGIAY ORDER BY TenLoai";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Khong ket noi duoc MySQL!");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    danhSach.put(
                        rs.getString("TenLoai"),
                        rs.getInt("MaLoai")
                    );
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Loi tai danh sach loai giay: " + e.getMessage(), e
            );
        }

        return danhSach;
    }

    // Them giay moi
    public boolean insert(
        String tenGiay, int maLoai, Integer dinhLuong,
        String kichThuoc, String donVi, int tonToiThieu,
        double donGia
    ) {

        String sql = """
            INSERT INTO GIAY
            (TenGiay, MaLoai, DinhLuong, KichThuoc,
             DonViTinh, SoLuongTon, TonToiThieu, DonGia)
            VALUES (?, ?, ?, ?, ?, 0, ?, ?)
            """;

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Khong ket noi duoc MySQL!");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, tenGiay);
                ps.setInt(2, maLoai);

                if (dinhLuong == null) {
                    ps.setNull(3, java.sql.Types.INTEGER);
                } else {
                    ps.setInt(3, dinhLuong);
                }

                ps.setString(4, kichThuoc);
                ps.setString(5, donVi);
                ps.setInt(6, tonToiThieu);
                ps.setDouble(7, donGia);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Loi them giay: " + e.getMessage(), e
            );
        }
    }

    // Cap nhat thong tin giay
    public boolean update(
        int maGiay, String tenGiay, int maLoai,
        Integer dinhLuong, String kichThuoc, String donVi,
        int tonToiThieu, double donGia
    ) {

        String sql = """
            UPDATE GIAY
            SET TenGiay = ?, MaLoai = ?, DinhLuong = ?,
                KichThuoc = ?, DonViTinh = ?,
                TonToiThieu = ?, DonGia = ?
            WHERE MaGiay = ?
            """;

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Khong ket noi duoc MySQL!");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, tenGiay);
                ps.setInt(2, maLoai);

                if (dinhLuong == null) {
                    ps.setNull(3, java.sql.Types.INTEGER);
                } else {
                    ps.setInt(3, dinhLuong);
                }

                ps.setString(4, kichThuoc);
                ps.setString(5, donVi);
                ps.setInt(6, tonToiThieu);
                ps.setDouble(7, donGia);
                ps.setInt(8, maGiay);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Loi cap nhat giay: " + e.getMessage(), e
            );
        }
    }

    // Xoa giay
    public boolean delete(int maGiay) {

        String sql = "DELETE FROM GIAY WHERE MaGiay = ?";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Khong ket noi duoc MySQL!");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, maGiay);
                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Khong the xoa giay. Mat hang co the da co lich su "
                + "nhap hoac xuat kho.\n" + e.getMessage(), e
            );
        }
    }

    // Tim kiem giay theo ten
    public DefaultTableModel search(String tuKhoa) {

        DefaultTableModel model = new DefaultTableModel(
            new String[]{
                "Ma giay", "Ten giay", "Ma loai", "Ten loai",
                "Dinh luong", "Kich thuoc", "Don vi",
                "Ton kho", "Ton toi thieu", "Don gia"
            }, 0
        );

        String sql = """
            SELECT g.MaGiay, g.TenGiay, g.MaLoai, l.TenLoai,
                   g.DinhLuong, g.KichThuoc, g.DonViTinh,
                   g.SoLuongTon, g.TonToiThieu, g.DonGia
            FROM GIAY g
            JOIN LOAIGIAY l ON g.MaLoai = l.MaLoai
            WHERE g.TenGiay LIKE ?
            ORDER BY g.MaGiay
            """;

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Khong ket noi duoc MySQL!");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, "%" + tuKhoa + "%");

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        model.addRow(new Object[]{
                            rs.getInt("MaGiay"),
                            rs.getString("TenGiay"),
                            rs.getInt("MaLoai"),
                            rs.getString("TenLoai"),
                            rs.getObject("DinhLuong"),
                            rs.getString("KichThuoc"),
                            rs.getString("DonViTinh"),
                            rs.getInt("SoLuongTon"),
                            rs.getInt("TonToiThieu"),
                            rs.getBigDecimal("DonGia")
                        });
                    }
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Loi tim kiem giay: " + e.getMessage(), e
            );
        }

        return model;
    }
}
