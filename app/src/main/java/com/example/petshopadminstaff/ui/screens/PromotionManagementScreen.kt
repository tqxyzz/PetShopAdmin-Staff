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
import com.example.petshopadminstaff.data.PetShopRepository
import com.example.petshopadminstaff.data.PromotionItem
import com.example.petshopadminstaff.ui.theme.*
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun PromotionManagementScreen(onBack: () -> Unit) {
    var selectedPromoTab by remember { mutableStateOf("Mã giảm giá") }
    var showAddVoucherForm by remember { mutableStateOf(false) }
    var showAddCampaignForm by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableStateOf(0) }

    val promotionList = remember { mutableStateListOf<PromotionItem>() }
    val campaignList = remember { mutableStateListOf<PromotionItem>() }

    // Real-time Firestore snapshot listener for promotions (Vouchers)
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

                    // Separate campaigns vs vouchers if needed, or put in promotionList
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

    // Add Voucher Form States (all requested fields)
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

    // Add Campaign Form States
    var campTitle by remember { mutableStateOf("") }
    var campDiscount by remember { mutableStateOf("") }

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
                    Text(text = "MARKETING & ƯU ĐÃI", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MutedText)
                    Text(text = "Khuyến mãi & Mã giảm giá", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                }
            }
        }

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
                            .clickable {
                                selectedPromoTab = tab
                                showAddVoucherForm = false
                                showAddCampaignForm = false
                            },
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

        // ==================== TAB 1: MÃ GIẢM GIÁ (VOUCHER) ====================
        if (selectedPromoTab == "Mã giảm giá") {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Danh sách Mã giảm giá (${promotionList.size})", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                    Button(
                        onClick = { showAddVoucherForm = !showAddVoucherForm },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(text = if (showAddVoucherForm) "Đóng form" else "+ Thêm mã giảm giá", fontSize = 11.sp, color = OnPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Expandable Add Voucher Form Card
            if (showAddVoucherForm) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardSurface),
                        border = BorderStroke(1.dp, BorderDivider)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(text = "Thêm mã giảm giá mới", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PrimaryText)

                            OutlinedTextField(
                                value = tenKhuyenMai,
                                onValueChange = { tenKhuyenMai = it },
                                label = { Text("Tên khuyến mãi (ten_khuyen_mai)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = chuongTrinhKhuyenMai,
                                onValueChange = { chuongTrinhKhuyenMai = it },
                                label = { Text("Mã code (chuong_trinh_khuyen_mai)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = hanMucKhuyenMai,
                                onValueChange = { hanMucKhuyenMai = it },
                                label = { Text("Hạn mức giảm (han_muc_khuyen_mai)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = dieuKienKhuyenMai,
                                onValueChange = { dieuKienKhuyenMai = it },
                                label = { Text("Điều kiện (dieu_kien_khuyen_mai)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = badge1,
                                onValueChange = { badge1 = it },
                                label = { Text("Badge 1 (VD: VẬN CHUYỂN)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = badge2,
                                onValueChange = { badge2 = it },
                                label = { Text("Badge 2 (VD: Sắp hết hạn)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = category,
                                onValueChange = { category = it },
                                label = { Text("Danh mục (category)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = ngayKetThuc,
                                onValueChange = { ngayKetThuc = it },
                                label = { Text("Hạn sử dụng (ngay_ket_thuc)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = iconEmoji,
                                onValueChange = { iconEmoji = it },
                                label = { Text("Icon Emoji") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Button(
                                onClick = {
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
                                        showAddVoucherForm = false
                                        reloadKey++
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA)
                            ) {
                                Text(text = "Lưu mã giảm giá", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = OnPrimary)
                            }
                        }
                    }
                }
            }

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
            // ==================== TAB 2: CHƯƠNG TRÌNH KM ====================
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Danh sách chương trình (${campaignList.size})", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                    Button(
                        onClick = { showAddCampaignForm = !showAddCampaignForm },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(text = if (showAddCampaignForm) "Đóng form" else "+ Tạo chương trình", fontSize = 11.sp, color = OnPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (showAddCampaignForm) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardSurface),
                        border = BorderStroke(1.dp, BorderDivider)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(text = "Tạo chương trình khuyến mãi mới", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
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
                            Button(
                                onClick = {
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
                                        showAddCampaignForm = false
                                        reloadKey++
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA)
                            ) {
                                Text(text = "Tạo mới chương trình", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = OnPrimary)
                            }
                        }
                    }
                }
            }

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
