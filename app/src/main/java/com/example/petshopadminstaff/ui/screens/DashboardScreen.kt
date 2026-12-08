package com.example.petshopadminstaff.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.petshopadminstaff.data.PetShopRepository
import com.example.petshopadminstaff.ui.theme.*
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun DashboardScreen(role: String, onNavigateToOrders: () -> Unit, onNavigateToProducts: () -> Unit, onLogout: () -> Unit) {
    var isManagerMode by remember { mutableStateOf(role == "Quản lý") }
    var reloadKey by remember { mutableStateOf(0) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "AVOCADO PETSHOP", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MutedText)
                    Text(
                        text = if (isManagerMode) "Bảng điều khiển Quản lý" else "Tổng quan ca trực",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )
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
        }

        // Staff Info Card or Admin Revenue Card
        item {
            if (isManagerMode) {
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
                                Text(text = "DOANH THU THÁNG 12", fontSize = 11.sp, color = MutedText, fontWeight = FontWeight.Bold)
                                Text(text = "184.520.000đ", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = PrimaryText)
                            }
                            Button(
                                onClick = { },
                                colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(text = "Xem báo cáo", fontSize = 12.sp, color = SecondarySoftText)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CardStatMini(modifier = Modifier.weight(1f), title = "Đơn hoàn tất", value = "412")
                            CardStatMini(modifier = Modifier.weight(1f), title = "Đơn bị hủy", value = "14")
                            CardStatMini(modifier = Modifier.weight(1f), title = "Khuyến mãi", value = "42.8M")
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = BorderStroke(1.dp, BorderDivider)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(SecondarySurface),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "👩‍💼", fontSize = 24.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "Nguyễn Thùy Linh", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(SuccessBg)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(text = "Đang trực", fontSize = 10.sp, color = SuccessText, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text(text = "NV-014 • Chi nhánh Thảo Điền", fontSize = 12.sp, color = SecondaryText)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "🕒 14:00 - 22:00", fontSize = 11.sp, color = MutedText)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(text = "⏳ Còn 5h 40m", fontSize = 11.sp, color = WarningText, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        // Quick Stats / Workload
        item {
            Text(
                text = if (isManagerMode) "Quản lý danh mục & hàng hóa" else "Công việc cần xử lý",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryText
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WorkloadCard(
                    modifier = Modifier.weight(1f),
                    count = "${PetShopRepository.orders.size}",
                    badge = "Mới",
                    title = "Đơn hàng hệ thống",
                    color = WarningBg,
                    textColor = WarningText,
                    onClick = onNavigateToOrders
                )
                WorkloadCard(
                    modifier = Modifier.weight(1f),
                    count = "${PetShopRepository.products.size}",
                    badge = "Kho",
                    title = "Sản phẩm quản lý",
                    color = SuccessBg,
                    textColor = SuccessText,
                    onClick = onNavigateToProducts
                )
            }
        }

        // Recent Orders Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Đơn hàng mới nhất ($reloadKey)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                Text(
                    text = "Xem tất cả",
                    fontSize = 12.sp,
                    color = PrimaryCTA,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onNavigateToOrders() }
                )
            }
        }

        // Orders List preview
        items(PetShopRepository.orders.take(3)) { order ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToOrders() },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, BorderDivider)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = order.maDonHang, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    when {
                                        order.trangThaiDonHang.contains("Chờ xác nhận", true) -> WarningBg
                                        order.trangThaiDonHang.contains("Đang chuẩn bị", true) -> SecondarySurface
                                        else -> SuccessBg
                                    }
                                )
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = order.trangThaiDonHang,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    order.trangThaiDonHang.contains("Chờ xác nhận", true) -> WarningText
                                    order.trangThaiDonHang.contains("Đang chuẩn bị", true) -> SecondarySoftText
                                    else -> SuccessText
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Khách hàng: ${order.tenNguoiNhan} • ${order.itemsSummary}", fontSize = 12.sp, color = SecondaryText)
                    Text(text = "SĐT: ${order.sdtNguoiNhan} • Ngày: ${order.ngayDatHang}", fontSize = 11.sp, color = MutedText)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = order.tongTienDonHang, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DangerText)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onNavigateToOrders,
                                colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(text = "Xem chi tiết", fontSize = 11.sp, color = SecondarySoftText)
                            }
                            if (order.trangThaiDonHang.contains("Chờ xác nhận", true)) {
                                Button(
                                    onClick = {
                                        order.trangThaiDonHang = "Đang chuẩn bị"
                                        reloadKey++
                                        FirebaseFirestore.getInstance().collection("orders").document(order.maDonHang)
                                            .update("trang_thai_don_hang", "Đang chuẩn bị")
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(text = "Xác nhận đơn", fontSize = 11.sp, color = OnPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CardStatMini(modifier: Modifier = Modifier, title: String, value: String) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(SecondarySurface)
            .padding(10.dp)
    ) {
        Text(text = title, fontSize = 10.sp, color = MutedText)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
    }
}

@Composable
fun WorkloadCard(
    modifier: Modifier = Modifier,
    count: String,
    badge: String,
    title: String,
    color: androidx.compose.ui.graphics.Color,
    textColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, BorderDivider)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = count, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = PrimaryText)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(color)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(text = badge, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = textColor)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = title, fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
        }
    }
}
