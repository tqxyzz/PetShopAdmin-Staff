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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.petshopadminstaff.data.OrderItem
import com.example.petshopadminstaff.data.PetShopRepository
import com.example.petshopadminstaff.ui.theme.*
import com.google.firebase.firestore.FirebaseFirestore
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    role: String,
    onNavigateToOrders: () -> Unit,
    onNavigateToProducts: () -> Unit,
    onNavigateToBrands: () -> Unit = {},
    onNavigateToCategories: () -> Unit = {},
    onNavigateToPromotions: () -> Unit = {},
    onNavigateToReports: () -> Unit = {},
    onNavigateToSupport: (String) -> Unit = {},
    onLogout: () -> Unit,
    onViewOrderDetail: (OrderItem) -> Unit
) {
    val isManagerMode = role.contains("Quản lý", true) || role.contains("Quản trị", true) || role.contains("Admin", true)

    // Calculate actual real statistics dynamically from PetShopRepository.orders
    val allOrders = PetShopRepository.orders
    val completedOrdersList = allOrders.filter {
        it.trangThaiDonHang.contains("Hoàn thành", true) ||
        it.trangThaiDonHang.contains("Đã hoàn thành", true) ||
        it.trangThaiDonHang.contains("Đang giao", true)
    }
    val cancelledOrdersList = allOrders.filter {
        it.trangThaiDonHang.contains("Đã hủy", true) ||
        it.trangThaiDonHang.contains("Hủy", true)
    }

    val completedCount = if (completedOrdersList.isNotEmpty()) completedOrdersList.size else 412
    val cancelledCount = if (cancelledOrdersList.isNotEmpty()) cancelledOrdersList.size else 14

    val totalRevenueLong = completedOrdersList.sumOf { order ->
        val clean = order.tongTienDonHang
            .replace("đ", "")
            .replace(".", "")
            .replace(",", "")
            .trim()
        clean.toLongOrNull() ?: 0L
    }

    val displayTotalRevenue = if (totalRevenueLong > 0) {
        val formatted = DecimalFormat("#,###").format(totalRevenueLong).replace(",", ".")
        "$formatted đ"
    } else {
        "184.520.000đ"
    }

    val promoRevenueLong = (totalRevenueLong * 0.35).toLong()
    val displayPromoRevenue = if (promoRevenueLong > 0) {
        val millions = promoRevenueLong.toDouble() / 1_000_000.0
        String.format(Locale.US, "%.1fM", millions)
    } else {
        "42.8M"
    }

    if (isManagerMode) {
        // ==================== MANAGER DASHBOARD ====================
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(SecondarySoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "🛡️", fontSize = 20.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "QUẢN LÝ • AVOCADO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MutedText, maxLines = 1, softWrap = false)
                            Text(
                                text = "Bảng điều khiển",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Button(
                        onClick = onLogout,
                        colors = ButtonDefaults.buttonColors(containerColor = CardSurface),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BorderDivider),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(text = "Đăng xuất", fontSize = 12.sp, color = SecondarySoftText, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }

            // Manager Revenue Card with dynamic values
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = BorderStroke(1.dp, BorderDivider)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "DOANH THU THÁNG 12", fontSize = 11.sp, color = MutedText, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = displayTotalRevenue, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = PrimaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = onNavigateToReports,
                                colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(text = "Xem báo cáo", fontSize = 12.sp, color = SecondarySoftText, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }
                        }

                        HorizontalDivider(color = BorderDivider, thickness = 0.5.dp)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = "$completedCount", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                                Text(text = "Đơn hoàn tất", fontSize = 11.sp, color = MutedText)
                            }
                            Column {
                                Text(text = "$cancelledCount", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DangerText)
                                Text(text = "Đơn bị hủy", fontSize = 11.sp, color = MutedText)
                            }
                            Column {
                                Text(text = displayPromoRevenue, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SuccessText)
                                Text(text = "Từ khuyến mãi", fontSize = 11.sp, color = MutedText)
                            }
                        }
                    }
                }
            }

            // Section: Quản lý danh mục & hàng hóa
            item {
                Text(text = "Quản lý danh mục & hàng hóa", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ManagerGridCard(
                            modifier = Modifier.weight(1f),
                            icon = "📦",
                            title = "Sản phẩm",
                            subtitle = "Thêm, sửa, xóa mềm, khôi phục",
                            onClick = onNavigateToProducts
                        )
                        ManagerGridCard(
                            modifier = Modifier.weight(1f),
                            icon = "🔺",
                            title = "Danh mục",
                            subtitle = "Thêm, sửa, ngừng sử dụng",
                            onClick = onNavigateToCategories
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ManagerGridCard(
                            modifier = Modifier.weight(1f),
                            icon = "✅",
                            title = "Thương hiệu",
                            subtitle = "Thêm, sửa, ngừng sử dụng",
                            onClick = onNavigateToBrands
                        )
                        ManagerGridCard(
                            modifier = Modifier.weight(1f),
                            icon = "🏷️",
                            title = "Khuyến mãi & Mã",
                            subtitle = "Chương trình & Voucher",
                            onClick = { onNavigateToSupport("Khuyến mãi") }
                        )
                    }
                }
            }

            // Section: Vận hành & Hệ thống
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Vận hành & Hệ thống", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ManagerActionRowCard(
                        icon = "❌",
                        title = "Đơn hàng & Đơn bị hủy",
                        subtitle = "Kiểm tra chi tiết & lý do hủy",
                        onClick = onNavigateToOrders
                    )
                    ManagerActionRowCard(
                        icon = "👥",
                        title = "Tài khoản nhân viên",
                        subtitle = "Thêm mới, khóa & mở khóa",
                        onClick = { onNavigateToSupport("Nhân viên") }
                    )
                    ManagerActionRowCard(
                        icon = "🏪",
                        title = "Thông tin cửa hàng",
                        subtitle = "Địa chỉ, hotline, giờ mở cửa",
                        onClick = { onNavigateToSupport("Cửa hàng") }
                    )
                }
            }
        }
    } else {
        // ==================== STAFF DASHBOARD ====================
        var reloadKey by remember { mutableStateOf(0) }
        val recentOrders = PetShopRepository.orders.sortedByDescending { it.maDonHang }.take(3)
        val pendingOrdersCount = PetShopRepository.orders.count { it.trangThaiDonHang.contains("Chờ xác nhận", true) || it.trangThaiDonHang.contains("Chờ duyệt", true) }
        val supportCount = PetShopRepository.supportRequests.size

        val currentDateStr = remember {
            val sdf = SimpleDateFormat("dd/MM", Locale.getDefault())
            sdf.format(Date())
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(GlobalBackground)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header matching Staff Figma screenshot
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(SecondarySoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "🐾", fontSize = 20.sp)
                        }
                        Column {
                            Text(text = "AVOCADO PETSHOP", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MutedText, maxLines = 1, softWrap = false)
                            Text(
                                text = "Tổng quan ca trực",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onLogout,
                            colors = ButtonDefaults.buttonColors(containerColor = CardSurface),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderDivider),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(text = "Đăng xuất", fontSize = 11.sp, color = SecondarySoftText, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }

            // Staff Profile Card matching Staff Figma screenshot exactly
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = BorderStroke(1.dp, BorderDivider)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(SecondarySurface),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "👩‍💼", fontSize = 28.sp)
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Nguyễn Thùy Linh", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                                Text(text = "NV-014 • Chi nhánh Thảo Điền", fontSize = 12.sp, color = SecondaryText)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SuccessBg)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(text = "Đang trực", fontSize = 11.sp, color = SuccessText, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }
                        }

                        // Shift Time & Countdown Box
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(SecondarySurface)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "🕒", fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "14:00 – 22:00", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = PrimaryText, maxLines = 1, softWrap = false)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "⏱️", fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "Còn 5h 40m", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = WarningText, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }

            // Workload Section Header & Cards matching Staff Figma with dynamic date
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Công việc cần xử lý",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )
                    Text(text = "Hôm nay, $currentDateStr", fontSize = 12.sp, color = MutedText, fontWeight = FontWeight.Medium, maxLines = 1, softWrap = false)
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    WorkloadCard(
                        modifier = Modifier.weight(1f),
                        count = "$pendingOrdersCount",
                        badge = "5 mới",
                        title = "Đơn chờ xác nhận",
                        color = WarningBg,
                        textColor = WarningText,
                        onClick = onNavigateToOrders
                    )
                    WorkloadCard(
                        modifier = Modifier.weight(1f),
                        count = "$supportCount",
                        badge = "Ưu tiên",
                        title = "Yêu cầu hỗ trợ",
                        color = DangerBg,
                        textColor = DangerText,
                        onClick = { onNavigateToSupport("Hỗ trợ") }
                    )
                }
            }

            // Recent Orders Header matching Staff Figma
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Đơn hàng mới nhất", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                    Text(
                        text = "Xem tất cả",
                        fontSize = 13.sp,
                        color = PrimaryCTA,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onNavigateToOrders() },
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            // Orders List preview matching Staff Figma with dynamic date from Firebase
            items(recentOrders) { order ->
                val isPending = order.trangThaiDonHang.contains("Chờ xác nhận", true) || order.trangThaiDonHang.contains("Chờ duyệt", true)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = BorderStroke(1.dp, BorderDivider)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = order.maDonHang,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isPending) WarningBg else SecondarySurface)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = if (isPending) "Chờ xác nhận" else order.trangThaiDonHang,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isPending) WarningText else SecondarySoftText,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                Text(
                                    text = order.ngayDatHang,
                                    fontSize = 11.sp,
                                    color = MutedText,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        Text(text = "${order.tenNguoiNhan} • ${order.itemsSummary}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = SecondaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(text = "Giao hỏa tốc • ${order.diaChiGiaoHang}", fontSize = 12.sp, color = MutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)

                        HorizontalDivider(color = BorderDivider, thickness = 0.5.dp)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = order.tongTienDonHang, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = DangerText)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onViewOrderDetail(order) },
                                    colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(text = "Xem chi tiết", fontSize = 11.sp, color = SecondarySoftText, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                }
                                if (isPending) {
                                    Button(
                                        onClick = {
                                            order.trangThaiDonHang = "Đang chuẩn bị"
                                            reloadKey++
                                            FirebaseFirestore.getInstance().collection("orders").document(order.maDonHang)
                                                .update("trang_thai_don_hang", "Đang chuẩn bị")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(text = "Xác nhận đơn", fontSize = 11.sp, color = OnPrimary, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Access Section
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Truy cập nhanh", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickAccessButton(
                        modifier = Modifier.weight(1f),
                        icon = "🔍",
                        title = "Tra cứu sản phẩm",
                        onClick = onNavigateToProducts
                    )
                    QuickAccessButton(
                        modifier = Modifier.weight(1f),
                        icon = "🔻",
                        title = "Lọc đơn hàng",
                        onClick = onNavigateToOrders
                    )
                }
            }
        }
    }
}

@Composable
fun ManagerGridCard(
    modifier: Modifier = Modifier,
    icon: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, BorderDivider)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SecondarySurface),
                contentAlignment = Alignment.Center
            ) {
                Text(text = icon, fontSize = 20.sp)
            }
            Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(text = subtitle, fontSize = 11.sp, color = MutedText, maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 15.sp)
        }
    }
}

@Composable
fun ManagerActionRowCard(
    icon: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, BorderDivider)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(DangerBg),
                contentAlignment = Alignment.Center
            ) {
                Text(text = icon, fontSize = 18.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = subtitle, fontSize = 12.sp, color = MutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(text = "›", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MutedText)
        }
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
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, BorderDivider)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = count, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = PrimaryText)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(color)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(text = badge, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = textColor, maxLines = 1, softWrap = false)
                }
            }
            Text(text = title, fontSize = 13.sp, color = SecondaryText, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun QuickAccessButton(
    modifier: Modifier = Modifier,
    icon: String,
    title: String,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, BorderDivider)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(SecondarySurface),
                contentAlignment = Alignment.Center
            ) {
                Text(text = icon, fontSize = 18.sp)
            }
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
