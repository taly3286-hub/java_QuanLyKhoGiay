
package com.quanlykho.dao;

import com.quanlykho.connection.DBConnection;
import com.quanlykho.util.PasswordUtil;
import com.quanlykho.util.Session;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AuthDAO {

    public boolean login(String username, String password) {

        String sql = "SELECT MaTK, TenDangNhap, MatKhau, HoTen, VaiTro "
                   + "FROM TAIKHOAN "
                   + "WHERE TenDangNhap = ? AND TrangThai = 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String storedPassword = rs.getString("MatKhau");

                    boolean valid = PasswordUtil.verifyPassword(
                        password, storedPassword
                    );

                    if (valid) {

                        int maTK = rs.getInt("MaTK");
                        String tenDangNhap = rs.getString("TenDangNhap");
                        String hoTen = rs.getString("HoTen");
                        String vaiTro = rs.getString("VaiTro");

                        Session.setUser(
                            maTK,
                            tenDangNhap,
                            hoTen,
                            vaiTro
                        );

                        return true;
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}
