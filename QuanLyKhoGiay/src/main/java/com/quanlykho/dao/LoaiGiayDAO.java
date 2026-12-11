
package com.quanlykho.dao;

import com.quanlykho.connection.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

public class LoaiGiayDAO {

    // Lay toan bo danh sach loai giay
    public DefaultTableModel getAll() {

        DefaultTableModel model = new DefaultTableModel(
            new String[]{"Ma loai", "Ten loai giay", "Mo ta"}, 0
        );

        String sql = "SELECT MaLoai, TenLoai, MoTa "
                   + "FROM LOAIGIAY ORDER BY MaLoai";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Khong ket noi duoc MySQL!");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getInt("MaLoai"),
                        rs.getString("TenLoai"),
                        rs.getString("MoTa")
                    });
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Loi tai danh sach loai giay: "
                    + e.getMessage(), e);
        }

        return model;
    }

    // Them loai giay
    public boolean insert(String tenLoai, String moTa) {

        String sql = "INSERT INTO LOAIGIAY (TenLoai, MoTa) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Khong ket noi duoc MySQL!");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, tenLoai);
                ps.setString(2, moTa);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Loi them loai giay: "
                    + e.getMessage(), e);
        }
    }

    // Cap nhat loai giay
    public boolean update(int maLoai, String tenLoai, String moTa) {

        String sql = "UPDATE LOAIGIAY SET TenLoai = ?, MoTa = ? "
                   + "WHERE MaLoai = ?";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Khong ket noi duoc MySQL!");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, tenLoai);
                ps.setString(2, moTa);
                ps.setInt(3, maLoai);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Loi cap nhat loai giay: "
                    + e.getMessage(), e);
        }
    }

    // Xoa loai giay
    public boolean delete(int maLoai) {

        String sql = "DELETE FROM LOAIGIAY WHERE MaLoai = ?";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Khong ket noi duoc MySQL!");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, maLoai);

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Khong the xoa loai giay. Co the loai giay dang "
                + "duoc su dung trong danh sach giay.\n"
                + e.getMessage(), e
            );
        }
    }

    // Tim kiem theo ten loai giay
    public DefaultTableModel search(String tuKhoa) {

        DefaultTableModel model = new DefaultTableModel(
            new String[]{"Ma loai", "Ten loai giay", "Mo ta"}, 0
        );

        String sql = "SELECT MaLoai, TenLoai, MoTa "
                   + "FROM LOAIGIAY WHERE TenLoai LIKE ? "
                   + "ORDER BY MaLoai";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                throw new SQLException("Khong ket noi duoc MySQL!");
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, "%" + tuKhoa + "%");

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        model.addRow(new Object[]{
                            rs.getInt("MaLoai"),
                            rs.getString("TenLoai"),
                            rs.getString("MoTa")
                        });
                    }
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Loi tim kiem: "
                    + e.getMessage(), e);
        }

        return model;
    }
}
