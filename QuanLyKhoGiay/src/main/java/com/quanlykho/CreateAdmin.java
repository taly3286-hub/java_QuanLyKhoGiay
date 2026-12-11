
package com.quanlykho;

import com.quanlykho.connection.DBConnection;
import com.quanlykho.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class CreateAdmin {

    public static void main(String[] args) {

        String username = "admin";
        String password = "Admin@123";

        String checkSQL =
            "SELECT MaTK FROM TAIKHOAN WHERE TenDangNhap = ?";

        String insertSQL =
            "INSERT INTO TAIKHOAN "
            + "(TenDangNhap, MatKhau, HoTen, VaiTro, TrangThai) "
            + "VALUES (?, ?, ?, ?, 1)";

        try (Connection conn = DBConnection.getConnection()) {

            if (conn == null) {
                System.out.println("Khong ket noi duoc database!");
                return;
            }

            try (PreparedStatement check =
                    conn.prepareStatement(checkSQL)) {

                check.setString(1, username);

                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        System.out.println(
                            "Tai khoan admin da ton tai!"
                        );
                        return;
                    }
                }
            }

            String hashedPassword =
                PasswordUtil.hashPassword(password);

            try (PreparedStatement ps =
                    conn.prepareStatement(insertSQL)) {

                ps.setString(1, username);
                ps.setString(2, hashedPassword);
                ps.setString(3, "Quan tri vien");
                ps.setString(4, "ADMIN");

                ps.executeUpdate();

                System.out.println("TAO TAI KHOAN ADMIN THANH CONG!");
                System.out.println("Ten dang nhap: admin");
                System.out.println("Mat khau: Admin@123");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
