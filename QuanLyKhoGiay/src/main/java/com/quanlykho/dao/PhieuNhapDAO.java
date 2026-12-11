
package com.quanlykho.dao;

import com.quanlykho.connection.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

public class PhieuNhapDAO {

    // Luu thong tin mot dong hang nhap
    public static class ChiTietNhap {

        private int maGiay;
        private int soLuong;
        private BigDecimal donGia;

        public ChiTietNhap(int maGiay, int soLuong,
                           BigDecimal donGia) {
            this.maGiay = maGiay;
            this.soLuong = soLuong;
            this.donGia = donGia;
        }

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

    // Luu phieu nhap va cap nhat ton kho
    public boolean themPhieuNhap(int maNCC, int maTK,
                                 String ghiChu,
                                 List<ChiTietNhap> danhSach) {

        if (maNCC <= 0 || maTK <= 0
                || danhSach == null || danhSach.isEmpty()) {
            return false;
        }

        String sqlPhieuNhap =
                "INSERT INTO PHIEUNHAP (MaNCC, MaTK, GhiChu) "
                + "VALUES (?, ?, ?)";

        String sqlChiTiet =
                "INSERT INTO CTPHIEUNHAP "
                + "(MaPN, MaGiay, SoLuong, DonGia) "
                + "VALUES (?, ?, ?, ?)";

        String sqlCapNhatTon =
                "UPDATE GIAY SET SoLuongTon = SoLuongTon + ? "
                + "WHERE MaGiay = ?";

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                int maPN;

                // Tao phieu nhap
                try (PreparedStatement ps = conn.prepareStatement(
                        sqlPhieuNhap, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, maNCC);
                    ps.setInt(2, maTK);
                    ps.setString(3, ghiChu);

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new Exception(
                                    "Khong lay duoc ma phieu nhap!");
                        }
                        maPN = rs.getInt(1);
                    }
                }

                // Luu chi tiet va cong ton kho
                try (PreparedStatement psCT =
                        conn.prepareStatement(sqlChiTiet);
                     PreparedStatement psTon =
                        conn.prepareStatement(sqlCapNhatTon)) {

                    for (ChiTietNhap ct : danhSach) {

                        if (ct.getMaGiay() <= 0
                                || ct.getSoLuong() <= 0
                                || ct.getDonGia() == null
                                || ct.getDonGia().compareTo(
                                        BigDecimal.ZERO) < 0) {
                            throw new Exception(
                                    "Du lieu chi tiet phieu nhap khong hop le!");
                        }

                        psCT.setInt(1, maPN);
                        psCT.setInt(2, ct.getMaGiay());
                        psCT.setInt(3, ct.getSoLuong());
                        psCT.setBigDecimal(4, ct.getDonGia());
                        psCT.executeUpdate();

                        psTon.setInt(1, ct.getSoLuong());
                        psTon.setInt(2, ct.getMaGiay());

                        int rows = psTon.executeUpdate();

                        if (rows == 0) {
                            throw new Exception(
                                    "Khong tim thay ma giay: "
                                    + ct.getMaGiay());
                        }
                    }
                }

                conn.commit();
                return true;

            } catch (Exception e) {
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
