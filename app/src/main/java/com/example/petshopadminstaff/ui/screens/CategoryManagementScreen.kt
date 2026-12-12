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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.petshopadminstaff.data.CategoryItem
import com.example.petshopadminstaff.data.PetShopRepository
import com.example.petshopadminstaff.ui.theme.*
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun CategoryManagementScreen(onBack: () -> Unit) {
    var showAddDialog by remember { mutableStateOf(false) }
    var categoryNameInput by remember { mutableStateOf("") }
    var reloadKey by remember { mutableStateOf(0) }

    val categoryList = remember(reloadKey, PetShopRepository.categories.size) {
        PetShopRepository.categories
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(text = "Thêm danh mục mới", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = categoryNameInput,
                        onValueChange = { categoryNameInput = it },
                        label = { Text("Tên danh mục (VD: Cát vệ sinh)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (categoryNameInput.isNotBlank()) {
                            val catId = "c_${System.currentTimeMillis()}"
                            val emoji = when {
                                categoryNameInput.contains("chó", true) -> "🐶"
                                categoryNameInput.contains("mèo", true) -> "🐱"
                                categoryNameInput.contains("phụ kiện", true) -> "🎾"
                                categoryNameInput.contains("cát", true) -> "🧹"
                                else -> "📦"
                            }
                            val newCategory = CategoryItem(
                                id = catId,
                                title = categoryNameInput.trim(),
                                iconEmoji = emoji,
                                status = "Đang sử dụng",
                                productCount = 12
                            )
                            PetShopRepository.categories.add(newCategory)

                            // Push to Firebase Firestore matching console schema
                            val catMap = mapOf(
                                "id" to catId,
                                "title" to categoryNameInput.trim(),
                                "iconEmoji" to emoji,
                                "status" to "Đang sử dụng",
                                "productCount" to 12
                            )
                            val db = FirebaseFirestore.getInstance()
                            db.collection("categories").document(catId).set(catMap)

                            categoryNameInput = ""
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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header matching Figma screenshot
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
                    Text(text = "QUẢN LÝ DANH MỤC", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MutedText)
                    Text(text = "Danh mục sản phẩm", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                }
            }
        }

        // Add Category Button matching user request
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Danh sách danh mục (${categoryList.size})", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(text = "+ Thêm danh mục mới", fontSize = 11.sp, color = OnPrimary, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Category Cards matching Figma screenshot
        items(categoryList, key = { it.id }) { category ->
            val isActive = category.status == "Đang sử dụng"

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
                            .background(SecondarySoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = category.iconEmoji, fontSize = 22.sp)
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = category.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isActive) "Đang sử dụng • ${category.productCount} sản phẩm" else "Ngừng sử dụng • ${category.productCount} sản phẩm",
                            fontSize = 12.sp,
                            color = if (isActive) SecondaryText else MutedText
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = { },
                            colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(text = "Sửa", fontSize = 12.sp, color = SecondarySoftText, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                category.status = if (isActive) "Ngừng sử dụng" else "Đang sử dụng"
                                reloadKey++
                                val db = FirebaseFirestore.getInstance()
                                db.collection("categories").document(category.id)
                                    .update("status", category.status)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = if (isActive) WarningBg else SuccessBg),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (isActive) "Ngừng dùng" else "Kích hoạt",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isActive) WarningText else SuccessText
                            )
                        }
                    }
                }
            }
        }
    }
}
