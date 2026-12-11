
package com.quanlykho.dao;

import com.quanlykho.connection.DBConnection;
import java.sql.*;
import java.util.List;
import java.math.BigDecimal;

public class PhieuXuatDAO {

    // Luu thong tin tung mat hang trong phieu xuat
    public static class ChiTietXuat {

        private int maGiay;
        private int soLuong;
        private BigDecimal donGia;

        public ChiTietXuat(int maGiay, int soLuong,
                           BigDecimal donGia) {
            this.maGiay = maGiay;
            this.soLuong = soLuong;
            this.donGia = donGia;
        }

        // Cac ham getter de giao dien su dung
        public int getMaGiay() {
            return maGiay;
        }

        public int getSoLuong() {
            return soLuong;
        }

        public BigDecimal getDonGia() {
            return donGia;
        }
    }

    // Them phieu xuat va cap nhat ton kho
    public boolean themPhieuXuat(int maTK, String nguoiNhan,
                                 String ghiChu,
                                 List<ChiTietXuat> danhSach) {

        if (maTK <= 0 || danhSach == null || danhSach.isEmpty()) {
            return false;
        }

        String sqlPhieu = "INSERT INTO PHIEUXUAT "
                + "(MaTK, TenNguoiNhan, GhiChu) VALUES (?, ?, ?)";

        String sqlTon = "UPDATE GIAY "
                + "SET SoLuongTon = SoLuongTon - ? "
                + "WHERE MaGiay = ? AND SoLuongTon >= ?";

        String sqlCT = "INSERT INTO CTPHIEUXUAT "
                + "(MaPX, MaGiay, SoLuong, DonGia) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                int maPX;

                // Tao phieu xuat
                try (PreparedStatement ps = conn.prepareStatement(
                        sqlPhieu, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, maTK);
                    ps.setString(2, nguoiNhan);
                    ps.setString(3, ghiChu);

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException(
                                    "Khong lay duoc ma phieu xuat!");
                        }

                        maPX = rs.getInt(1);
                    }
                }

                // Cap nhat ton kho va them chi tiet phieu
                try (PreparedStatement psTon =
                             conn.prepareStatement(sqlTon);
                     PreparedStatement psCT =
                             conn.prepareStatement(sqlCT)) {

                    for (ChiTietXuat ct : danhSach) {

                        if (ct.maGiay <= 0 || ct.soLuong <= 0
                                || ct.donGia == null
                                || ct.donGia.compareTo(BigDecimal.ZERO) < 0) {

                            throw new SQLException(
                                    "Thong tin chi tiet xuat khong hop le!");
                        }

                        // Tru so luong ton kho
                        psTon.setInt(1, ct.maGiay > 0 ? ct.soLuong : 0);
                        psTon.setInt(2, ct.maGiay);
                        psTon.setInt(3, ct.soLuong);

                        int ketQua = psTon.executeUpdate();

                        if (ketQua == 0) {
                            throw new SQLException(
                                    "Khong du ton kho cho ma giay "
                                    + ct.maGiay);
                        }

                        // Luu chi tiet phieu xuat
                        psCT.setInt(1, maPX);
                        psCT.setInt(2, ct.maGiay);
                        psCT.setInt(3, ct.soLuong);
                        psCT.setBigDecimal(4, ct.donGia);

                        psCT.executeUpdate();
                    }
                }

                // Hoan tat giao dich
                conn.commit();
                return true;

            } catch (Exception e) {

                // Co loi thi huy toan bo giao dich
                conn.rollback();
                e.printStackTrace();
                return false;

            } finally {
                conn.setAutoCommit(true);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
