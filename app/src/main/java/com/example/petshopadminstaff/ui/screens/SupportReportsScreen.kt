package com.example.petshopadminstaff.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.petshopadminstaff.data.AccountItem
import com.example.petshopadminstaff.data.PetShopRepository
import com.example.petshopadminstaff.data.PromotionItem
import com.example.petshopadminstaff.ui.theme.*
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun SupportReportsScreen(initialSection: String = "Khuyến mãi", isStaffOnly: Boolean = false, onLogout: () -> Unit) {
    var selectedSection by remember { mutableStateOf(initialSection) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackground)
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = if (isStaffOnly) "NHÂN VIÊN • AVOCADO" else "QUẢN TRỊ • AVOCADO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MutedText)
                Text(text = if (isStaffOnly) "Yêu cầu hỗ trợ" else "Quản trị hệ thống", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
            }
            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(text = "Đăng xuất", fontSize = 12.sp, color = SecondarySoftText, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Section Tabs (if not staff-only)
        if (!isStaffOnly) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Hỗ trợ", "Nhân viên", "Cửa hàng", "Báo cáo", "Khuyến mãi").forEach { sec ->
                    val isSelected = selectedSection == sec
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) PrimaryCTA else SecondarySurface)
                            .clickable { selectedSection = sec }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = sec,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) OnPrimary else SecondaryText
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        when (selectedSection) {
            "Hỗ trợ" -> SupportSection()
            "Nhân viên" -> if (!isStaffOnly) StaffSection()
            "Cửa hàng" -> if (!isStaffOnly) StoreSection()
            "Báo cáo" -> if (!isStaffOnly) ReportSection()
            "Khuyến mãi" -> if (!isStaffOnly) PromotionSection()
            else -> PromotionSection()
        }
    }
}

@Composable
fun SupportSection() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(text = "Danh sách yêu cầu hỗ trợ từ khách hàng", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
        }
        items(PetShopRepository.supportRequests) { req ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, BorderDivider)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = req.id, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (req.status == "Chờ xử lý") WarningBg else SuccessBg)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(text = req.status, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (req.status == "Chờ xử lý") WarningText else SuccessText)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = req.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SecondaryText)
                    Text(text = "Khách: ${req.customerName} • SĐT: ${req.phone}", fontSize = 12.sp, color = MutedText)
                    Text(text = req.content, fontSize = 12.sp, color = SecondaryText)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = req.timeAgo, fontSize = 11.sp, color = MutedText)
                        Button(
                            onClick = { },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(text = "Cập nhật", fontSize = 11.sp, color = OnPrimary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StaffSection() {
    var showAddDialog by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableStateOf(0) }

    val staffAccounts = remember(reloadKey, PetShopRepository.accounts.size) {
        PetShopRepository.accounts.filter {
            (it.maVaiTro == "r2" || it.email == "linh.nguyen@avocadopet.vn" || it.email == "pham.quoc@avocadopet.vn") &&
            it.email != "admin@petshop.com" &&
            it.maVaiTro != "r1"
        }
    }

    // Add Staff Dialog States
    var staffName by remember { mutableStateOf("") }
    var staffEmail by remember { mutableStateOf("") }
    var staffPhone by remember { mutableStateOf("") }
    var staffPassword by remember { mutableStateOf("123456") }
    var staffRoleTitle by remember { mutableStateOf("Nhân viên (NV-015)") }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(text = "Thêm tài khoản nhân viên mới", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = staffName,
                        onValueChange = { staffName = it },
                        label = { Text("Tên nhân viên") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = staffEmail,
                        onValueChange = { staffEmail = it },
                        label = { Text("Email đăng nhập") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = staffPhone,
                        onValueChange = { staffPhone = it },
                        label = { Text("Số điện thoại") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = staffPassword,
                        onValueChange = { staffPassword = it },
                        label = { Text("Mật khẩu") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = staffRoleTitle,
                        onValueChange = { staffRoleTitle = it },
                        label = { Text("Chức vụ (VD: Nhân viên ca sáng)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (staffName.isNotBlank() && staffEmail.isNotBlank()) {
                            val newAcc = AccountItem(
                                maTaiKhoan = "acc_${System.currentTimeMillis()}",
                                maVaiTro = "r2", // Staff role is strictly r2
                                email = staffEmail.trim(),
                                soDienThoai = staffPhone.trim(),
                                matKhau = staffPassword.trim(),
                                tenTaiKhoan = staffName.trim(),
                                xacThuc = true,
                                roleTitle = staffRoleTitle.trim()
                            )
                            PetShopRepository.accounts.add(newAcc)

                            // Push to Firebase Firestore
                            val db = FirebaseFirestore.getInstance()
                            db.collection("accounts").document(newAcc.email).set(newAcc)

                            staffName = ""
                            staffEmail = ""
                            staffPhone = ""
                            showAddDialog = false
                            reloadKey++
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA)
                ) {
                    Text("Thêm mới", color = OnPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Tài khoản nhân viên hệ thống (${staffAccounts.size})", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(text = "+ Thêm nhân viên", fontSize = 11.sp, color = OnPrimary)
                }
            }
        }
        items(staffAccounts, key = { it.email }) { acc ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, BorderDivider)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(SecondarySurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "👤", fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = acc.tenTaiKhoan, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                        Text(text = "${acc.roleTitle} • ${acc.email}", fontSize = 12.sp, color = SecondaryText)
                        Text(text = "SĐT: ${acc.soDienThoai}", fontSize = 11.sp, color = MutedText)
                    }
                    Button(
                        onClick = {
                            // Toggle lock / unlock status immediately
                            acc.xacThuc = !acc.xacThuc
                            reloadKey++

                            // Update Firestore in background
                            val db = FirebaseFirestore.getInstance()
                            db.collection("accounts").document(acc.email)
                                .update("xacThuc", acc.xacThuc)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = if (acc.xacThuc) DangerBg else SuccessBg),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (acc.xacThuc) "Khóa" else "Mở khóa",
                            fontSize = 11.sp,
                            color = if (acc.xacThuc) DangerText else SuccessText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StoreSection() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Thông tin cửa hàng & Đồng bộ dữ liệu", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, BorderDivider)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "Tên cửa hàng / Chi nhánh", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                OutlinedTextField(
                    value = "Avocado PetShop – Thảo Điền",
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                Text(text = "Hotline", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                OutlinedTextField(
                    value = "1900 6868",
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                Text(text = "Địa chỉ chi nhánh", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                OutlinedTextField(
                    value = "128 Xuân Thùy, P. Thảo Điền, TP. Thủ Đức, TP. HCM",
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Info Note Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = SecondarySurface),
                    border = BorderStroke(1.dp, BorderDivider)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = "ℹ️ Lưu ý đồng bộ dữ liệu hệ thống", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                        Text(
                            text = "Dữ liệu mẫu từ các tệp asset đã được cấu hình tự động đồng bộ hóa lên Firebase Firestore. Mọi thay đổi về sản phẩm, đơn hàng và tài khoản nhân viên sẽ tự động lưu vào hệ thống mây theo thời gian thực.",
                            fontSize = 11.sp,
                            color = SecondaryText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = { },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA)
                ) {
                    Text(text = "Cập nhật thông tin cửa hàng", fontWeight = FontWeight.Bold, color = OnPrimary)
                }
            }
        }
    }
}

@Composable
fun ReportSection() {
    var selectedTimeFilter by remember { mutableStateOf("Tháng 12") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Time Filter Pills (Hôm nay, 7 ngày, Tháng 12)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SecondarySurface)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Hôm nay", "7 ngày", "Tháng 12").forEach { filter ->
                    val isSelected = selectedTimeFilter == filter
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) PrimaryCTA else SecondarySurface)
                            .clickable { selectedTimeFilter = filter },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = filter,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) OnPrimary else SecondaryText
                        )
                    }
                }
            }
        }

        // Total Revenue Card with chart
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, BorderDivider)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "TỔNG DOANH THU THUẦN", fontSize = 11.sp, color = MutedText, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "184.520.000đ", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = PrimaryText)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(SuccessBg)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(text = "+14.2%", fontSize = 12.sp, color = SuccessText, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = BorderDivider)
                    Spacer(modifier = Modifier.height(16.dp))

                    // Bar Chart mockup matching Figma
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        RevenueBar(label = "T7", heightFraction = 0.35f, isHighlight = false)
                        RevenueBar(label = "T8", heightFraction = 0.45f, isHighlight = false)
                        RevenueBar(label = "T9", heightFraction = 0.50f, isHighlight = false)
                        RevenueBar(label = "T10", heightFraction = 0.68f, isHighlight = false)
                        RevenueBar(label = "T11", heightFraction = 0.48f, isHighlight = false)
                        RevenueBar(label = "T12", heightFraction = 0.85f, isHighlight = true)
                    }
                }
            }
        }

        // Doanh thu từ chương trình Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Doanh thu từ chương trình", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                Text(
                    text = "Quản lý CT",
                    fontSize = 13.sp,
                    color = PrimaryCTA,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { }
                )
            }
        }

        // Promotional Revenue Cards matching Figma
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, BorderDivider)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Siêu Sale Giáng Sinh Boss", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = "84 đơn hàng áp dụng • Giảm 15%", fontSize = 12.sp, color = MutedText)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "28.450.000đ", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = DangerText)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = "ROI 4.2×", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SuccessText)
                        }
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, BorderDivider)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Mã giảm giá AVOVADO20", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = "47 lượt dùng • Giảm tối đa 50.000đ", fontSize = 12.sp, color = MutedText)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = "14.350.000đ", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = DangerText)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = "ROI 3.6×", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SuccessText)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RevenueBar(label: String, heightFraction: Float, isHighlight: Boolean) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
        modifier = Modifier.height(110.dp)
    ) {
        Box(
            modifier = Modifier
                .width(36.dp)
                .fillMaxHeight(heightFraction)
                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                .background(if (isHighlight) PrimaryCTA else SecondarySurface)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, fontSize = 11.sp, color = MutedText, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun PromotionSection() {
    var selectedPromoTab by remember { mutableStateOf("Mã giảm giá") }
    var showAddDialog by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableStateOf(0) }

    val promotionList = remember { mutableStateListOf<PromotionItem>() }
    val campaignList = remember { mutableStateListOf<PromotionItem>() }

    // Real-time Firestore snapshot listener for promotions
    DisposableEffect(Unit) {
        val db = FirebaseFirestore.getInstance()
        val listener = db.collection("promotions").addSnapshotListener { snapshot, _ ->
            if (snapshot != null && !snapshot.isEmpty) {
                promotionList.clear()
                campaignList.clear()
                for (doc in snapshot.documents) {
                    val title = doc.getString("ten_khuyen_mai")
                        ?: doc.getString("title")
                        ?: "Freeship tối đa 30.000đ"

                    val discount = doc.getString("han_muc_khuyen_mai")
                        ?: doc.getString("discount")
                        ?: "30.000đ"

                    val dateRange = doc.getString("ngay_ket_thuc")
                        ?: doc.getString("dateRange")
                        ?: doc.getString("date_range")
                        ?: "30/11"

                    val status = doc.getString("trang_thai_khuyen_mai")
                        ?: doc.getString("status")
                        ?: "Đang chạy"

                    val pr = PromotionItem(
                        id = doc.getString("ma_khuyen_mai") ?: doc.id,
                        title = title,
                        discount = discount,
                        dateRange = dateRange,
                        status = if (status.contains("hết hạn", true) || status.contains("Tạm dừng", true)) "Tạm dừng" else "Đang chạy",
                        revenue = "28.45M"
                    )

                    if (doc.contains("chuong_trinh_khuyen_mai") || doc.id.startsWith("vc_")) {
                        promotionList.add(pr)
                    } else {
                        campaignList.add(pr)
                    }
                }
                if (campaignList.isEmpty()) {
                    campaignList.addAll(PetShopRepository.promotions)
                }
            } else if (promotionList.isEmpty()) {
                promotionList.clear()
                promotionList.addAll(PetShopRepository.promotions)
                campaignList.addAll(PetShopRepository.promotions)
            }
        }
        onDispose {
            listener.remove()
        }
    }

    // Add Voucher Dialog States (all requested fields)
    var tenKhuyenMai by remember { mutableStateOf("") }
    var chuongTrinhKhuyenMai by remember { mutableStateOf("FREESHIP30") }
    var hanMucKhuyenMai by remember { mutableStateOf("30.000đ") }
    var dieuKienKhuyenMai by remember { mutableStateOf("Đơn tối thiểu 150.000đ cho thức ăn & phụ...") }
    var badge1 by remember { mutableStateOf("VẬN CHUYỂN") }
    var badge2 by remember { mutableStateOf("Sắp hết hạn") }
    var category by remember { mutableStateOf("Freeship") }
    var ngayKetThuc by remember { mutableStateOf("30/11") }
    var iconEmoji by remember { mutableStateOf("🚚") }
    var trangThaiKhuyenMai by remember { mutableStateOf("Sắp hết hạn") }

    // Add Campaign Dialog States
    var campTitle by remember { mutableStateOf("") }
    var campDiscount by remember { mutableStateOf("") }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(text = if (selectedPromoTab == "Mã giảm giá") "Thêm mã giảm giá mới" else "Tạo chương trình khuyến mãi", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (selectedPromoTab == "Mã giảm giá") {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                OutlinedTextField(
                                    value = tenKhuyenMai,
                                    onValueChange = { tenKhuyenMai = it },
                                    label = { Text("Tên khuyến mãi (ten_khuyen_mai)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            item {
                                OutlinedTextField(
                                    value = chuongTrinhKhuyenMai,
                                    onValueChange = { chuongTrinhKhuyenMai = it },
                                    label = { Text("Mã code (chuong_trinh_khuyen_mai)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            item {
                                OutlinedTextField(
                                    value = hanMucKhuyenMai,
                                    onValueChange = { hanMucKhuyenMai = it },
                                    label = { Text("Hạn mức giảm (han_muc_khuyen_mai)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            item {
                                OutlinedTextField(
                                    value = dieuKienKhuyenMai,
                                    onValueChange = { dieuKienKhuyenMai = it },
                                    label = { Text("Điều kiện (dieu_kien_khuyen_mai)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            item {
                                OutlinedTextField(
                                    value = badge1,
                                    onValueChange = { badge1 = it },
                                    label = { Text("Badge 1 (VD: VẬN CHUYỂN)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            item {
                                OutlinedTextField(
                                    value = badge2,
                                    onValueChange = { badge2 = it },
                                    label = { Text("Badge 2 (VD: Sắp hết hạn)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            item {
                                OutlinedTextField(
                                    value = category,
                                    onValueChange = { category = it },
                                    label = { Text("Danh mục (category)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            item {
                                OutlinedTextField(
                                    value = ngayKetThuc,
                                    onValueChange = { ngayKetThuc = it },
                                    label = { Text("Hạn sử dụng (ngay_ket_thuc)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            item {
                                OutlinedTextField(
                                    value = iconEmoji,
                                    onValueChange = { iconEmoji = it },
                                    label = { Text("Icon Emoji") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = campTitle,
                                onValueChange = { campTitle = it },
                                label = { Text("Tên chương trình (VD: Flash Sale Cuối Tuần)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = campDiscount,
                                onValueChange = { campDiscount = it },
                                label = { Text("Mức giảm (VD: Giảm 15%)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (selectedPromoTab == "Mã giảm giá") {
                            if (tenKhuyenMai.isNotBlank()) {
                                val newPromoId = "vc_${System.currentTimeMillis()}"
                                val newPromoMap = mapOf(
                                    "ma_khuyen_mai" to newPromoId,
                                    "ten_khuyen_mai" to tenKhuyenMai.trim(),
                                    "title" to tenKhuyenMai.trim(),
                                    "chuong_trinh_khuyen_mai" to chuongTrinhKhuyenMai.trim(),
                                    "han_muc_khuyen_mai" to hanMucKhuyenMai.trim(),
                                    "discount" to hanMucKhuyenMai.trim(),
                                    "dieu_kien_khuyen_mai" to dieuKienKhuyenMai.trim(),
                                    "subtitle" to dieuKienKhuyenMai.trim(),
                                    "badge1" to badge1.trim(),
                                    "badge2" to badge2.trim(),
                                    "category" to category.trim(),
                                    "ngay_ket_thuc" to ngayKetThuc.trim(),
                                    "dateRange" to ngayKetThuc.trim(),
                                    "iconEmoji" to iconEmoji.trim(),
                                    "trang_thai_khuyen_mai" to trangThaiKhuyenMai.trim(),
                                    "status" to "Đang chạy",
                                    "isSaved" to true,
                                    "buttonType" to "already_saved",
                                    "footerLeftText" to "✓ Đã có trong ví của bạn",
                                    "hsdText" to "🕒 HSD: $ngayKetThuc",
                                    "iconBgType" to "green",
                                    "ngay_bat_dau" to "2025-05-01"
                                )
                                val newPromo = PromotionItem(
                                    id = newPromoId,
                                    title = tenKhuyenMai.trim(),
                                    discount = hanMucKhuyenMai.trim(),
                                    dateRange = ngayKetThuc.trim(),
                                    status = "Đang chạy",
                                    revenue = "0đ"
                                )
                                promotionList.add(newPromo)
                                PetShopRepository.promotions.add(newPromo)

                                val db = FirebaseFirestore.getInstance()
                                db.collection("promotions").document(newPromoId).set(newPromoMap)

                                tenKhuyenMai = ""
                                showAddDialog = false
                                reloadKey++
                            }
                        } else {
                            if (campTitle.isNotBlank()) {
                                val newCampId = "pr_${System.currentTimeMillis()}"
                                val newCamp = PromotionItem(
                                    id = newCampId,
                                    title = campTitle.trim(),
                                    discount = campDiscount.trim().ifBlank { "Giảm 15%" },
                                    dateRange = "01/12 - 31/12",
                                    status = "Đang chạy",
                                    revenue = "0đ"
                                )
                                campaignList.add(newCamp)
                                PetShopRepository.promotions.add(newCamp)

                                val db = FirebaseFirestore.getInstance()
                                db.collection("promotions").document(newCampId).set(newCamp)

                                campTitle = ""
                                campDiscount = ""
                                showAddDialog = false
                                reloadKey++
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA)
                ) {
                    Text("Tạo mới", color = OnPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Switch Tabs ("Mã giảm giá" first, then "Chương trình KM")
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SecondarySurface)
                    .padding(4.dp)
            ) {
                listOf("Mã giảm giá", "Chương trình KM").forEach { tab ->
                    val isSelected = selectedPromoTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) CardSurface else SecondarySurface)
                            .clickable { selectedPromoTab = tab },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) PrimaryText else MutedText
                        )
                    }
                }
            }
        }

        // Add Button matching user request
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (selectedPromoTab == "Mã giảm giá") "Danh sách Mã giảm giá (${promotionList.size})" else "Danh sách chương trình (${campaignList.size})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (selectedPromoTab == "Mã giảm giá") "+ Thêm mã giảm giá" else "+ Tạo chương trình",
                        fontSize = 11.sp,
                        color = OnPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (selectedPromoTab == "Mã giảm giá") {
            items(promotionList, key = { it.id }) { promo ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = BorderStroke(1.dp, BorderDivider)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = promo.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = "${promo.discount} • HSD: ${promo.dateRange}", fontSize = 12.sp, color = MutedText)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (promo.status == "Đang chạy") SuccessBg else WarningBg)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = promo.status,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (promo.status == "Đang chạy") SuccessText else WarningText
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = BorderDivider)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Xem doanh thu: 28.45M", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryCTA)
                            Button(
                                onClick = {
                                    promo.status = if (promo.status == "Đang chạy") "Tạm dừng" else "Đang chạy"
                                    val db = FirebaseFirestore.getInstance()
                                    db.collection("promotions").document(promo.id)
                                        .update("trang_thai_khuyen_mai", if (promo.status == "Đang chạy") "Đang chạy" else "Tạm dừng")
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (promo.status == "Đang chạy") "Tạm dừng" else "Tiếp tục",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SecondarySoftText
                                )
                            }
                        }
                    }
                }
            }
        } else {
            items(campaignList, key = { it.id }) { camp ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = BorderStroke(1.dp, BorderDivider)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = camp.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = "${camp.discount} • ${camp.dateRange}", fontSize = 12.sp, color = MutedText)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (camp.status == "Đang chạy") SuccessBg else WarningBg)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = camp.status,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (camp.status == "Đang chạy") SuccessText else WarningText
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = BorderDivider)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Doanh thu: ${camp.revenue}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DangerText)
                            Button(
                                onClick = {
                                    camp.status = if (camp.status == "Đang chạy") "Tạm dừng" else "Đang chạy"
                                    val db = FirebaseFirestore.getInstance()
                                    db.collection("promotions").document(camp.id)
                                        .update("status", camp.status)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (camp.status == "Đang chạy") "Tạm dừng" else "Tiếp tục",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SecondarySoftText
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
