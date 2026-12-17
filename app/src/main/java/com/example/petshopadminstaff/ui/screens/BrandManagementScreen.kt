package com.example.petshopadminstaff.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import com.example.petshopadminstaff.data.BrandItem
import com.example.petshopadminstaff.data.PetShopRepository
import com.example.petshopadminstaff.ui.theme.*
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun BrandManagementScreen(onBack: () -> Unit) {
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var currentBrandToEdit by remember { mutableStateOf<BrandItem?>(null) }
    var brandNameInput by remember { mutableStateOf("") }
    var brandOriginInput by remember { mutableStateOf("") }
    var brandDescInput by remember { mutableStateOf("") }
    var reloadKey by remember { mutableStateOf(0) }

    val brandList = remember(reloadKey, PetShopRepository.brands.size, PetShopRepository.products.size) {
        PetShopRepository.brands
    }

    // Add Brand Dialog
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(text = "Thêm thương hiệu mới", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = brandNameInput,
                        onValueChange = { brandNameInput = it },
                        label = { Text("Tên thương hiệu (VD: Royal Canin)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = brandOriginInput,
                        onValueChange = { brandOriginInput = it },
                        label = { Text("Xuất xứ (VD: Pháp)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = brandDescInput,
                        onValueChange = { brandDescInput = it },
                        label = { Text("Mô tả thương hiệu") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (brandNameInput.isNotBlank()) {
                            val brandId = "b_${System.currentTimeMillis()}"
                            val initials = brandNameInput.take(2).uppercase()
                            val newBrand = BrandItem(
                                maThuongHieu = brandId,
                                tenThuongHieu = brandNameInput.trim(),
                                quocGia = if (brandOriginInput.isNotBlank()) brandOriginInput.trim() else "Pháp",
                                danhGia = 5.0,
                                nguoiTheoDoi = "10k",
                                thongTinUuDai = "Voucher ưu đãi đối tác",
                                soLuongSanPham = "12 SP",
                                logoText = initials,
                                moTaThuongHieu = if (brandDescInput.isNotBlank()) brandDescInput.trim() else "Thương hiệu đối tác chính hãng",
                                status = "Đang hợp tác"
                            )
                            PetShopRepository.brands.add(newBrand)

                            val brandMap = mapOf(
                                "ma_thuong_hieu" to brandId,
                                "ten_thuong_hieu" to brandNameInput.trim(),
                                "quoc_gia" to newBrand.quocGia,
                                "mo_ta_thuong_hieu" to newBrand.moTaThuongHieu,
                                "status" to "Đang hợp tác"
                            )
                            val db = FirebaseFirestore.getInstance()
                            db.collection("brands").document(brandId).set(brandMap)

                            brandNameInput = ""
                            brandOriginInput = ""
                            brandDescInput = ""
                            showAddDialog = false
                            reloadKey++
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA)
                ) {
                    Text("Lưu", color = OnPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }

    // Edit Brand Dialog
    if (showEditDialog && currentBrandToEdit != null) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text(text = "Sửa thông tin thương hiệu", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = brandNameInput,
                        onValueChange = { brandNameInput = it },
                        label = { Text("Tên thương hiệu") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = brandOriginInput,
                        onValueChange = { brandOriginInput = it },
                        label = { Text("Xuất xứ") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = brandDescInput,
                        onValueChange = { brandDescInput = it },
                        label = { Text("Mô tả thương hiệu") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (brandNameInput.isNotBlank() && currentBrandToEdit != null) {
                            currentBrandToEdit!!.tenThuongHieu = brandNameInput.trim()
                            currentBrandToEdit!!.quocGia = brandOriginInput.trim()
                            currentBrandToEdit!!.moTaThuongHieu = brandDescInput.trim()
                            reloadKey++

                            val db = FirebaseFirestore.getInstance()
                            db.collection("brands").document(currentBrandToEdit!!.maThuongHieu)
                                .update(
                                    mapOf(
                                        "ten_thuong_hieu" to brandNameInput.trim(),
                                        "quoc_gia" to brandOriginInput.trim(),
                                        "mo_ta_thuong_hieu" to brandDescInput.trim()
                                    )
                                )

                            brandNameInput = ""
                            brandOriginInput = ""
                            brandDescInput = ""
                            showEditDialog = false
                            currentBrandToEdit = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA)
                ) {
                    Text("Cập nhật", color = OnPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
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
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(text = "←", fontSize = 16.sp, color = SecondarySoftText, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text(text = "QUẢN LÝ THƯƠNG HIỆU", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MutedText, maxLines = 1, softWrap = false)
                    Text(text = "Thương hiệu đối tác", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // Add Brand Button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Danh sách thương hiệu (${brandList.size})", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Button(
                    onClick = {
                        brandNameInput = ""
                        brandOriginInput = ""
                        brandDescInput = ""
                        showAddDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(text = "+ Thêm thương hiệu mới", fontSize = 11.sp, color = OnPrimary, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
            }
        }

        // Brand Cards with dynamic product count calculation
        items(brandList, key = { it.maThuongHieu }) { brand ->
            val isActive = brand.status == "Đang hợp tác"

            // Calculate actual product count dynamically from PetShopRepository.products
            val actualCount = PetShopRepository.products.count {
                it.brand.equals(brand.tenThuongHieu, true)
            }.let { if (it > 0) "$it SP" else brand.soLuongSanPham }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, BorderDivider)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(SecondarySoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = brand.logoText.ifBlank { brand.tenThuongHieu.take(2).uppercase() },
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryCTA
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = brand.tenThuongHieu, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isActive) "${brand.quocGia} • Đang hợp tác ($actualCount)" else "${brand.quocGia} • Ngừng sử dụng",
                                fontSize = 11.sp,
                                color = if (isActive) SecondaryText else MutedText,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    HorizontalDivider(color = BorderDivider, thickness = 0.5.dp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Button(
                                onClick = {
                                    currentBrandToEdit = brand
                                    brandNameInput = brand.tenThuongHieu
                                    brandOriginInput = brand.quocGia
                                    brandDescInput = brand.moTaThuongHieu
                                    showEditDialog = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(text = "Sửa", fontSize = 11.sp, color = SecondarySoftText, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            }

                            Button(
                                onClick = {
                                    brand.status = if (isActive) "Ngừng sử dụng" else "Đang hợp tác"
                                    reloadKey++
                                    val db = FirebaseFirestore.getInstance()
                                    db.collection("brands").document(brand.maThuongHieu)
                                        .update("status", brand.status)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = if (isActive) WarningBg else SuccessBg),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (isActive) "Ngừng dùng" else "Kích hoạt",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isActive) WarningText else SuccessText,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
