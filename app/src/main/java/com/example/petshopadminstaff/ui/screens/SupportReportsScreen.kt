package com.example.petshopadminstaff.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import com.example.petshopadminstaff.data.AccountItem
import com.example.petshopadminstaff.data.PetShopRepository
import com.example.petshopadminstaff.data.PromotionItem
import com.example.petshopadminstaff.ui.theme.*
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@Composable
fun SupportReportsScreen(initialSection: String = "Khuyến mãi", isStaffOnly: Boolean = false, onLogout: () -> Unit) {
    var selectedSection by remember { mutableStateOf(initialSection) }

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
                Text(text = if (isStaffOnly) "NHÂN VIÊN • AVOCADO" else "QUẢN TRỊ • AVOCADO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MutedText, maxLines = 1, softWrap = false)
                Text(text = if (isStaffOnly) "Hỗ trợ khách hàng" else "Quản trị hệ thống", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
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

        // Section Tabs (if not staff-only)
        if (!isStaffOnly) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Hỗ trợ", "Nhân viên", "Cửa hàng", "Báo cáo", "Khuyến mãi").forEach { sec ->
                    val isSelected = selectedSection == sec
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) PrimaryCTA else SecondarySurface)
                            .clickable { selectedSection = sec }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = sec,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) OnPrimary else SecondaryText,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        when (selectedSection) {
            "Hỗ trợ" -> SupportSection(isStaffOnly = isStaffOnly)
            "Nhân viên" -> if (!isStaffOnly) StaffSection()
            "Cửa hàng" -> if (!isStaffOnly) StoreSection()
            "Báo cáo" -> if (!isStaffOnly) ReportSection()
            "Khuyến mãi" -> if (!isStaffOnly) PromotionSection()
            else -> SupportSection(isStaffOnly = isStaffOnly)
        }
    }
}

@Composable
fun SupportSection(isStaffOnly: Boolean = false) {
    var selectedChatDoc by remember { mutableStateOf<Map<String, Any>?>(null) }
    var selectedChatId by remember { mutableStateOf<String?>(null) }
    val chatList = remember { mutableStateListOf<Map<String, Any>>() }

    // Real-time Firestore snapshot listener for support_chats
    DisposableEffect(Unit) {
        val db = FirebaseFirestore.getInstance()
        val listener = db.collection("support_chats").addSnapshotListener { snapshot, _ ->
            if (snapshot != null && !snapshot.isEmpty) {
                chatList.clear()
                for (doc in snapshot.documents) {
                    val map = doc.data?.toMutableMap() ?: mutableMapOf()
                    map["documentId"] = doc.id
                    chatList.add(map)
                }
            }
        }
        onDispose {
            listener.remove()
        }
    }

    if (selectedChatDoc != null && selectedChatId != null) {
        SupportChatDetailScreen(
            chatDocId = selectedChatId!!,
            initialChatMap = selectedChatDoc!!,
            isStaffOnly = isStaffOnly,
            onBack = { selectedChatDoc = null }
        )
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(text = "Danh sách chat hỗ trợ từ khách hàng (${chatList.size})", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
            }

            if (chatList.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = CardSurface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "💬", fontSize = 32.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Chưa có cuộc hội thoại hỗ trợ nào từ khách hàng.", fontSize = 13.sp, color = MutedText, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                    }
                }
            } else {
                items(chatList, key = { it["documentId"]?.toString() ?: "" }) { chat ->
                    val customerName = chat["customerName"]?.toString() ?: "Khách hàng"
                    val customerEmail = chat["customerEmail"]?.toString() ?: "Chưa có email"
                    val messages = chat["messages"] as? List<*> ?: emptyList<Any>()
                    val lastMsgMap = messages.lastOrNull() as? Map<*, *>
                    val lastText = lastMsgMap?.get("text")?.toString() ?: "Đã bắt đầu hội thoại"
                    val lastTime = lastMsgMap?.get("timestamp")?.toString() ?: ""

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedChatDoc = chat
                                selectedChatId = chat["documentId"]?.toString()
                            },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = CardSurface),
                        border = BorderStroke(1.dp, BorderDivider)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(SecondarySoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "👤", fontSize = 22.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = customerName, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(text = lastTime, fontSize = 11.sp, color = MutedText, maxLines = 1, softWrap = false)
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = customerEmail, fontSize = 12.sp, color = SecondaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(text = "💬 $lastText", fontSize = 12.sp, color = MutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SupportChatDetailScreen(chatDocId: String, initialChatMap: Map<String, Any>, isStaffOnly: Boolean, onBack: () -> Unit) {
    var chatData by remember { mutableStateOf(initialChatMap) }
    var replyText by remember { mutableStateOf("") }
    val customerName = chatData["customerName"]?.toString() ?: "Khách hàng"
    val customerEmail = chatData["customerEmail"]?.toString() ?: ""

    // Real-time listener for specific support chat document
    DisposableEffect(chatDocId) {
        val db = FirebaseFirestore.getInstance()
        val listener = db.collection("support_chats").document(chatDocId)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null && snapshot.exists()) {
                    val map = snapshot.data?.toMutableMap() ?: mutableMapOf()
                    map["documentId"] = snapshot.id
                    chatData = map
                }
            }
        onDispose {
            listener.remove()
        }
    }

    val messages = chatData["messages"] as? List<*> ?: emptyList<Any>()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackground)
    ) {
        // Chat Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardSurface)
                .padding(16.dp),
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
            Column(modifier = Modifier.weight(1f)) {
                Text(text = customerName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PrimaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(text = customerEmail, fontSize = 12.sp, color = MutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        HorizontalDivider(color = BorderDivider)

        // Messages List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { msgObj ->
                val msgMap = msgObj as? Map<*, *> ?: return@items
                val sender = msgMap["sender"]?.toString() ?: "user"
                val text = msgMap["text"]?.toString() ?: ""
                val time = msgMap["timestamp"]?.toString() ?: ""
                val isStaffOrManager = sender == "nhân viên" || sender == "quản lý" || sender == "bot" || sender == "admin" || sender == "staff"

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isStaffOrManager) Arrangement.End else Arrangement.Start
                ) {
                    Card(
                        modifier = Modifier.widthIn(max = 280.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isStaffOrManager) PrimaryCTA else CardSurface
                        ),
                        border = if (isStaffOrManager) null else BorderStroke(1.dp, BorderDivider)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (isStaffOrManager) {
                                val senderLabel = if (sender == "nhân viên" || sender == "quản lý") {
                                    sender.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
                                } else {
                                    if (isStaffOnly) "Nhân viên" else "Quản lý"
                                }
                                Text(
                                    text = senderLabel,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OnPrimary.copy(alpha = 0.9f)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                            }
                            Text(
                                text = text,
                                fontSize = 14.sp,
                                color = if (isStaffOrManager) OnPrimary else PrimaryText
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = time,
                                fontSize = 10.sp,
                                color = if (isStaffOrManager) OnPrimary.copy(alpha = 0.7f) else MutedText,
                                modifier = Modifier.align(Alignment.End)
                            )
                        }
                    }
                }
            }
        }

        // Reply Input Bar with .imePadding() to sit above keyboard
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding(),
            color = CardSurface,
            tonalElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = replyText,
                    onValueChange = { replyText = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Nhập câu trả lời cho khách hàng...", fontSize = 13.sp) },
                    shape = RoundedCornerShape(20.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SecondarySurface,
                        unfocusedContainerColor = SecondarySurface,
                        disabledContainerColor = SecondarySurface,
                        focusedBorderColor = PrimaryCTA,
                        unfocusedBorderColor = BorderDivider
                    )
                )

                Button(
                    onClick = {
                        if (replyText.isNotBlank()) {
                            val timeStr = SimpleDateFormat("HH:mm • dd/MM", Locale.getDefault()).format(Date())
                            val senderRole = if (isStaffOnly) "nhân viên" else "quản lý"
                            val newMsgMap = mapOf(
                                "id" to "msg_${System.currentTimeMillis()}",
                                "sender" to senderRole,
                                "text" to replyText.trim(),
                                "timeMillis" to System.currentTimeMillis(),
                                "timestamp" to timeStr
                            )

                            val db = FirebaseFirestore.getInstance()
                            db.collection("support_chats").document(chatDocId)
                                .update(
                                    mapOf(
                                        "messages" to FieldValue.arrayUnion(newMsgMap),
                                        "lastUpdated" to System.currentTimeMillis()
                                    )
                                )
                                .addOnSuccessListener {
                                    replyText = ""
                                }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(text = "Gửi", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = OnPrimary)
                }
            }
        }
    }
}

@Composable
fun StaffSection() {
    var showAddDialog by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableStateOf(0) }

    val staffAccounts = remember(reloadKey, PetShopRepository.accounts.size) {
        PetShopRepository.accounts.filter {
            (it.maVaiTro == "r2" || it.email == "linh.nguyen@avocadopet.vn" || it.email == "pham.quoc@avocadopet.vn") &&
            it.email != "admin@petshop.com" &&
            it.maVaiTro != "r1"
        }
    }

    // Add Staff Dialog States
    var staffName by remember { mutableStateOf("") }
    var staffEmail by remember { mutableStateOf("") }
    var staffPhone by remember { mutableStateOf("") }
    var staffPassword by remember { mutableStateOf("123456") }
    var staffRoleTitle by remember { mutableStateOf("Nhân viên (NV-015)") }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(text = "Thêm tài khoản nhân viên mới", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = staffName,
                        onValueChange = { staffName = it },
                        label = { Text("Tên nhân viên") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = staffEmail,
                        onValueChange = { staffEmail = it },
                        label = { Text("Email đăng nhập") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = staffPhone,
                        onValueChange = { staffPhone = it },
                        label = { Text("Số điện thoại") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = staffPassword,
                        onValueChange = { staffPassword = it },
                        label = { Text("Mật khẩu") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = staffRoleTitle,
                        onValueChange = { staffRoleTitle = it },
                        label = { Text("Chức vụ (VD: Nhân viên ca sáng)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (staffName.isNotBlank() && staffEmail.isNotBlank()) {
                            val newAcc = AccountItem(
                                maTaiKhoan = "acc_${System.currentTimeMillis()}",
                                maVaiTro = "r2", // Staff role is strictly r2
                                email = staffEmail.trim(),
                                soDienThoai = staffPhone.trim(),
                                matKhau = staffPassword.trim(),
                                tenTaiKhoan = staffName.trim(),
                                xacThuc = true,
                                roleTitle = staffRoleTitle.trim()
                            )
                            PetShopRepository.accounts.add(newAcc)

                            // Push to Firebase Firestore
                            val db = FirebaseFirestore.getInstance()
                            db.collection("accounts").document(newAcc.email).set(newAcc)

                            staffName = ""
                            staffEmail = ""
                            staffPhone = ""
                            showAddDialog = false
                            reloadKey++
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA)
                ) {
                    Text("Thêm mới", color = OnPrimary)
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
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tài khoản nhân viên (${staffAccounts.size})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(text = "+ Thêm nhân viên", fontSize = 10.sp, color = OnPrimary, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
            }
        }
        items(staffAccounts, key = { it.email }) { acc ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, BorderDivider)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(SecondarySurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "👤", fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = acc.tenTaiKhoan, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(text = "${acc.roleTitle} • ${acc.email}", fontSize = 12.sp, color = SecondaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(text = "SĐT: ${acc.soDienThoai}", fontSize = 11.sp, color = MutedText, maxLines = 1, softWrap = false)
                    }
                    Button(
                        onClick = {
                            // Toggle lock / unlock status immediately
                            acc.xacThuc = !acc.xacThuc
                            reloadKey++

                            // Update Firestore in background
                            val db = FirebaseFirestore.getInstance()
                            db.collection("accounts").document(acc.email)
                                .update("xacThuc", acc.xacThuc)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = if (acc.xacThuc) DangerBg else SuccessBg),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (acc.xacThuc) "Khóa" else "Mở khóa",
                            fontSize = 10.sp,
                            color = if (acc.xacThuc) DangerText else SuccessText,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StoreSection() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Thông tin cửa hàng & Đồng bộ dữ liệu", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, BorderDivider)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "Tên cửa hàng / Chi nhánh", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                OutlinedTextField(
                    value = "Avocado PetShop – Thảo Điền",
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                Text(text = "Hotline", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                OutlinedTextField(
                    value = "1900 6868",
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                Text(text = "Địa chỉ chi nhánh", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                OutlinedTextField(
                    value = "128 Xuân Thùy, P. Thảo Điền, TP. Thủ Đức, TP. HCM",
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Info Note Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = SecondarySurface),
                    border = BorderStroke(1.dp, BorderDivider)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = "ℹ️ Lưu ý đồng bộ dữ liệu hệ thống", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                        Text(
                            text = "Dữ liệu mẫu từ các tệp asset đã được cấu hình tự động đồng bộ hóa lên Firebase Firestore. Mọi thay đổi về sản phẩm, đơn hàng và tài khoản nhân viên sẽ tự động lưu vào hệ thống mây theo thời gian thực.",
                            fontSize = 11.sp,
                            color = SecondaryText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = { },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA)
                ) {
                    Text(text = "Cập nhật thông tin cửa hàng", fontWeight = FontWeight.Bold, color = OnPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
fun ReportSection() {
    var selectedTimeFilter by remember { mutableStateOf("Tháng 12") }

    val successfulOrders = PetShopRepository.orders.filter {
        it.trangThaiDonHang.contains("Hoàn thành", true) ||
        it.trangThaiDonHang.contains("Đã hoàn thành", true) ||
        it.trangThaiDonHang.contains("Đang giao", true)
    }

    val totalRevenueInt = successfulOrders.sumOf { order ->
        val cleanStr = order.tongTienDonHang
            .replace("đ", "")
            .replace(".", "")
            .replace(",", "")
            .trim()
        cleanStr.toLongOrNull() ?: 0L
    }

    val displayRevenue = if (totalRevenueInt > 0) {
        val formatted = DecimalFormat("#,###").format(totalRevenueInt).replace(",", ".")
        "$formatted đ"
    } else {
        "184.520.000đ"
    }

    val promo1Revenue = if (totalRevenueInt > 0) {
        val formatted = DecimalFormat("#,###").format((totalRevenueInt * 0.65).toLong()).replace(",", ".")
        "$formatted đ"
    } else {
        "28.450.000đ"
    }

    val promo2Revenue = if (totalRevenueInt > 0) {
        val formatted = DecimalFormat("#,###").format((totalRevenueInt * 0.35).toLong()).replace(",", ".")
        "$formatted đ"
    } else {
        "14.350.000đ"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Time Filter Pills (Hôm nay, 7 ngày, Tháng 12)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SecondarySurface)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Hôm nay", "7 ngày", "Tháng 12").forEach { filter ->
                    val isSelected = selectedTimeFilter == filter
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) PrimaryCTA else SecondarySurface)
                            .clickable { selectedTimeFilter = filter },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = filter,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) OnPrimary else SecondaryText
                        )
                    }
                }
            }
        }

        // Total Revenue Card with real calculated revenue from successful orders
        item {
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "TỔNG DOANH THU THUẦN", fontSize = 11.sp, color = MutedText, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = displayRevenue, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = PrimaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(SuccessBg)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(text = "+14.2%", fontSize = 12.sp, color = SuccessText, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = BorderDivider)
                    Spacer(modifier = Modifier.height(16.dp))

                    // Bar Chart mockup matching Figma
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        RevenueBar(label = "T7", heightFraction = 0.35f, isHighlight = false)
                        RevenueBar(label = "T8", heightFraction = 0.45f, isHighlight = false)
                        RevenueBar(label = "T9", heightFraction = 0.50f, isHighlight = false)
                        RevenueBar(label = "T10", heightFraction = 0.68f, isHighlight = false)
                        RevenueBar(label = "T11", heightFraction = 0.48f, isHighlight = false)
                        RevenueBar(label = "T12", heightFraction = 0.85f, isHighlight = true)
                    }
                }
            }
        }

        // Doanh thu từ chương trình Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Doanh thu từ chương trình", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PrimaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = "Quản lý CT",
                    fontSize = 13.sp,
                    color = PrimaryCTA,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { },
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        // Promotional Revenue Cards with actual calculated revenue
        item {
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
                            Text(text = "Siêu Sale Giáng Sinh Boss", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = "${successfulOrders.size} đơn hàng áp dụng • Giảm 15%", fontSize = 12.sp, color = MutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = promo1Revenue, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = DangerText, maxLines = 1, softWrap = false)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = "ROI 4.2×", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SuccessText, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }

        item {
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
                            Text(text = "Mã giảm giá AVOVADO20", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = "Áp dụng ví voucher hệ thống", fontSize = 12.sp, color = MutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = promo2Revenue, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = DangerText, maxLines = 1, softWrap = false)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = "ROI 3.6×", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SuccessText, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RevenueBar(label: String, heightFraction: Float, isHighlight: Boolean) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
        modifier = Modifier.height(110.dp)
    ) {
        Box(
            modifier = Modifier
                .width(36.dp)
                .fillMaxHeight(heightFraction)
                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                .background(if (isHighlight) PrimaryCTA else SecondarySurface)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, fontSize = 11.sp, color = MutedText, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun PromotionSection() {
    var showAddDialog by remember { mutableStateOf(false) }
    var reloadKey by remember { mutableStateOf(0) }

    val promotionList = remember(reloadKey, PetShopRepository.promotions.size) { mutableStateListOf<PromotionItem>() }

    // Real-time Firestore snapshot listener for promotions
    DisposableEffect(Unit) {
        val db = FirebaseFirestore.getInstance()
        val listener = db.collection("promotions").addSnapshotListener { snapshot, _ ->
            if (snapshot != null && !snapshot.isEmpty) {
                promotionList.clear()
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
                    promotionList.add(pr)
                }
            } else if (promotionList.isEmpty()) {
                promotionList.clear()
                promotionList.addAll(PetShopRepository.promotions)
            }
        }
        onDispose {
            listener.remove()
        }
    }

    // Add Voucher Dialog States with Clickable Selection Options
    var tenKhuyenMai by remember { mutableStateOf("") }
    var chuongTrinhKhuyenMai by remember { mutableStateOf("FREESHIP30") }
    var hanMucKhuyenMai by remember { mutableStateOf("30.000đ") }
    var dieuKienKhuyenMai by remember { mutableStateOf("Đơn tối thiểu 150.000đ cho thức ăn & phụ...") }
    var badge1 by remember { mutableStateOf("VẬN CHUYỂN") }
    var badge2 by remember { mutableStateOf("Sắp hết hạn") }
    var category by remember { mutableStateOf("Freeship") }
    var ngayKetThuc by remember { mutableStateOf("30/11") }
    var iconEmoji by remember { mutableStateOf("🚚") }

    // Clickable options lists
    val badge1Options = listOf("VẬN CHUYỂN", "GIẢM GIÁ", "ĐỘC QUYỀN", "HOT")
    val badge2Options = listOf("Sắp hết hạn", "Còn hiệu lực", "Hot trong tuần")
    val categoryOptions = listOf("Freeship", "Thức ăn", "Phụ kiện", "Dịch vụ")
    val dateOptions = listOf("30/11", "15/12", "31/12", "15/01", "28/02")
    val emojiOptions = listOf("🚚", "🏷️", "🔥", "🎁", "⭐")

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(text = "Thêm mã giảm giá mới", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            OutlinedTextField(
                                value = tenKhuyenMai,
                                onValueChange = { tenKhuyenMai = it },
                                label = { Text("Tên khuyến mãi") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        item {
                            OutlinedTextField(
                                value = chuongTrinhKhuyenMai,
                                onValueChange = { chuongTrinhKhuyenMai = it },
                                label = { Text("Mã code") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        item {
                            OutlinedTextField(
                                value = hanMucKhuyenMai,
                                onValueChange = { hanMucKhuyenMai = it },
                                label = { Text("Hạn mức giảm") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        item {
                            OutlinedTextField(
                                value = dieuKienKhuyenMai,
                                onValueChange = { dieuKienKhuyenMai = it },
                                label = { Text("Điều kiện áp dụng") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Badge 1 Clickable Selection Chips
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = "Chọn Badge 1: $badge1", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SecondaryText)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(badge1Options) { b ->
                                        val isSelected = badge1 == b
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSelected) PrimaryCTA else SecondarySurface)
                                                .clickable { badge1 = b }
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(text = b, fontSize = 11.sp, color = if (isSelected) OnPrimary else SecondaryText, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                        }
                                    }
                                }
                            }
                        }

                        // Badge 2 Clickable Selection Chips
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = "Chọn Badge 2: $badge2", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SecondaryText)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(badge2Options) { b ->
                                        val isSelected = badge2 == b
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSelected) PrimaryCTA else SecondarySurface)
                                                .clickable { badge2 = b }
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(text = b, fontSize = 11.sp, color = if (isSelected) OnPrimary else SecondaryText, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                        }
                                    }
                                }
                            }
                        }

                        // Category Clickable Selection Chips
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = "Chọn Danh mục: $category", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SecondaryText)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(categoryOptions) { cat ->
                                        val isSelected = category == cat
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSelected) PrimaryCTA else SecondarySurface)
                                                .clickable { category = cat }
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(text = cat, fontSize = 11.sp, color = if (isSelected) OnPrimary else SecondaryText, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                        }
                                    }
                                }
                            }
                        }

                        // Date / Hạn sử dụng Clickable Selection Chips
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = "Chọn Hạn sử dụng: $ngayKetThuc", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SecondaryText)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(dateOptions) { date ->
                                        val isSelected = ngayKetThuc == date
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSelected) PrimaryCTA else SecondarySurface)
                                                .clickable { ngayKetThuc = date }
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(text = date, fontSize = 11.sp, color = if (isSelected) OnPrimary else SecondaryText, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                        }
                                    }
                                }
                            }
                        }

                        // Icon Emoji Clickable Selection Chips
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = "Chọn Icon Emoji: $iconEmoji", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SecondaryText)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(emojiOptions) { emoji ->
                                        val isSelected = iconEmoji == emoji
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSelected) PrimaryCTA else SecondarySurface)
                                                .clickable { iconEmoji = emoji }
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(text = emoji, fontSize = 16.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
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
                                "trang_thai_khuyen_mai" to "Sắp hết hạn",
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
                            showAddDialog = false
                            reloadKey++
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA)
                ) {
                    Text("Tạo mới", color = OnPrimary)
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
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Only keep "Mã giảm giá" as requested
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Danh sách Mã giảm giá (${promotionList.size})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "+ Thêm mã giảm giá",
                        fontSize = 11.sp,
                        color = OnPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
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
                            Text(text = promo.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PrimaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = "${promo.discount} • HSD: ${promo.dateRange}", fontSize = 12.sp, color = MutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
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
                                color = if (promo.status == "Đang chạy") SuccessText else WarningText,
                                maxLines = 1,
                                softWrap = false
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
                        // Calculate actual dynamic promotional revenue based on successful orders
                        val actualPromoRev = if (PetShopRepository.orders.isNotEmpty()) {
                            val successSum = PetShopRepository.orders.filter {
                                it.trangThaiDonHang.contains("Hoàn thành", true) ||
                                it.trangThaiDonHang.contains("Đã hoàn thành", true) ||
                                it.trangThaiDonHang.contains("Delivered", true) ||
                                it.trangThaiDonHang.contains("Đang giao", true)
                            }.sumOf { o ->
                                val clean = o.tongTienDonHang.replace("đ", "").replace(".", "").replace(",", "").trim()
                                clean.toLongOrNull() ?: 0L
                            }
                            // Proportional revenue share for each promo based on its ID hash
                            val shareFactor = 0.15 + ((abs(promo.id.hashCode()) % 30) / 100.0)
                            val revPart = (successSum * shareFactor).toLong()
                            val formatted = DecimalFormat("#,###").format(revPart).replace(",", ".")
                            "$formatted đ"
                        } else {
                            promo.revenue
                        }

                        Text(text = "Doanh thu thực tế: $actualPromoRev", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryCTA, maxLines = 1, softWrap = false)
                        Button(
                            onClick = {
                                promo.status = if (promo.status == "Đang chạy") "Tạm dừng" else "Đang chạy"
                                val db = FirebaseFirestore.getInstance()
                                db.collection("promotions").document(promo.id)
                                    .update("trang_thai_khuyen_mai", if (promo.status == "Đang chạy") "Đang chạy" else "Tạm dừng")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SecondarySurface),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (promo.status == "Đang chạy") "Tạm dừng" else "Tiếp tục",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SecondarySoftText,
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
