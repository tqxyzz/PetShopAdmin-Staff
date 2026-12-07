package com.example.petshopadminstaff.data

data class ProductItem(
    val id: String,
    val brand: String,
    val title: String,
    val badge: String,
    val badgeColor: String,
    val rating: Double,
    val soldCount: String,
    val currentPrice: String,
    val oldPrice: String,
    val discountPercent: String,
    val petType: String,
    val imageUrl: String,
    val category: String,
    val categoryId: String,
    val isFlashSale: Boolean,
    val stock: Int = 42
)

data class OrderItem(
    val maDonHang: String,
    val maTaiKhoan: String,
    val tenNguoiGiaoHang: String,
    val soDienThoaiNguoiGiao: String,
    val diaChiGiaoHang: String,
    val tongTienDonHang: String,
    var trangThaiDonHang: String, // Chờ xác nhận, Đang chuẩn bị, Đang giao, Đã hoàn thành, Đã hủy
    val ngayDatHang: String,
    val tenNguoiNhan: String,
    val sdtNguoiNhan: String,
    val itemsSummary: String = "1 sản phẩm • Giao tiêu chuẩn"
)

data class CategoryItem(
    val id: String,
    val title: String,
    val iconEmoji: String,
    val status: String = "Đang sử dụng",
    val productCount: Int = 48
)

data class BrandItem(
    val maThuongHieu: String,
    val tenThuongHieu: String,
    val quocGia: String,
    val danhGia: Double,
    val nguoiTheoDoi: String,
    val thongTinUuDai: String,
    val soLuongSanPham: String,
    val logoText: String,
    val moTaThuongHieu: String,
    val status: String = "Đang hợp tác"
)

data class AccountItem(
    val maTaiKhoan: String,
    val maVaiTro: String,
    val email: String,
    val soDienThoai: String,
    val matKhau: String,
    val tenTaiKhoan: String,
    val xacThuc: Boolean,
    val roleTitle: String = "Nhân viên (NV-014)"
)

data class SupportRequest(
    val id: String,
    val title: String,
    val customerName: String,
    val phone: String,
    val content: String,
    val status: String, // Chờ xử lý, Đang xử lý, Đã xong
    val timeAgo: String
)

data class PromotionItem(
    val id: String,
    val title: String,
    val discount: String,
    val dateRange: String,
    val status: String, // Đang chạy, Tạm dừng
    val revenue: String = "28.450.000đ"
)
