package com.quanlykho;

import com.quanlykho.view.LoginFrame;
import com.quanlykho.util.GiaoDienUngDung;
import javax.swing.SwingUtilities;

/** Điểm khởi chạy chính của ứng dụng quản lý kho giấy. */
public class QuanLyKhoGiay {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GiaoDienUngDung.caiDat();
            new LoginFrame().setVisible(true);
        });
    }
}
