package com.example.petshopadminstaff.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object PetShopRepository {
    val products = mutableListOf(
        ProductItem(
            id = "SKU-RC01",
            brand = "ROYAL CANIN",
            title = "Hạt Royal Canin Poodle Adult 1.5kg",
            badge = "Còn 42",
            badgeColor = "green",
            rating = 4.9,
            soldCount = "1.4k",
            currentPrice = "380.000đ",
            oldPrice = "410.000đ",
            discountPercent = "-7%",
            petType = "dog",
            imageUrl = "https://images.unsplash.com/photo-1543466835-00a7907e9de1?w=500",
            category = "Thức ăn hạt",
            categoryId = "c1",
            isFlashSale = true,
            stock = 42
        ),
        ProductItem(
            id = "SKU-WK08",
            brand = "WHISKAS",
            title = "Pate Whiskas Cá Ngừ 85g",
            badge = "Còn 7",
            badgeColor = "warning",
            rating = 4.8,
            soldCount = "2.1k",
            currentPrice = "25.000đ",
            oldPrice = "30.000đ",
            discountPercent = "-16%",
            petType = "cat",
            imageUrl = "https://images.unsplash.com/photo-1583337130417-3346a1be7dee?w=500",
            category = "Pate & Ướt",
            categoryId = "c2",
            isFlashSale = false,
            stock = 7
        ),
        ProductItem(
            id = "SKU-AV12",
            brand = "AVOCADO CRAFT",
            title = "Vòng cổ vải dệt Coral",
            badge = "Còn 19",
            badgeColor = "green",
            rating = 5.0,
            soldCount = "850",
            currentPrice = "195.000đ",
            oldPrice = "220.000đ",
            discountPercent = "-11%",
            petType = "dog",
            imageUrl = "https://images.unsplash.com/photo-1537151625747-768eb6cf92b2?w=500",
            category = "Vòng cổ dắt",
            categoryId = "c7",
            isFlashSale = true,
            stock = 19
        )
    )

    val orders = mutableListOf(
        OrderItem(
            maDonHang = "#AVO-8924",
            maTaiKhoan = "acc_002",
            tenNguoiGiaoHang = "Giao hỏa tốc",
            soDienThoaiNguoiGiao = "0901234567",
            diaChiGiaoHang = "42 Xuân Thùy, P. Thảo Điền, TP. Thủ Đức, TP. HCM",
            tongTienDonHang = "645.000đ",
            trangThaiDonHang = "Chờ xác nhận",
            ngayDatHang = "14:25 • 02/12",
            tenNguoiNhan = "Trần Minh Anh",
            sdtNguoiNhan = "0901234567",
            itemsSummary = "3 sản phẩm • Giao hỏa tốc"
        ),
        OrderItem(
            maDonHang = "#AVO-8922",
            maTaiKhoan = "acc_003",
            tenNguoiGiaoHang = "Giao tiêu chuẩn",
            soDienThoaiNguoiGiao = "0933445566",
            diaChiGiaoHang = "18 Võ Văn Tần, Q.3, TP.HCM",
            tongTienDonHang = "315.000đ",
            trangThaiDonHang = "Đang chuẩn bị",
            ngayDatHang = "14:12 • 02/12",
            tenNguoiNhan = "Phạm Quỳnh Hương",
            sdtNguoiNhan = "0912888999",
            itemsSummary = "1 sản phẩm • Giao tiêu chuẩn"
        ),
        OrderItem(
            maDonHang = "#AVO-8923",
            maTaiKhoan = "acc_004",
            tenNguoiGiaoHang = "Nhận tại cửa hàng",
            soDienThoaiNguoiGiao = "0988776655",
            diaChiGiaoHang = "Chi nhánh Thảo Điền",
            tongTienDonHang = "420.000đ",
            trangThaiDonHang = "Đang chuẩn bị",
            ngayDatHang = "14:07 • 02/12",
            tenNguoiNhan = "Lê Hoàng Nam",
            sdtNguoiNhan = "0987654321",
            itemsSummary = "2 sản phẩm • Nhận tại quầy"
        ),
        OrderItem(
            maDonHang = "#AVO-8918",
            maTaiKhoan = "acc_005",
            tenNguoiGiaoHang = "Ahamove Express",
            soDienThoaiNguoiGiao = "0977889900",
            diaChiGiaoHang = "Lê Hoàng Nam",
            tongTienDonHang = "1.120.000đ",
            trangThaiDonHang = "Đang giao",
            ngayDatHang = "12:50 • 02/12",
            tenNguoiNhan = "Nguyễn Bảo Ngọc",
            sdtNguoiNhan = "0933445566",
            itemsSummary = "2 sản phẩm • Ahamove Express"
        ),
        OrderItem(
            maDonHang = "#AVO-8915",
            maTaiKhoan = "acc_006",
            tenNguoiGiaoHang = "MoMo Payment",
            soDienThoaiNguoiGiao = "0955443322",
            diaChiGiaoHang = "Võ Minh Trí",
            tongTienDonHang = "530.000đ",
            trangThaiDonHang = "Đã hoàn thành",
            ngayDatHang = "11:15 • 02/12",
            tenNguoiNhan = "Võ Minh Trí",
            sdtNguoiNhan = "0977112233",
            itemsSummary = "2 sản phẩm • Đã thanh toán MoMo"
        ),
        OrderItem(
            maDonHang = "#AVO-8911",
            maTaiKhoan = "acc_007",
            tenNguoiGiaoHang = "Khách hàng hủy",
            soDienThoaiNguoiGiao = "0911222333",
            diaChiGiaoHang = "Quận 2, TP.HCM",
            tongTienDonHang = "485.000đ",
            trangThaiDonHang = "Đã hủy",
            ngayDatHang = "09:42 • 02/12",
            tenNguoiNhan = "Đặng Minh Quân",
            sdtNguoiNhan = "0912345678",
            itemsSummary = "Lý do: Khách đổi ý, đặt lại size lớn hơn"
        ),
        OrderItem(
            maDonHang = "#AVO-8997",
            maTaiKhoan = "acc_008",
            tenNguoiGiaoHang = "Kho hết hàng",
            soDienThoaiNguoiGiao = "0922334455",
            diaChiGiaoHang = "Quận 1, TP.HCM",
            tongTienDonHang = "260.000đ",
            trangThaiDonHang = "Đã hủy",
            ngayDatHang = "18:10 • 01/12",
            tenNguoiNhan = "Hoàng Thảo Vy",
            sdtNguoiNhan = "0988111222",
            itemsSummary = "Lý do: Hết hàng tồn kho chi nhánh"
        )
    )

    val categories = mutableListOf(
        CategoryItem("c1", "Thức ăn hạt", "🍚", "Đang sử dụng", 48),
        CategoryItem("c2", "Pate & Ướt", "🥫", "Đang sử dụng", 36),
        CategoryItem("c3", "Bánh & Snack", "🍪", "Đang sử dụng", 24),
        CategoryItem("c4", "Phụ kiện chơi", "🎾", "Đang sử dụng", 19),
        CategoryItem("c5", "Cát vệ sinh", "🧹", "Đang sử dụng", 12),
        CategoryItem("c6", "Chuồng đệm", "🛏️", "Ngừng sử dụng", 8)
    )

    val brands = mutableListOf(
        BrandItem("fb_1", "Royal Canin", "Pháp", 4.9, "15.2k", "🎫 Voucher 50K • Mua 1 tặng 1", "32 SP", "RC", "Thương hiệu thức ăn thú cưng hàng đầu thế giới từ Pháp", "Đang hợp tác"),
        BrandItem("fb_2", "Whiskas", "Thái Lan", 4.8, "18.9k", "⚡ Giảm tới 35% combo tiết kiệm", "24 SP", "WK", "Thương hiệu dinh dưỡng phổ biến hàng đầu Thái Lan", "Đang hợp tác"),
        BrandItem("fb_3", "PetPlus", "Việt Nam", 4.7, "10.4k", "Mua 3 tặng 1 pate", "15 SP", "PP", "Sản phẩm thuần Việt chất lượng cao cho thú cưng", "Ngừng sử dụng")
    )

    val accounts = mutableListOf(
        AccountItem("acc_001", "r3", "admin@petshop.com", "0987654321", "123456", "Quản Trị Viên", true, "Quản lý (QL-01)"),
        AccountItem("acc_014", "r1", "linh.nguyen@avocadopet.vn", "0901234567", "123456", "Nguyễn Thùy Linh", true, "Nhân viên (NV-014)"),
        AccountItem("acc_015", "r1", "pham.quoc@avocadopet.vn", "0933445566", "123456", "Phạm Quốc Bảo", false, "Đã khóa tài khoản")
    )

    val supportRequests = mutableListOf(
        SupportRequest("HT-204", "Đổi địa chỉ giao đơn #AVO-8922", "Trần Minh Quỳnh Hương", "0912 888 999", "Khách Phạm Quỳnh Hương muốn đổi sang địa chỉ 18 Võ Văn Tần. Quận 3 trước khi shipper lấy hàng.", "Chờ xử lý", "10 phút trước"),
        SupportRequest("HT-203", "Tư vấn hạn sử dụng Pate Whiskas", "Nguyễn Hoàng Nam", "0987 654 321", "Khách hỏi lô Pate Cá Ngừ 85g hiện tại có hạn đến tháng đầu cấy lưu ý giúp dưỡng lông xoản mềm mượt.", "Đang xử lý", "45 phút trước"),
        SupportRequest("HT-201", "Xuất hóa đơn VAT đơn #AVO-8915", "Võ Minh Trí", "0977 112 233", "Đã gửi hóa đơn điện tử qua email của khách Võ Minh Trí.", "Đã giải quyết", "11:20 • 02/12")
    )

    val promotions = mutableListOf(
        PromotionItem("pr_1", "Siêu Sale Giáng Sinh Boss", "Giảm 15% toàn bộ hạt khô", "01/12 - 25/12", "Đang chạy", "28.450.000đ"),
        PromotionItem("pr_2", "Mã giảm giá AVOVADO20", "Giảm tối đa 50.000đ", "Áp dụng đơn từ 200k", "Đang chạy", "14.350.000đ")
    )

    // Sync with Firebase Firestore and seed default accounts
    fun syncWithFirestore(onSynced: () -> Unit = {}) {
        try {
            val db = FirebaseFirestore.getInstance()
            val auth = FirebaseAuth.getInstance()

            // Seed default Admin & Staff accounts into Firestore and Auth if not exist
            val defaultAccounts = listOf(
                mapOf("email" to "admin@petshop.com", "mat_khau" to "123456", "ten_tai_khoan" to "Quản Trị Viên", "ma_vai_tro" to "r3", "so_dien_thoai" to "0987654321", "xac_thuc" to true),
                mapOf("email" to "linh.nguyen@avocadopet.vn", "mat_khau" to "123456", "ten_tai_khoan" to "Nguyễn Thùy Linh", "ma_vai_tro" to "r1", "so_dien_thoai" to "0901234567", "xac_thuc" to true)
            )

            for (acc in defaultAccounts) {
                val email = acc["email"] as String
                val pass = acc["mat_khau"] as String
                db.collection("accounts").document(email).set(acc)
                auth.signInWithEmailAndPassword(email, pass).addOnFailureListener {
                    auth.createUserWithEmailAndPassword(email, pass)
                }
            }

            // Sync products
            db.collection("products").get().addOnSuccessListener { snapshot ->
                if (!snapshot.isEmpty) {
                    products.clear()
                    for (doc in snapshot.documents) {
                        val p = ProductItem(
                            id = doc.getString("id") ?: doc.id,
                            brand = doc.getString("brand") ?: "AVOCADO",
                            title = doc.getString("title") ?: "",
                            badge = doc.getString("badge") ?: "Mới",
                            badgeColor = doc.getString("badgeColor") ?: "green",
                            rating = doc.getDouble("rating") ?: 5.0,
                            soldCount = doc.getString("soldCount") ?: "0",
                            currentPrice = doc.getString("currentPrice") ?: "0đ",
                            oldPrice = doc.getString("oldPrice") ?: "0đ",
                            discountPercent = doc.getString("discountPercent") ?: "0%",
                            petType = doc.getString("petType") ?: "dog",
                            imageUrl = doc.getString("imageUrl") ?: "",
                            category = doc.getString("category") ?: "",
                            categoryId = doc.getString("categoryId") ?: "c1",
                            isFlashSale = doc.getBoolean("isFlashSale") ?: false,
                            stock = doc.getLong("stock")?.toInt() ?: 42
                        )
                        products.add(p)
                    }
                }
                onSynced()
            }.addOnFailureListener {
                onSynced()
            }
        } catch (e: Exception) {
            onSynced()
        }
    }
}
