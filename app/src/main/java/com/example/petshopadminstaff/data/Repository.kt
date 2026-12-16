package com.example.petshopadminstaff.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PetShopRepository {
    val products = mutableListOf(
        ProductItem(
            id = "cp_1",
            brand = "SMARTHEART",
            title = "Hạt SmartHeart Gold Puppy 1kg vị thịt bò &...",
            badge = "Chính hãng",
            badgeColor = "green",
            rating = 4.9,
            soldCount = "1.4k",
            currentPrice = "115.000đ",
            oldPrice = "145.000đ",
            discountPercent = "-20%",
            petType = "dog",
            imageUrl = "https://images.unsplash.com/photo-1583337130417-3346a1be7dee?w=500",
            category = "Đồ Dùng & Thức Ăn Cho Chó",
            categoryId = "c1",
            isFlashSale = true,
            stock = 42
        ),
        ProductItem(
            id = "cp_2",
            brand = "ROYAL CANIN",
            title = "Hạt Royal Canin Mini Adult 2kg cho chó nhỏ",
            badge = "Top bán chạy",
            badgeColor = "coral",
            rating = 5.0,
            soldCount = "2.8k",
            currentPrice = "385.000đ",
            oldPrice = "450.000đ",
            discountPercent = "-15%",
            petType = "dog",
            imageUrl = "https://images.unsplash.com/photo-1543466835-00a7907e9de1?w=500",
            category = "Đồ Dùng & Thức Ăn Cho Chó",
            categoryId = "c1",
            isFlashSale = false,
            stock = 35
        ),
        ProductItem(
            id = "prod_001",
            brand = "ROYAL CANIN",
            title = "Hạt Royal Canin Indoor cho mèo nuôi trong nhà 2kg",
            badge = "Bán chạy",
            badgeColor = "green",
            rating = 4.9,
            soldCount = "2.1k",
            currentPrice = "345.000đ",
            oldPrice = "420.000đ",
            discountPercent = "-18%",
            petType = "cat",
            imageUrl = "https://images.unsplash.com/photo-1548767797-d8c844163c4c?w=500",
            category = "Thức ăn hạt",
            categoryId = "c1",
            isFlashSale = true,
            stock = 28
        )
    )

    val orders = mutableListOf(
        OrderItem(
            maDonHang = "ord_001",
            maTaiKhoan = "acc_002",
            tenNguoiGiaoHang = "Shipper GHTK",
            soDienThoaiNguoiGiao = "0911222333",
            diaChiGiaoHang = "123 Cầu Giấy, Hà Nội",
            tongTienDonHang = "690.000đ",
            trangThaiDonHang = "Đang giao hàng",
            ngayDatHang = "12:35 • 15/12",
            tenNguoiNhan = "Trịnh Quý",
            sdtNguoiNhan = "0333444555",
            itemsSummary = "1 sản phẩm • Giao tiêu chuẩn"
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
        AccountItem("acc_014", "r2", "linh.nguyen@avocadopet.vn", "0901234567", "123456", "Nguyễn Thùy Linh", true, "Nhân viên (NV-014)"),
        AccountItem("acc_015", "r2", "pham.quoc@avocadopet.vn", "0933445566", "123456", "Phạm Quốc Bảo", false, "Đã khóa tài khoản")
    )

    val supportRequests = mutableListOf(
        SupportRequest("HT-204", "Đổi địa chỉ giao đơn #AVO-8922", "Trần Minh Quỳnh Hương", "0912 888 999", "Khách Phạm Quỳnh Hương muốn đổi sang địa chỉ 18 Võ Văn Tần. Quận 3 trước khi shipper lấy hàng.", "Chờ xử lý", "10 phút trước"),
        SupportRequest("HT-203", "Tư vấn hạn sử dụng Pate Whiskas", "Nguyễn Hoàng Nam", "0987 654 321", "Khách hỏi lô Pate Cá Ngừ 85g hiện tại có hạn đến tháng đầu cấy lưu ý giúp dưỡng lông xoản mềm mượt.", "Đang xử lý", "45 phút trước")
    )

    val promotions = mutableListOf(
        PromotionItem("pr_1", "Siêu Sale Giáng Sinh Boss", "Giảm 15% toàn bộ hạt khô", "01/12 - 25/12", "Đang chạy", "28.450.000đ"),
        PromotionItem("pr_2", "Mã giảm giá AVOVADO20", "Giảm tối đa 50.000đ", "Áp dụng đơn từ 200k", "Đang chạy", "14.350.000đ")
    )

    // Sync with Firebase Firestore (Products, Orders Real-time Listener, Categories, Brands, Accounts, Promotions)
    fun syncWithFirestore(onSynced: () -> Unit = {}) {
        try {
            val db = FirebaseFirestore.getInstance()

            // 1. Sync Products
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
            }

            // 2. Real-time Snapshot Listener for Orders (Instant sync when customers place orders)
            db.collection("orders").addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    orders.clear()
                    for (doc in snapshot.documents) {
                        val ngay = doc.getString("ngay_dat_hang") ?: doc.getString("ngayDatHang") ?: ""
                        val gio = doc.getString("thoi_gian") ?: doc.getString("gio") ?: ""

                        val ngayDat = if (ngay.isNotBlank() && gio.isNotBlank()) {
                            try {
                                val timePart = if (gio.length >= 5) gio.substring(0, 5) else gio // "12:35"
                                val parts = ngay.split("-") // ["2026", "12", "15"]
                                if (parts.size == 3) {
                                    "$timePart • ${parts[2]}/${parts[1]}" // "12:35 • 15/12"
                                } else {
                                    "$gio • $ngay"
                                }
                            } catch (e: Exception) {
                                "$gio • $ngay"
                            }
                        } else if (ngay.isNotBlank()) {
                            ngay
                        } else if (gio.isNotBlank()) {
                            gio
                        } else {
                            val rawDate = doc.get("timestamp") ?: doc.get("created_at")
                            when (rawDate) {
                                is Long -> {
                                    val sdf = SimpleDateFormat("HH:mm • dd/MM", Locale.getDefault())
                                    sdf.format(Date(rawDate))
                                }
                                is com.google.firebase.Timestamp -> {
                                    val sdf = SimpleDateFormat("HH:mm • dd/MM", Locale.getDefault())
                                    sdf.format(rawDate.toDate())
                                }
                                else -> "12:35 • 15/12"
                            }
                        }

                        val o = OrderItem(
                            maDonHang = doc.getString("ma_don_hang") ?: doc.getString("maDonHang") ?: doc.id,
                            maTaiKhoan = doc.getString("ma_tai_khoan") ?: doc.getString("maTaiKhoan") ?: "",
                            tenNguoiGiaoHang = doc.getString("ten_nguoi_giao_hang") ?: doc.getString("tenNguoiGiaoHang") ?: "",
                            soDienThoaiNguoiGiao = doc.getString("so_dien_thoai_nguoi_giao") ?: doc.getString("soDienThoaiNguoiGiao") ?: "",
                            diaChiGiaoHang = doc.getString("dia_chi_giao_hang") ?: doc.getString("diaChiGiaoHang") ?: "",
                            tongTienDonHang = doc.getString("tong_tien_don_hang") ?: doc.getString("tongTienDonHang") ?: "0đ",
                            trangThaiDonHang = doc.getString("trang_thai_don_hang") ?: doc.getString("trangThaiDonHang") ?: "Chờ xác nhận",
                            ngayDatHang = ngayDat,
                            tenNguoiNhan = doc.getString("ten_nguoi_nhan") ?: doc.getString("tenNguoiNhan") ?: "",
                            sdtNguoiNhan = doc.getString("SDT_nguoi_nhan") ?: doc.getString("sdt_nguoi_nhan") ?: doc.getString("sdtNguoiNhan") ?: "",
                            itemsSummary = doc.getString("itemsSummary") ?: "1 sản phẩm • Giao tiêu chuẩn"
                        )
                        orders.add(o)
                    }
                }
            }

            // 3. Sync Categories
            db.collection("categories").get().addOnSuccessListener { snapshot ->
                if (!snapshot.isEmpty) {
                    categories.clear()
                    for (doc in snapshot.documents) {
                        val c = CategoryItem(
                            id = doc.getString("id") ?: doc.id,
                            title = doc.getString("title") ?: "",
                            iconEmoji = doc.getString("iconEmoji") ?: "📦",
                            status = doc.getString("status") ?: "Đang sử dụng",
                            productCount = doc.getLong("productCount")?.toInt() ?: 48
                        )
                        categories.add(c)
                    }
                }
            }

            // 4. Sync Brands
            db.collection("brands").get().addOnSuccessListener { snapshot ->
                if (!snapshot.isEmpty) {
                    brands.clear()
                    for (doc in snapshot.documents) {
                        val b = BrandItem(
                            maThuongHieu = doc.getString("maThuongHieu") ?: doc.getString("ma_thuong_hieu") ?: doc.id,
                            tenThuongHieu = doc.getString("tenThuongHieu") ?: doc.getString("ten_thuong_hieu") ?: "",
                            quocGia = doc.getString("quocGia") ?: doc.getString("quoc_gia") ?: "Việt Nam",
                            danhGia = doc.getDouble("danhGia") ?: 5.0,
                            nguoiTheoDoi = doc.getString("nguoiTheoDoi") ?: "10k",
                            thongTinUuDai = doc.getString("thongTinUuDai") ?: "",
                            soLuongSanPham = doc.getString("soLuongSanPham") ?: "20 SP",
                            logoText = doc.getString("logoText") ?: "AV",
                            moTaThuongHieu = doc.getString("moTaThuongHieu") ?: doc.getString("mo_ta_thuong_hieu") ?: "",
                            status = doc.getString("status") ?: "Đang hợp tác"
                        )
                        brands.add(b)
                    }
                }
            }

            // 5. Sync Accounts
            db.collection("accounts").get().addOnSuccessListener { snapshot ->
                if (!snapshot.isEmpty) {
                    accounts.clear()
                    for (doc in snapshot.documents) {
                        val email = doc.getString("email") ?: doc.id
                        var role = doc.getString("maVaiTro") ?: "r1"
                        if (email == "admin@petshop.com") {
                            role = "r3"
                        } else if (email == "linh.nguyen@avocadopet.vn" || email == "pham.quoc@avocadopet.vn") {
                            role = "r2"
                        }

                        val sdt = doc.getString("soDienThoai")
                            ?: doc.getString("so_dien_thoai")
                            ?: doc.getString("phone")
                            ?: doc.getString("sdt")
                            ?: "0901234567"

                        val a = AccountItem(
                            maTaiKhoan = doc.getString("maTaiKhoan") ?: doc.id,
                            maVaiTro = role,
                            email = email,
                            soDienThoai = sdt,
                            matKhau = doc.getString("matKhau") ?: "123456",
                            tenTaiKhoan = doc.getString("tenTaiKhoan") ?: doc.getString("ten_tai_khoan") ?: email.substringBefore("@"),
                            xacThuc = doc.getBoolean("xacThuc") ?: true,
                            roleTitle = doc.getString("roleTitle") ?: if (role == "r3") "Quản lý (QL-01)" else if (role == "r2") "Nhân viên (NV)" else "Khách hàng"
                        )
                        accounts.add(a)
                    }
                }
            }

            // 6. Sync Promotions
            db.collection("promotions").get().addOnSuccessListener { snapshot ->
                if (!snapshot.isEmpty) {
                    promotions.clear()
                    for (doc in snapshot.documents) {
                        val title = doc.getString("ten_khuyen_mai")
                            ?: doc.getString("title")
                            ?: "Chương trình khuyến mãi"

                        val discount = doc.getString("han_muc_khuyen_mai")
                            ?: doc.getString("discount")
                            ?: "Giảm giá ưu đãi"

                        val dateRange = doc.getString("ngay_ket_thuc")
                            ?: doc.getString("dateRange")
                            ?: doc.getString("date_range")
                            ?: "Áp dụng toàn hệ thống"

                        val status = doc.getString("trang_thai_khuyen_mai")
                            ?: doc.getString("status")
                            ?: "Đang chạy"

                        val pr = PromotionItem(
                            id = doc.getString("ma_khuyen_mai") ?: doc.id,
                            title = title,
                            discount = discount,
                            dateRange = dateRange,
                            status = if (status.contains("hết hạn", true) || status.contains("Tạm dừng", true)) "Tạm dừng" else "Đang chạy",
                            revenue = "28.450.000đ"
                        )
                        promotions.add(pr)
                    }
                }
            }

            onSynced()
        } catch (e: Exception) {
            onSynced()
        }
    }

    // Seed all sample asset data to Firebase Firestore
    fun seedAllDataToFirebase(onResult: (Boolean, String) -> Unit) {
        try {
            val db = FirebaseFirestore.getInstance()
            var successCount = 0
            val totalCollections = 6

            // 1. Products
            val productBatch = db.batch()
            for (p in products) {
                val ref = db.collection("products").document(p.id)
                productBatch.set(ref, p)
            }
            productBatch.commit().addOnCompleteListener {
                successCount++
                if (successCount == totalCollections) onResult(true, "Đã tải toàn bộ dữ liệu mẫu lên Firebase thành công!")
            }

            // 2. Categories
            val catBatch = db.batch()
            for (c in categories) {
                val ref = db.collection("categories").document(c.id)
                catBatch.set(ref, c)
            }
            catBatch.commit().addOnCompleteListener {
                successCount++
                if (successCount == totalCollections) onResult(true, "Đã tải toàn bộ dữ liệu mẫu lên Firebase thành công!")
            }

            // 3. Brands
            val brandBatch = db.batch()
            for (b in brands) {
                val ref = db.collection("brands").document(b.maThuongHieu)
                brandBatch.set(ref, b)
            }
            brandBatch.commit().addOnCompleteListener {
                successCount++
                if (successCount == totalCollections) onResult(true, "Đã tải toàn bộ dữ liệu mẫu lên Firebase thành công!")
            }

            // 4. Accounts
            val accBatch = db.batch()
            for (a in accounts) {
                val ref = db.collection("accounts").document(a.email)
                accBatch.set(ref, a)
            }
            accBatch.commit().addOnCompleteListener {
                successCount++
                if (successCount == totalCollections) onResult(true, "Đã tải toàn bộ dữ liệu mẫu lên Firebase thành công!")
            }

            // 5. Orders
            val orderBatch = db.batch()
            for (o in orders) {
                val ref = db.collection("orders").document(o.maDonHang)
                val orderMap = mapOf(
                    "ma_don_hang" to o.maDonHang,
                    "ma_tai_khoan" to o.maTaiKhoan,
                    "ten_nguoi_giao_hang" to o.tenNguoiGiaoHang,
                    "so_dien_thoai_nguoi_giao" to o.soDienThoaiNguoiGiao,
                    "dia_chi_giao_hang" to o.diaChiGiaoHang,
                    "tong_tien_don_hang" to o.tongTienDonHang,
                    "trang_thai_don_hang" to o.trangThaiDonHang,
                    "ngay_dat_hang" to o.ngayDatHang,
                    "ten_nguoi_nhan" to o.tenNguoiNhan,
                    "SDT_nguoi_nhan" to o.sdtNguoiNhan,
                    "itemsSummary" to o.itemsSummary
                )
                orderBatch.set(ref, orderMap)
            }
            orderBatch.commit().addOnCompleteListener {
                successCount++
                if (successCount == totalCollections) onResult(true, "Đã tải toàn bộ dữ liệu mẫu lên Firebase thành công!")
            }

            // 6. Promotions
            val promoBatch = db.batch()
            for (pr in promotions) {
                val ref = db.collection("promotions").document(pr.id)
                promoBatch.set(ref, pr)
            }
            promoBatch.commit().addOnCompleteListener {
                successCount++
                if (successCount == totalCollections) onResult(true, "Đã tải toàn bộ dữ liệu mẫu lên Firebase thành công!")
            }

        } catch (e: Exception) {
            onResult(false, "Lỗi khi tải dữ liệu lên Firebase: ${e.message}")
        }
    }
}
