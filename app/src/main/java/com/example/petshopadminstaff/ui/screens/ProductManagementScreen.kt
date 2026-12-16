package com.example.petshopadminstaff.ui.screens

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.petshopadminstaff.data.PetShopRepository
import com.example.petshopadminstaff.data.ProductItem
import com.example.petshopadminstaff.data.remote.CloudinaryRepository
import com.example.petshopadminstaff.ui.theme.*
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

@Composable
fun ProductManagementScreen(isStaff: Boolean = false, onLogout: () -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    var currentScreen by remember { mutableStateOf("list") } // "list", "add", "edit"
    var selectedProductToEdit by remember { mutableStateOf<ProductItem?>(null) }
    var reloadKey by remember { mutableStateOf(0) }

    // Filter criteria states
    var selectedCategory by remember { mutableStateOf("Tất cả") }
    var selectedBrand by remember { mutableStateOf("Tất cả") }
    var selectedPetType by remember { mutableStateOf("Tất cả") }

    val products = remember(reloadKey, PetShopRepository.products.size) { PetShopRepository.products }
    val categories = listOf("Tất cả") + PetShopRepository.categories.map { it.title }
    val brands = listOf("Tất cả", "ROYAL CANIN", "WHISKAS", "SMARTHEART", "ORGO", "AVOCADO CRAFT")
    val petTypes = listOf("Tất cả", "dog", "cat")

    val filteredProducts = products.filter { product ->
        val matchesSearch = searchQuery.isBlank() || product.title.contains(searchQuery, true) || product.id.contains(searchQuery, true) || product.brand.contains(searchQuery, true)
        val matchesCategory = selectedCategory == "Tất cả" || product.category.contains(selectedCategory, true)
        val matchesBrand = selectedBrand == "Tất cả" || product.brand.equals(selectedBrand, true)
        val matchesPetType = selectedPetType == "Tất cả" || product.petType.equals(selectedPetType, true)
        matchesSearch && matchesCategory && matchesBrand && matchesPetType
    }

    when (currentScreen) {
        "add" -> AddEditProductScreen(isEditing = false, productToEdit = null, onBack = { currentScreen = "list" })
        "edit" -> AddEditProductScreen(isEditing = true, productToEdit = selectedProductToEdit, onBack = { currentScreen = "list" })
        else -> {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(GlobalBackground)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = if (isStaff) "NHÂN VIÊN • AVOCADO" else "QUẢN LÝ • AVOCADO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MutedText)
                            Text(text = if (isStaff) "Danh sách sản phẩm" else "Sản phẩm quản trị", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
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

                // Search Bar
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(text = "Tìm kiếm sản phẩm, mã SKU, thương hiệu...", color = PlaceholderText, fontSize = 13.sp) },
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
                }

                // Filter Section: Category Filter
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = "📂 Danh mục:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SecondaryText)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(categories) { cat ->
                                val isSelected = selectedCategory == cat
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) PrimaryCTA else SecondarySurface)
                                        .clickable { selectedCategory = cat }
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = cat,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) OnPrimary else SecondaryText
                                    )
                                }
                            }
                        }
                    }
                }

                // Filter Section: Brand Filter
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = "🏷️ Thương hiệu:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SecondaryText)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(brands) { brand ->
                                val isSelected = selectedBrand == brand
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) SecondarySoftText else SecondarySurface)
                                        .clickable { selectedBrand = brand }
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = brand,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) OnPrimary else SecondaryText
                                    )
                                }
                            }
                        }
                    }
                }

                // Filter Section: Pet Type Filter
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🐾 Thú cưng:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SecondaryText)
                        petTypes.forEach { type ->
                            val isSelected = selectedPetType == type
                            val label = when (type) {
                                "dog" -> "🐶 Chó"
                                "cat" -> "🐱 Mèo"
                                else -> "Tất cả"
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) PrimaryCTA else SecondarySurface)
                                    .clickable { selectedPetType = type }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) OnPrimary else SecondaryText
                                )
                            }
                        }
                    }
                }

                // Products Count Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Hiển thị ${filteredProducts.size} sản phẩm",
                            fontSize = 12.sp,
                            color = MutedText,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (!isStaff) {
                            Button(
                                onClick = { currentScreen = "add" },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                            ) {
                                Text(text = "+ Thêm mới", fontSize = 11.sp, color = OnPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Products List Items
                items(filteredProducts, key = { it.id }) { product ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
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
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(SecondarySurface),
                                contentAlignment = Alignment.Center
                            ) {
                                if (product.imageUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = product.imageUrl,
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Text(text = "📦", fontSize = 24.sp)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Mã SKU: ${product.id}",
                                        fontSize = 11.sp,
                                        color = PrimaryCTA,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(SuccessBg)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = product.badge,
                                            fontSize = 10.sp,
                                            color = SuccessText,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = product.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(text = "Thương hiệu: ${product.brand} • Tồn kho: ${product.stock}", fontSize = 11.sp, color = SecondaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = product.currentPrice, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = DangerText)

                                if (!isStaff) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                selectedProductToEdit = product
                                                currentScreen = "edit"
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                        ) {
                                            Text(text = "Sửa", fontSize = 11.sp, color = SecondarySoftText)
                                        }
                                        Button(
                                            onClick = {
                                                PetShopRepository.products.remove(product)
                                                reloadKey++
                                                FirebaseFirestore.getInstance().collection("products").document(product.id).delete()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = DangerBg),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                        ) {
                                            Text(text = "Xóa", fontSize = 11.sp, color = DangerText)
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
fun AddEditProductScreen(isEditing: Boolean, productToEdit: ProductItem?, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cloudinaryRepository = remember { CloudinaryRepository() }

    var selectedTab by remember { mutableStateOf(if (isEditing) "Sửa thông tin" else "Thêm sản phẩm") }
    
    // When adding new product, fields are empty by default. When editing, prefill with existing values.
    var title by remember { mutableStateOf(productToEdit?.title ?: "") }
    var sku by remember { mutableStateOf(productToEdit?.id ?: "cp_${System.currentTimeMillis()}") }
    var price by remember { mutableStateOf(productToEdit?.currentPrice?.replace("đ", "")?.trim() ?: "") }
    var oldPrice by remember { mutableStateOf(productToEdit?.oldPrice?.replace("đ", "")?.trim() ?: "") }
    var discountPercent by remember { mutableStateOf(productToEdit?.discountPercent ?: "") }
    var stock by remember { mutableStateOf(productToEdit?.stock?.toString() ?: "50") }
    
    // Selectable options
    val categoryList = listOf("Thức ăn hạt", "Pate & Ướt", "Bánh & Snack", "Phụ kiện chơi", "Cát vệ sinh", "Chuồng đệm")
    val brandList = listOf("ROYAL CANIN", "WHISKAS", "SMARTHEART", "ORGO", "AVOCADO CRAFT")
    val badgeList = listOf("Top bán chạy", "Chính hãng", "Bán chạy", "Giảm giá", "Mới")
    val petTypeList = listOf("dog", "cat")

    var category by remember { mutableStateOf(productToEdit?.category ?: categoryList[0]) }
    var categoryId by remember { mutableStateOf(productToEdit?.categoryId ?: "c1") }
    var brand by remember { mutableStateOf(productToEdit?.brand ?: brandList[0]) }
    var petType by remember { mutableStateOf(productToEdit?.petType ?: "dog") }
    var badge by remember { mutableStateOf(productToEdit?.badge ?: badgeList[0]) }
    var isFlashSale by remember { mutableStateOf(productToEdit?.isFlashSale ?: false) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var imageUrl by remember { mutableStateOf(productToEdit?.imageUrl ?: "") }
    var isUploading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    // Image Picker using PickVisualMedia
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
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
                Text(
                    text = if (isEditing) "Sửa thông tin sản phẩm" else "Thêm sản phẩm mới",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )
            }
        }

        // Top Switch Tabs
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SecondarySurface)
                    .padding(4.dp)
            ) {
                listOf("Thêm sản phẩm", "Sửa thông tin").forEach { tab ->
                    val isSelected = selectedTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) PrimaryCTA else SecondarySurface)
                            .clickable { selectedTab = tab },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) OnPrimary else SecondaryText
                        )
                    }
                }
            }
        }

        // Form Card matching products.json schema
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, BorderDivider)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Image preview & Select button section (Auto-upload on save)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SecondarySurface),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedImageUri != null || imageUrl.isNotBlank()) {
                                AsyncImage(
                                    model = selectedImageUri ?: imageUrl,
                                    contentDescription = "Ảnh sản phẩm",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Text(text = "📷", fontSize = 28.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Hình ảnh sản phẩm", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = {
                                    imagePicker.launch(
                                        androidx.activity.result.PickVisualMediaRequest(
                                            ActivityResultContracts.PickVisualMedia.ImageOnly
                                        )
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(text = "Chọn ảnh từ điện thoại", fontSize = 12.sp, color = SecondarySoftText, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Tên sản phẩm
                    Column {
                        Text(text = "Tên sản phẩm", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("VD: Hạt Royal Canin Poodle Adult 1.5kg") },
                            shape = RoundedCornerShape(10.dp),
                            singleLine = true
                        )
                    }

                    // SKU & Price
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Mã SKU (id)", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = sku,
                                onValueChange = { sku = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Giá bán (đ)", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = price,
                                onValueChange = { price = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("380.000") },
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                        }
                    }

                    // Old Price & Discount
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Giá gốc (oldPrice)", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = oldPrice,
                                onValueChange = { oldPrice = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("450.000") },
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Giảm giá (%)", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = discountPercent,
                                onValueChange = { discountPercent = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("-15%") },
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                        }
                    }

                    // Category Selection Chips (No typing needed)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(text = "📂 Chọn danh mục", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(categoryList) { cat ->
                                val isSelected = category == cat
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) PrimaryCTA else SecondarySurface)
                                        .clickable {
                                            category = cat
                                            categoryId = when (cat) {
                                                "Thức ăn hạt" -> "c1"
                                                "Pate & Ướt" -> "c2"
                                                "Bánh & Snack" -> "c3"
                                                "Phụ kiện chơi" -> "c4"
                                                "Cát vệ sinh" -> "c5"
                                                else -> "c6"
                                            }
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = cat,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) OnPrimary else SecondaryText
                                    )
                                }
                            }
                        }
                    }

                    // Brand Selection Chips
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(text = "🏷️ Chọn thương hiệu", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(brandList) { b ->
                                val isSelected = brand == b
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) SecondarySoftText else SecondarySurface)
                                        .clickable { brand = b }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = b,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) OnPrimary else SecondaryText
                                    )
                                }
                            }
                        }
                    }

                    // Badge & PetType Selection Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(text = "🏷️ Chọn nhãn (badge)", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                items(badgeList) { bg ->
                                    val isSelected = badge == bg
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isSelected) SuccessBg else SecondarySurface)
                                            .clickable { badge = bg }
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = bg,
                                            fontSize = 10.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) SuccessText else SecondaryText
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // PetType Selection
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(text = "🐾 Loại thú cưng", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            petTypeList.forEach { pt ->
                                val isSelected = petType == pt
                                val label = if (pt == "dog") "🐶 Chó (dog)" else "🐱 Mèo (cat)"
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) PrimaryCTA else SecondarySurface)
                                        .clickable { petType = pt }
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) OnPrimary else SecondaryText
                                    )
                                }
                            }
                        }
                    }

                    // Stock & FlashSale
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Số lượng tồn kho", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = stock,
                                onValueChange = { stock = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Flash Sale?", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = isFlashSale,
                                    onCheckedChange = { isFlashSale = it }
                                )
                                Text(text = if (isFlashSale) "Có" else "Không", fontSize = 13.sp, color = PrimaryText)
                            }
                        }
                    }

                    if (errorMessage.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = errorMessage, fontSize = 12.sp, color = DangerText)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Save Button
                    Button(
                        onClick = {
                            if (title.isNotBlank() && sku.isNotBlank()) {
                                isSaving = true
                                errorMessage = ""

                                scope.launch {
                                    try {
                                        // 1. If a new image was picked, upload to Cloudinary automatically first
                                        var finalImageUrl = imageUrl
                                        if (selectedImageUri != null) {
                                            isUploading = true
                                            finalImageUrl = cloudinaryRepository.uploadImage(context, selectedImageUri!!)
                                            isUploading = false
                                        }
                                        if (finalImageUrl.isBlank()) {
                                            finalImageUrl = "https://images.unsplash.com/photo-1543466835-00a7907e9de1?w=500"
                                        }

                                        val formattedPrice = if (price.contains("đ")) price else if (price.isNotBlank()) "$price đ" else "350.000đ"
                                        val formattedOldPrice = if (oldPrice.contains("đ")) oldPrice else if (oldPrice.isNotBlank()) "$oldPrice đ" else "420.000đ"
                                        val finalDiscount = if (discountPercent.isNotBlank()) discountPercent else "-15%"

                                        val newProduct = ProductItem(
                                            id = sku,
                                            brand = brand.uppercase(),
                                            title = title,
                                            badge = badge,
                                            badgeColor = "green",
                                            rating = 4.9,
                                            soldCount = "100+",
                                            currentPrice = formattedPrice,
                                            oldPrice = formattedOldPrice,
                                            discountPercent = finalDiscount,
                                            petType = petType,
                                            imageUrl = finalImageUrl,
                                            category = category,
                                            categoryId = categoryId,
                                            isFlashSale = isFlashSale,
                                            stock = stock.toIntOrNull() ?: 50
                                        )

                                        // Update local repository immediately
                                        val existingIndex = PetShopRepository.products.indexOfFirst { it.id == sku }
                                        if (existingIndex >= 0) {
                                          PetShopRepository.products[existingIndex] = newProduct
                                        } else {
                                            PetShopRepository.products.add(newProduct)
                                        }

                                        // Push to Firebase Firestore
                                        val db = FirebaseFirestore.getInstance()
                                        val productMap = mapOf(
                                            "id" to sku,
                                            "brand" to brand.uppercase(),
                                            "title" to title,
                                            "badge" to badge,
                                            "badgeColor" to "green",
                                            "rating" to 4.9,
                                            "soldCount" to "100+",
                                            "currentPrice" to formattedPrice,
                                            "oldPrice" to formattedOldPrice,
                                            "discountPercent" to finalDiscount,
                                            "petType" to petType,
                                            "imageUrl" to finalImageUrl,
                                            "category" to category,
                                            "categoryId" to categoryId,
                                            "isFlashSale" to isFlashSale,
                                            "stock" to (stock.toIntOrNull() ?: 50)
                                        )

                                        db.collection("products").document(sku).set(productMap)
                                            .addOnSuccessListener {
                                                isSaving = false
                                                Toast.makeText(context, "Lưu sản phẩm thành công!", Toast.LENGTH_SHORT).show()
                                                onBack()
                                            }
                                            .addOnFailureListener { e ->
                                                isSaving = false
                                                errorMessage = "Lỗi Firestore: ${e.message}"
                                            }

                                    } catch (e: Exception) {
                                        isUploading = false
                                        isSaving = false
                                        errorMessage = "Lỗi upload ảnh Cloudinary: ${e.message}"
                                    }
                                }

                            } else {
                                errorMessage = "Vui lòng nhập Tên sản phẩm và Mã SKU."
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA),
                        enabled = !isSaving && !isUploading
                    ) {
                        Text(
                            text = if (isUploading) "Đang upload ảnh lên Cloudinary..." else if (isSaving) "Đang lưu sản phẩm..." else if (isEditing) "Cập nhật thông tin sản phẩm" else "Lưu sản phẩm mới",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnPrimary
                        )
                    }
                }
            }
        }
    }
}
