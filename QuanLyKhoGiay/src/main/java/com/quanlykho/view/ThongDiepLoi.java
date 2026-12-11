package com.quanlykho.view;

/** Chuyển các tiền tố lỗi cũ từ DAO sang thông báo có dấu trên giao diện. */
final class ThongDiepLoi {

    private static final String[][] NOI_DUNG = {
        {"Khong ket noi duoc MySQL", "Không kết nối được MySQL"},
        {"Loi tai danh sach loai giay", "Lỗi tải danh sách loại giấy"},
        {"Loi tai danh sach giay", "Lỗi tải danh sách sản phẩm giấy"},
        {"Loi tim kiem nha cung cap", "Lỗi tìm kiếm nhà cung cấp"},
        {"Loi tai danh sach nha cung cap", "Lỗi tải danh sách nhà cung cấp"},
        {"Loi them nha cung cap", "Lỗi thêm nhà cung cấp"},
        {"Loi cap nhat nha cung cap", "Lỗi cập nhật nhà cung cấp"},
        {"Khong the xoa nha cung cap", "Không thể xóa nhà cung cấp"},
        {"Nha cung cap co the da duoc su dung trong phieu nhap kho",
            "Nhà cung cấp có thể đã được sử dụng trong phiếu nhập kho"},
        {"Loi them giay", "Lỗi thêm sản phẩm giấy"},
        {"Loi cap nhat giay", "Lỗi cập nhật sản phẩm giấy"},
        {"Loi tim kiem giay", "Lỗi tìm kiếm sản phẩm giấy"},
        {"Khong the xoa giay", "Không thể xóa sản phẩm giấy"},
        {"Mat hang co the da co lich su", "Sản phẩm giấy có thể đã có lịch sử"},
        {"nhap hoac xuat kho", "nhập hoặc xuất kho"}
    };

    private ThongDiepLoi() { }

    static String chuanHoa(String noiDung) {
        if (noiDung == null || noiDung.isBlank()) {
            return "Đã xảy ra lỗi. Vui lòng thử lại.";
        }
        String ketQua = noiDung;
        for (String[] capChu : NOI_DUNG) {
            ketQua = ketQua.replace(capChu[0], capChu[1]);
        }
        return ketQua;
    }
}
