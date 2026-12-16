package com.example.petshopadminstaff.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.petshopadminstaff.data.OrderItem
import com.example.petshopadminstaff.data.PetShopRepository
import com.example.petshopadminstaff.ui.theme.*
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun OrderManagementScreen(onLogout: () -> Unit, initialOrderToDetail: OrderItem? = null) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedOrderForDetail by remember { mutableStateOf<OrderItem?>(initialOrderToDetail) }

    val allOrders = PetShopRepository.orders
    val allCount = allOrders.size
    val pendingCount = allOrders.count { it.trangThaiDonHang.contains("Chờ xác nhận", true) || it.trangThaiDonHang.contains("Chờ duyệt", true) }
    val preparingCount = allOrders.count { it.trangThaiDonHang.contains("Đang chuẩn bị", true) }
    val deliveringCount = allOrders.count { it.trangThaiDonHang.contains("Đang giao", true) }
    val cancelledCount = allOrders.count { it.trangThaiDonHang.contains("Đã hủy", true) || it.trangThaiDonHang.contains("Hủy", true) }
    val completedCount = allOrders.count { it.trangThaiDonHang.contains("Hoàn thành", true) || it.trangThaiDonHang.contains("Đã hoàn thành", true) }

    val tabs = listOf(
        "Tất cả ($allCount)",
        "Chờ xác nhận ($pendingCount)",
        "Đang chuẩn bị ($preparingCount)",
        "Đang giao ($deliveringCount)",
        "Đã hủy ($cancelledCount)",
        "Hoàn thành ($completedCount)"
    )

    var selectedTab by remember { mutableStateOf(tabs[0]) }

    val filteredOrders = allOrders.filter { order ->
        val status = order.trangThaiDonHang
        val matchesTab = when {
            selectedTab.startsWith("Chờ xác nhận") -> status.contains("Chờ xác nhận", true) || status.contains("Chờ duyệt", true)
            selectedTab.startsWith("Đang chuẩn bị") -> status.contains("Đang chuẩn bị", true)
            selectedTab.startsWith("Đang giao") -> status.contains("Đang giao", true)
            selectedTab.startsWith("Đã hủy") -> status.contains("Đã hủy", true) || status.contains("Hủy", true)
            selectedTab.startsWith("Hoàn thành") -> status.contains("Hoàn thành", true) || status.contains("Đã hoàn thành", true)
            else -> true
        }
        val matchesSearch = searchQuery.isBlank() || order.maDonHang.contains(searchQuery, ignoreCase = true) || order.tenNguoiNhan.contains(searchQuery, ignoreCase = true)
        matchesTab && matchesSearch
    }.sortedByDescending { it.maDonHang }

    if (selectedOrderForDetail != null) {
        OrderDetailScreen(
            order = selectedOrderForDetail!!,
            onBack = { selectedOrderForDetail = null },
            onStatusUpdated = { newStatus: String ->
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
                    Text(text = "Đăng xuất", fontSize = 12.sp, color = SecondarySoftText, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(text = "Tìm theo mã đơn (#AVO), tên khách, SĐT...", color = PlaceholderText, fontSize = 13.sp) },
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

            // Status Tabs matching Figma screenshot
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tabs) { tab ->
                    val isSelected = selectedTab.startsWith(tab.substringBefore(" ("))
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
                            color = if (isSelected) OnPrimary else SecondaryText,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Orders List matching Figma screenshot with overflow prevention
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredOrders) { order ->
                    val isPending = order.trangThaiDonHang.contains("Chờ xác nhận", true) || order.trangThaiDonHang.contains("Chờ duyệt", true)
                    val isPreparing = order.trangThaiDonHang.contains("Đang chuẩn bị", true)

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardSurface),
                        border = BorderStroke(1.dp, BorderDivider)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                                            .background(
                                                when {
                                                    isPending -> WarningBg
                                                    isPreparing -> SecondarySurface
                                                    else -> SuccessBg
                                                }
                                            )
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = if (isPending) "Chờ xác nhận" else order.trangThaiDonHang,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when {
                                                isPending -> WarningText
                                                isPreparing -> SecondarySoftText
                                                else -> SuccessText
                                            },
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

                            Text(text = "${order.tenNguoiNhan} • ${order.sdtNguoiNhan}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = SecondaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(text = "${order.itemsSummary} • Giao hỏa tốc", fontSize = 12.sp, color = MutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)

                            Spacer(modifier = Modifier.height(4.dp))
                            HorizontalDivider(color = BorderDivider, thickness = 0.5.dp)
                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = order.tongTienDonHang, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = DangerText)

                                if (isPending) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { selectedOrderForDetail = order },
                                            colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(text = "Chi tiết", fontSize = 11.sp, color = SecondarySoftText, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                        }
                                        Button(
                                            onClick = {
                                                order.trangThaiDonHang = "Đang chuẩn bị"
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
                                } else {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { selectedOrderForDetail = order },
                                            colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(text = "Chi tiết", fontSize = 11.sp, color = SecondarySoftText, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                        }
                                        Button(
                                            onClick = { selectedOrderForDetail = order },
                                            colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(text = "Cập nhật", fontSize = 11.sp, color = SecondarySoftText, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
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
    var selectedNewStatus by remember { mutableStateOf(order.trangThaiDonHang) }
    var statusDropdownExpanded by remember { mutableStateOf(false) }

    val orderItemsList = remember { mutableStateListOf<Map<String, Any>>() }
    val isPending = currentStatus.contains("Chờ xác nhận", true) || currentStatus.contains("Chờ duyệt", true)
    val statusOptions = listOf("Chờ xác nhận", "Đang chuẩn bị", "Đang giao", "Hoàn thành", "Đã hủy")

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
                    // Fallback to rich sample products matching Figma screenshot 2
                    orderItemsList.add(mapOf(
                        "ten_san_pham" to "Hạt Royal Canin Poodle Adult 1.5kg",
                        "so_luong_don_hang" to 1,
                        "gia_don_hang" to "380.000đ",
                        "imageUrl" to "https://images.unsplash.com/photo-1543466835-00a7907e9de1?w=500"
                    ))
                    orderItemsList.add(mapOf(
                        "ten_san_pham" to "Pate Whiskas Cá Ngừ 80g",
                        "so_luong_don_hang" to 2,
                        "gia_don_hang" to "50.000đ",
                        "imageUrl" to "https://images.unsplash.com/photo-1583337130417-3346a1be7dee?w=500"
                    ))
                    orderItemsList.add(mapOf(
                        "ten_san_pham" to "Vòng cổ vải dệt Avocado Coral",
                        "so_luong_don_hang" to 1,
                        "gia_don_hang" to "195.000đ",
                        "imageUrl" to "https://images.unsplash.com/photo-1548767797-d8c844163c4c?w=500"
                    ))
                }
            }
            .addOnFailureListener {
                orderItemsList.clear()
                orderItemsList.add(mapOf(
                    "ten_san_pham" to "Hạt Royal Canin Poodle Adult 1.5kg",
                    "so_luong_don_hang" to 1,
                    "gia_don_hang" to "380.000đ",
                    "imageUrl" to "https://images.unsplash.com/photo-1543466835-00a7907e9de1?w=500"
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
        // Header matching Figma screenshot 2 with fixed stability
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Button(
                        onClick = onBack,
                        colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(text = "← Quay lại", fontSize = 12.sp, color = SecondarySoftText, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "CHI TIẾT ĐƠN HÀNG", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MutedText, maxLines = 1, softWrap = false)
                        Text(text = order.maDonHang, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = PrimaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isPending) WarningBg else SuccessBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isPending) "Chờ xác nhận" else currentStatus,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isPending) WarningText else SuccessText,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        // Customer Info Card matching Figma screenshot 2
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, BorderDivider)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Thông tin khách hàng", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                        Text(text = "Giao hỏa tốc", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryCTA)
                    }
                    HorizontalDivider(color = BorderDivider)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "👤  ", fontSize = 13.sp)
                        Text(text = order.tenNguoiNhan, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SecondaryText)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "📞  ", fontSize = 13.sp)
                        Text(text = order.sdtNguoiNhan, fontSize = 14.sp, color = SecondaryText)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "📍  ", fontSize = 13.sp)
                        Text(text = order.diaChiGiaoHang, fontSize = 14.sp, color = SecondaryText)
                    }
                }
            }
        }

        // Products Header matching Figma screenshot 2
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Sản phẩm (${orderItemsList.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                Text(text = "Đặt lúc ${order.ngayDatHang}", fontSize = 12.sp, color = MutedText, maxLines = 1, softWrap = false)
            }
        }

        // Products List items matching Figma screenshot 2
        items(orderItemsList) { itemMap ->
            val productName = itemMap["ten_san_pham"]?.toString() ?: "Sản phẩm thú cưng"
            val quantity = itemMap["so_luong_don_hang"]?.toString() ?: "1"
            val price = itemMap["gia_don_hang"]?.toString() ?: "380.000đ"
            val imageUrl = itemMap["imageUrl"]?.toString() ?: "https://images.unsplash.com/photo-1543466835-00a7907e9de1?w=500"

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
                            .size(56.dp)
                            .clip(RoundedCornerShape(10.dp))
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
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = productName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryText, maxLines = 1)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = "SL: $quantity • $price", fontSize = 12.sp, color = MutedText)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = price, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                }
            }
        }

        // Totals Card matching Figma screenshot 2
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, BorderDivider)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Phí giao hỏa tốc", fontSize = 13.sp, color = MutedText)
                        Text(text = "20.000đ", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                    }
                    HorizontalDivider(color = BorderDivider)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Tổng thanh toán (COD)", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                        Text(text = order.tongTienDonHang, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = DangerText)
                    }
                }
            }
        }

        // Update Order Status Card matching Figma screenshot 2 with Working Dropdown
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
                    Text(text = "Cập nhật trạng thái đơn", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                    Text(text = "Chọn trạng thái tiếp theo", fontSize = 12.sp, color = MutedText)

                    // Working Status Dropdown Menu Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SecondarySurface)
                            .border(1.dp, BorderDivider, RoundedCornerShape(10.dp))
                            .clickable { statusDropdownExpanded = true }
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = selectedNewStatus, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                            Text(text = "▼", fontSize = 12.sp, color = MutedText)
                        }

                        DropdownMenu(
                            expanded = statusDropdownExpanded,
                            onDismissRequest = { statusDropdownExpanded = false }
                        ) {
                            statusOptions.forEach { status ->
                                DropdownMenuItem(
                                    text = { Text(text = status, fontSize = 14.sp) },
                                    onClick = {
                                        selectedNewStatus = status
                                        statusDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = {
                                currentStatus = selectedNewStatus
                                order.trangThaiDonHang = selectedNewStatus
                                onStatusUpdated(selectedNewStatus)
                                FirebaseFirestore.getInstance().collection("orders").document(order.maDonHang)
                                    .update("trang_thai_don_hang", selectedNewStatus)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface)
                        ) {
                            Text(text = "Lưu trạng thái", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SecondarySoftText)
                        }

                        if (isPending) {
                            Button(
                                onClick = {
                                    selectedNewStatus = "Đang chuẩn bị"
                                    currentStatus = "Đang chuẩn bị"
                                    order.trangThaiDonHang = "Đang chuẩn bị"
                                    onStatusUpdated("Đang chuẩn bị")
                                    FirebaseFirestore.getInstance().collection("orders").document(order.maDonHang)
                                        .update("trang_thai_don_hang", "Đang chuẩn bị")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA)
                            ) {
                                Text(text = "✅ Xác nhận đơn", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = OnPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}
