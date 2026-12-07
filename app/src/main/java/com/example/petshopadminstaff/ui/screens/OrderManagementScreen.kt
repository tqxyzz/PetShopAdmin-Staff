package com.example.petshopadminstaff.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.petshopadminstaff.data.OrderItem
import com.example.petshopadminstaff.data.PetShopRepository
import com.example.petshopadminstaff.ui.theme.*
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun OrderManagementScreen(onLogout: () -> Unit) {
    var selectedTab by remember { mutableStateOf("Tất cả (5)") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedOrderForDetail by remember { mutableStateOf<OrderItem?>(null) }

    val tabs = listOf("Tất cả (5)", "Chờ xác nhận", "Đang chuẩn bị", "Đang giao", "Đã hủy")

    val filteredOrders = PetShopRepository.orders.filter { order ->
        val status = order.trangThaiDonHang
        val matchesTab = when (selectedTab) {
            "Chờ xác nhận" -> status.contains("Chờ xác nhận", true)
            "Đang chuẩn bị" -> status.contains("Đang chuẩn bị", true)
            "Đang giao" -> status.contains("Đang giao", true)
            "Đã hủy" -> status.contains("Đã hủy", true) || status.contains("Hủy", true)
            else -> true
        }
        val matchesSearch = searchQuery.isBlank() || order.maDonHang.contains(searchQuery, ignoreCase = true) || order.tenNguoiNhan.contains(searchQuery, ignoreCase = true)
        matchesTab && matchesSearch
    }

    if (selectedOrderForDetail != null) {
        OrderDetailScreen(
            order = selectedOrderForDetail!!,
            onBack = { selectedOrderForDetail = null },
            onStatusUpdated = { newStatus ->
                selectedOrderForDetail?.trangThaiDonHang = newStatus
            }
        )
    } else {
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
                    Text(text = "AVOCADO PETSHOP", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MutedText)
                    Text(text = "Quản lý đơn hàng", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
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

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(text = "Tìm kiếm đơn (#AVO), tên khách...", color = PlaceholderText, fontSize = 13.sp) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SecondarySurface,
                    unfocusedContainerColor = SecondarySurface,
                    disabledContainerColor = SecondarySurface,
                    focusedBorderColor = PrimaryCTA,
                    unfocusedBorderColor = BorderDivider
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Status Tabs
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tabs) { tab ->
                    val isSelected = selectedTab == tab
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) PrimaryCTA else SecondarySurface)
                            .clickable { selectedTab = tab }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) OnPrimary else SecondaryText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Orders List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredOrders) { order ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedOrderForDetail = order },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = CardSurface),
                        border = BorderStroke(1.dp, BorderDivider)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = order.maDonHang, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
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
                            Text(text = "Khách hàng: ${order.tenNguoiNhan}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = SecondaryText)
                            Text(text = "SĐT: ${order.sdtNguoiNhan} • ${order.itemsSummary}", fontSize = 12.sp, color = MutedText)
                            Text(text = "Địa chỉ: ${order.diaChiGiaoHang}", fontSize = 12.sp, color = SecondaryText, maxLines = 1)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = order.tongTienDonHang, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = DangerText)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { selectedOrderForDetail = order },
                                        colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(text = "Chi tiết", fontSize = 11.sp, color = SecondarySoftText)
                                    }
                                    if (order.trangThaiDonHang.contains("Chờ xác nhận", true)) {
                                        Button(
                                            onClick = {
                                                order.trangThaiDonHang = "Đang chuẩn bị"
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
    }
}

@Composable
fun OrderDetailScreen(order: OrderItem, onBack: () -> Unit, onStatusUpdated: (String) -> Unit) {
    var currentStatus by remember { mutableStateOf(order.trangThaiDonHang) }
    val orderItemsList = remember { mutableStateListOf<Map<String, Any>>() }

    // Fetch order items dynamically from Firebase Firestore "order_items" collection
    LaunchedEffect(order.maDonHang) {
        val db = FirebaseFirestore.getInstance()
        db.collection("order_items")
            .whereEqualTo("ma_don_hang", order.maDonHang)
            .get()
            .addOnSuccessListener { snapshot ->
                orderItemsList.clear()
                if (!snapshot.isEmpty) {
                    for (doc in snapshot.documents) {
                        val map = doc.data ?: emptyMap()
                        orderItemsList.add(map)
                    }
                } else {
                    // Fallback to default product matching order or repository products
                    orderItemsList.add(mapOf(
                        "ten_san_pham" to "Hạt Royal Canin Indoor 2kg",
                        "so_luong_don_hang" to 1,
                        "gia_don_hang" to order.tongTienDonHang,
                        "imageUrl" to "https://images.unsplash.com/photo-1548767797-d8c844163c4c?w=500"
                    ))
                }
            }
            .addOnFailureListener {
                orderItemsList.clear()
                orderItemsList.add(mapOf(
                    "ten_san_pham" to "Hạt Royal Canin Indoor 2kg",
                    "so_luong_don_hang" to 1,
                    "gia_don_hang" to order.tongTienDonHang,
                    "imageUrl" to "https://images.unsplash.com/photo-1548767797-d8c844163c4c?w=500"
                ))
            }
    }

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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(text = "← Quay lại", fontSize = 12.sp, color = SecondarySoftText)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = "Chi tiết đơn hàng ${order.maDonHang}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
            }
        }

        // Order Info Card
        item {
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
                        Text(text = "Trạng thái đơn hàng:", fontSize = 13.sp, color = MutedText)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (currentStatus.contains("Chờ xác nhận", true)) WarningBg else SuccessBg)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = currentStatus,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (currentStatus.contains("Chờ xác nhận", true)) WarningText else SuccessText
                            )
                        }
                    }
                    HorizontalDivider(color = BorderDivider)
                    Text(text = "👤 Người nhận: ${order.tenNguoiNhan}", fontSize = 13.sp, color = PrimaryText, fontWeight = FontWeight.Bold)
                    Text(text = "📞 Số điện thoại: ${order.sdtNguoiNhan}", fontSize = 13.sp, color = SecondaryText)
                    Text(text = "📍 Địa chỉ giao: ${order.diaChiGiaoHang}", fontSize = 13.sp, color = SecondaryText)
                    HorizontalDivider(color = BorderDivider)
                    Text(text = "🚚 Vận chuyển: ${order.tenNguoiGiaoHang} (${order.soDienThoaiNguoiGiao})", fontSize = 13.sp, color = SecondaryText)
                    Text(text = "📅 Ngày đặt: ${order.ngayDatHang}", fontSize = 12.sp, color = MutedText)
                }
            }
        }

        // Products in Order Header
        item {
            Text(text = "📦 Danh sách sản phẩm trong đơn (${orderItemsList.size})", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
        }

        // Products List in Order (Loaded dynamically from Firebase order_items)
        items(orderItemsList) { itemMap ->
            val productName = itemMap["ten_san_pham"]?.toString() ?: "Sản phẩm thú cưng"
            val quantity = itemMap["so_luong_don_hang"]?.toString() ?: "1"
            val price = itemMap["gia_don_hang"]?.toString() ?: order.tongTienDonHang
            val imageUrl = itemMap["imageUrl"]?.toString() ?: "https://images.unsplash.com/photo-1548767797-d8c844163c4c?w=500"

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, BorderDivider)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SecondarySurface),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = productName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryText, maxLines = 1)
                        Text(text = "Số lượng: $quantity", fontSize = 11.sp, color = MutedText)
                        Text(text = price, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DangerText)
                    }
                }
            }
        }

        // Total & Action Button (Only show "Xác nhận đơn hàng" when status is "Chờ xác nhận")
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, BorderDivider)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Tổng tiền thanh toán:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                        Text(text = order.tongTienDonHang, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = DangerText)
                    }

                    if (currentStatus.contains("Chờ xác nhận", true)) {
                        Button(
                            onClick = {
                                currentStatus = "Đang chuẩn bị"
                                order.trangThaiDonHang = "Đang chuẩn bị"
                                onStatusUpdated("Đang chuẩn bị")
                                FirebaseFirestore.getInstance().collection("orders").document(order.maDonHang)
                                    .update("trang_thai_don_hang", "Đang chuẩn bị")
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA)
                        ) {
                            Text(text = "✅ Xác nhận đơn hàng", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = OnPrimary)
                        }
                    }
                }
            }
        }
    }
}
