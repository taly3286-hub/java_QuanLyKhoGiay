
package com.quanlykho.connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/QuanLyKhoGiay_DuLieuThat"
        + "?useSSL=false"
        + "&serverTimezone=Asia/Ho_Chi_Minh"
        + "&characterEncoding=UTF-8"
        + "&allowPublicKeyRetrieval=true";

    private static final String USER = "root";

    // Thay bằng mật khẩu MySQL bạn đã dùng trong Workbench
    private static final String PASSWORD = "123456";

    public static Connection getConnection() {
        try {
            Connection conn = DriverManager.getConnection(
                URL, USER, PASSWORD
            );

            System.out.println("Ket noi MySQL thanh cong!");
            return conn;

        } catch (SQLException e) {
            System.out.println("Ket noi MySQL that bai!");
            e.printStackTrace();
            return null;
        }
    }
}
