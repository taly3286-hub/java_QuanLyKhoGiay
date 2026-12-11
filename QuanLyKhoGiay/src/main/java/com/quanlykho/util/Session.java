
package com.quanlykho.util;

public class Session {

    private static int maTK;
    private static String tenDangNhap;
    private static String hoTen;
    private static String vaiTro;

    public static void setUser(int id, String username,
                               String fullName, String role) {
        maTK = id;
        tenDangNhap = username;
        hoTen = fullName;
        vaiTro = role;
    }

    public static int getMaTK() {
        return maTK;
    }

    public static String getTenDangNhap() {
        return tenDangNhap;
    }

    public static String getHoTen() {
        return hoTen;
    }

    public static String getVaiTro() {
        return vaiTro;
    }

    public static void clear() {
        maTK = 0;
        tenDangNhap = null;
        hoTen = null;
        vaiTro = null;
    }
}
