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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.petshopadminstaff.data.OrderItem
import com.example.petshopadminstaff.data.PetShopRepository
import com.example.petshopadminstaff.ui.theme.*

@Composable
fun OrderManagementScreen() {
    var selectedTab by remember { mutableStateOf("Tất cả (5)") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedOrderForDetail by remember { mutableStateOf<OrderItem?>(null) }

    val tabs = listOf("Tất cả (5)", "Chờ xác nhận", "Đang chuẩn bị", "Đang giao", "Đã hủy")

    val filteredOrders = PetShopRepository.orders.filter { order ->
        val matchesTab = when (selectedTab) {
            "Chờ xác nhận" -> order.trangThaiDonHang == "Chờ xác nhận"
            "Đang chuẩn bị" -> order.trangThaiDonHang == "Đang chuẩn bị"
            "Đang giao" -> order.trangThaiDonHang == "Đang giao"
            "Đã hủy" -> order.trangThaiDonHang == "Đã hủy"
            else -> true
        }
        val matchesSearch = searchQuery.isBlank() || order.maDonHang.contains(searchQuery, ignoreCase = true) || order.tenNguoiNhan.contains(searchQuery, ignoreCase = true)
        matchesTab && matchesSearch
    }

    if (selectedOrderForDetail != null) {
        OrderDetailScreen(order = selectedOrderForDetail!!, onBack = { selectedOrderForDetail = null })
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
                    onClick = { },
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

            // Filter Tabs
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tabs) { tab ->
                    val isSelected = selectedTab == tab
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) PrimaryCTA else SecondarySurface)
                            .clickable { selectedTab = tab }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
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
                        shape = RoundedCornerShape(12.dp),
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
                                            when (order.trangThaiDonHang) {
                                                "Chờ xác nhận" -> WarningBg
                                                "Đang chuẩn bị" -> SecondarySurface
                                                "Đã hủy" -> DangerBg
                                                else -> SuccessBg
                                            }
                                        )
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = order.trangThaiDonHang,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when (order.trangThaiDonHang) {
                                            "Chờ xác nhận" -> WarningText
                                            "Đang chuẩn bị" -> SecondarySoftText
                                            "Đã hủy" -> DangerText
                                            else -> SuccessText
                                        }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Khách hàng: ${order.tenNguoiNhan}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = SecondaryText)
                            Text(text = "SĐT: ${order.sdtNguoiNhan} • ${order.diaChiGiaoHang}", fontSize = 12.sp, color = MutedText)
                            Text(text = order.itemsSummary, fontSize = 12.sp, color = SecondaryText)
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
                                    Button(
                                        onClick = { },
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

@Composable
fun OrderDetailScreen(order: OrderItem, onBack: () -> Unit) {
    var selectedStatus by remember { mutableStateOf(order.trangThaiDonHang) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackground)
            .padding(16.dp)
    ) {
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
            Text(text = "Chi tiết đơn ${order.maDonHang}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, BorderDivider)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Thông tin khách hàng", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "Họ tên: ${order.tenNguoiNhan}", fontSize = 13.sp, color = SecondaryText)
                Text(text = "SĐT: ${order.sdtNguoiNhan}", fontSize = 13.sp, color = SecondaryText)
                Text(text = "Địa chỉ: ${order.diaChiGiaoHang}", fontSize = 13.sp, color = SecondaryText)
                Text(text = "Hình thức giao: ${order.tenNguoiGiaoHang}", fontSize = 13.sp, color = MutedText)

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = BorderDivider)
                Spacer(modifier = Modifier.height(14.dp))

                Text(text = "Sản phẩm", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = order.itemsSummary, fontSize = 13.sp, color = SecondaryText)

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = BorderDivider)
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Tổng thanh toán (COD):", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                    Text(text = order.tongTienDonHang, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = DangerText)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(text = "Cập nhật trạng thái đơn", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SecondaryText)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = selectedStatus,
                    onValueChange = { selectedStatus = it },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(text = "Lưu trạng thái", color = SecondarySoftText, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onBack,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(text = "Xác nhận đơn", color = OnPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
