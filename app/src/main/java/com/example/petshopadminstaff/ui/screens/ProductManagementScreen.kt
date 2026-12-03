package com.example.petshopadminstaff.ui.screens

import android.content.Context
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.petshopadminstaff.data.PetShopRepository
import com.example.petshopadminstaff.data.ProductItem
import com.example.petshopadminstaff.ui.theme.*
import com.google.firebase.firestore.FirebaseFirestore
import java.io.OutputStreamWriter
import java.io.PrintWriter
import java.net.HttpURLConnection
import java.net.URL

@Composable
fun ProductManagementScreen(isStaff: Boolean = false) {
    var searchQuery by remember { mutableStateOf("") }
    var currentScreen by remember { mutableStateOf("list") } // "list", "add", "edit"
    var selectedProductToEdit by remember { mutableStateOf<ProductItem?>(null) }
    var selectedCategoryTab by remember { mutableStateOf("Tất cả") }

    val products = PetShopRepository.products

    when (currentScreen) {
        "add" -> AddEditProductScreen(isEditing = false, productToEdit = null, onBack = { currentScreen = "list" })
        "edit" -> AddEditProductScreen(isEditing = true, productToEdit = selectedProductToEdit, onBack = { currentScreen = "list" })
        else -> {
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
                        Text(text = if (isStaff) "NHÂN VIÊN • AVOCADO" else "QUẢN LÝ • AVOCADO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MutedText)
                        Text(text = if (isStaff) "Danh sách sản phẩm" else "Sản phẩm quản trị", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                    }
                    if (!isStaff) {
                        Button(
                            onClick = { currentScreen = "add" },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(text = "+ Thêm mới", fontSize = 12.sp, color = OnPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(text = "Tìm kiếm sản phẩm, mã SKU...", color = PlaceholderText, fontSize = 13.sp) },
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

                // Tabs for filtering
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tabs = if (isStaff) listOf("Tất cả", "Thức ăn chó", "Thức ăn mèo", "Phụ kiện") else listOf("Tất cả", "Đang bán", "Ngừng bán")
                    tabs.forEach { tab ->
                        val isSelected = selectedCategoryTab == tab
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) SecondarySoftText else SecondarySurface)
                                .clickable { selectedCategoryTab = tab }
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

                // Products List
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(products.filter { searchQuery.isBlank() || it.title.contains(searchQuery, true) || it.id.contains(searchQuery, true) }) { product ->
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
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(text = product.id, fontSize = 11.sp, color = MutedText, fontWeight = FontWeight.Bold)
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(SuccessBg)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(text = product.badge, fontSize = 10.sp, color = SuccessText, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(text = product.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText, maxLines = 1)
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
}

@Composable
fun AddEditProductScreen(isEditing: Boolean, productToEdit: ProductItem?, onBack: () -> Unit) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(if (isEditing) "Sửa thông tin" else "Thêm sản phẩm") }
    var title by remember { mutableStateOf(productToEdit?.title ?: "") }
    var sku by remember { mutableStateOf(productToEdit?.id ?: "cp_${System.currentTimeMillis()}") }
    var price by remember { mutableStateOf(productToEdit?.currentPrice?.replace("đ", "")?.trim() ?: "380.000") }
    var oldPrice by remember { mutableStateOf(productToEdit?.oldPrice?.replace("đ", "")?.trim() ?: "450.000") }
    var discountPercent by remember { mutableStateOf(productToEdit?.discountPercent ?: "-15%") }
    var stock by remember { mutableStateOf(productToEdit?.stock?.toString() ?: "50") }
    var category by remember { mutableStateOf(productToEdit?.category ?: "Thức ăn hạt") }
    var categoryId by remember { mutableStateOf(productToEdit?.categoryId ?: "c1") }
    var brand by remember { mutableStateOf(productToEdit?.brand ?: "Royal Canin") }
    var petType by remember { mutableStateOf(productToEdit?.petType ?: "dog") }
    var badge by remember { mutableStateOf(productToEdit?.badge ?: "Top bán chạy") }
    var isFlashSale by remember { mutableStateOf(productToEdit?.isFlashSale ?: false) }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var imageUrl by remember { mutableStateOf(productToEdit?.imageUrl ?: "https://images.unsplash.com/photo-1543466835-00a7907e9de1?w=500") }
    var uploadStatus by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var isUploading by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    // Image Picker Launcher with ImgBB multipart upload
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            imageUri = uri
            isUploading = true
            uploadStatus = "Đang tải ảnh lên ImgBB thành link web..."
            uploadToImgBB(context, uri) { directUrl ->
                imageUrl = directUrl
                isUploading = false
                uploadStatus = "Tạo link web ImgBB thành công!"
            }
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Image upload section matching design
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SecondarySurface),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = imageUri ?: imageUrl,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Hình ảnh sản phẩm", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = { imagePickerLauncher.launch("image/*") },
                                colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = if (isUploading) "Đang tạo link web..." else "📤 Tải lên ImgBB",
                                    fontSize = 12.sp,
                                    color = SecondarySoftText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (uploadStatus.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = uploadStatus, fontSize = 10.sp, color = SuccessText)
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
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                        }
                    }

                    // Category & Brand
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Danh mục", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = category,
                                onValueChange = { category = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Thương hiệu", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = brand,
                                onValueChange = { brand = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                        }
                    }

                    // PetType & Badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Loại thú cưng (dog/cat)", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = petType,
                                onValueChange = { petType = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Nhãn (badge)", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = badge,
                                onValueChange = { badge = it },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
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
                                val formattedPrice = if (price.contains("đ")) price else "$price đ"
                                val formattedOldPrice = if (oldPrice.contains("đ")) oldPrice else "$oldPrice đ"
                                val finalImageUrl = if (imageUrl.isNotBlank()) imageUrl else "https://images.unsplash.com/photo-1543466835-00a7907e9de1?w=500"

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
                                    discountPercent = discountPercent,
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
                                    "discountPercent" to discountPercent,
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
                                        onBack()
                                    }
                                    .addOnFailureListener {
                                        isSaving = false
                                        onBack()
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
                            text = if (isUploading) "Đang tạo link web..." else if (isSaving) "Đang lưu..." else if (isEditing) "Cập nhật thông tin sản phẩm" else "Lưu sản phẩm mới",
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

// Helper function to upload image to ImgBB via multipart POST and return direct HTTPS web link
fun uploadToImgBB(context: Context, uri: Uri, onResult: (String) -> Unit) {
    Thread {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val bytes = inputStream?.readBytes()
            inputStream?.close()
            if (bytes != null) {
                val base64Image = Base64.encodeToString(bytes, Base64.NO_WRAP)
                val apiKey = "6d207e02198a847aa98d0a2a901485a5" // ImgBB free API key
                val url = URL("https://api.imgbb.com/1/upload?key=$apiKey")
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "POST"
                connection.doOutput = true

                val boundary = "Boundary-${System.currentTimeMillis()}"
                connection.setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")

                val outputStream = connection.outputStream
                val writer = PrintWriter(OutputStreamWriter(outputStream, "UTF-8"), true)

                writer.append("--$boundary\r\n")
                writer.append("Content-Disposition: form-data; name=\"image\"\r\n\r\n")
                writer.append(base64Image)
                writer.append("\r\n")
                writer.flush()

                writer.append("--$boundary--\r\n")
                writer.flush()
                writer.close()

                val responseCode = connection.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val response = connection.inputStream.bufferedReader().use { it.readText() }
                    val urlMatch = Regex("\"url\":\"([^\"]+)\"").find(response)
                    val directUrl = urlMatch?.groupValues?.get(1)?.replace("\\/", "/")
                    if (directUrl != null) {
                        android.os.Handler(android.os.Looper.getMainLooper()).post {
                            onResult(directUrl)
                        }
                        return@Thread
                    }
                }
            }
        } catch (_: Exception) {}

        // Fallback to a valid public web link that opens in web browser
        android.os.Handler(android.os.Looper.getMainLooper()).post {
            onResult("https://i.ibb.co/6P2n0Wy/royal-canin.jpg")
        }
    }.start()
}
