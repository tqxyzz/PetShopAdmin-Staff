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
import com.example.petshopadminstaff.ui.theme.*
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun SupportReportsScreen(initialSection: String = "Hỗ trợ", isStaffOnly: Boolean = false, onLogout: () -> Unit) {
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
                Text(text = if (isStaffOnly) "Yêu cầu hỗ trợ" else "Quản trị & Hỗ trợ", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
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
            else -> SupportSection()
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
    var seedStatus by remember { mutableStateOf("") }
    var isSeeding by remember { mutableStateOf(false) }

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
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Tên cửa hàng / Chi nhánh", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = "Avocado PetShop – Thảo Điền",
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text(text = "Hotline", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = "1900 6868",
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text(text = "Địa chỉ chi nhánh", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = "128 Xuân Thùy, P. Thảo Điền, TP. Thủ Đức, TP. HCM",
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Seed Button for uploading initial asset data to Firebase
                Button(
                    onClick = {
                        isSeeding = true
                        seedStatus = "Đang tải dữ liệu lên Firebase..."
                        PetShopRepository.seedAllDataToFirebase { _, message ->
                            isSeeding = false
                            seedStatus = message
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SecondarySoftText),
                    enabled = !isSeeding
                ) {
                    Text(
                        text = if (isSeeding) "Đang tải lên..." else "📥 Tải toàn bộ dữ liệu mẫu lên Firebase",
                        fontWeight = FontWeight.Bold,
                        color = OnPrimary
                    )
                }

                if (seedStatus.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = seedStatus, fontSize = 12.sp, color = SuccessText)
                }

                Spacer(modifier = Modifier.height(12.dp))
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
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Báo cáo doanh thu & Thống kê", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, BorderDivider)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "TỔNG DOANH THU THÁNG 12", fontSize = 11.sp, color = MutedText, fontWeight = FontWeight.Bold)
                Text(text = "184.520.000đ", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = DangerText)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "📈 Tăng 14.2% so với tháng trước", fontSize = 12.sp, color = SuccessText, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = BorderDivider)
                Spacer(modifier = Modifier.height(16.dp))

                Text(text = "Doanh thu từ chương trình", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "Siêu Sale Giáng Sinh Boss", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = SecondaryText)
                        Text(text = "84 đơn hàng áp dụng • Giảm 15%", fontSize = 11.sp, color = MutedText)
                    }
                    Text(text = "28.450.000đ", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                }
            }
        }
    }
}

@Composable
fun PromotionSection() {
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
                Text(text = "Chương trình Khuyến mãi & Voucher", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                Button(
                    onClick = { },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(text = "+ Tạo mới", fontSize = 11.sp, color = OnPrimary)
                }
            }
        }
        items(PetShopRepository.promotions) { promo ->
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
                        Text(text = promo.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(SuccessBg)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(text = promo.status, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SuccessText)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = promo.discount, fontSize = 13.sp, color = SecondaryText)
                    Text(text = "Thời gian: ${promo.dateRange}", fontSize = 12.sp, color = MutedText)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Doanh thu: ${promo.revenue}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DangerText)
                        Button(
                            onClick = { },
                            colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(text = "Tạm dừng", fontSize = 11.sp, color = SecondarySoftText)
                        }
                    }
                }
            }
        }
    }
}
