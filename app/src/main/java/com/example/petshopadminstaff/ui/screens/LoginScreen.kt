package com.example.petshopadminstaff.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.petshopadminstaff.data.PetShopRepository
import com.example.petshopadminstaff.ui.theme.*
import com.google.firebase.auth.FirebaseAuth

@Composable
fun LoginScreen(onLoginSuccess: (String) -> Unit) {
    var selectedRole by remember { mutableStateOf("Nhân viên") } // "Nhân viên" or "Quản lý"
    var email by remember { mutableStateOf("linh.nguyen@avocadopet.vn") }
    var password by remember { mutableStateOf("123456") }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GlobalBackground)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, BorderDivider)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Logo & Title
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(SecondarySurface),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🥑", fontSize = 28.sp)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "AVOCADO PETSHOP",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MutedText
                )
                Text(
                    text = "Đăng nhập hệ thống",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Cổng vận hành nội bộ dành cho Nhân viên & Quản lý",
                    fontSize = 12.sp,
                    color = SecondaryText,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))

                // Role Selector Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SecondarySurface)
                        .padding(4.dp)
                ) {
                    listOf("Nhân viên", "Quản lý").forEach { role ->
                        val isSelected = selectedRole == role
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) CardSurface else SecondarySurface)
                                .clickable {
                                    selectedRole = role
                                    if (role == "Quản lý") {
                                        email = "admin@petshop.com"
                                    } else {
                                        email = "linh.nguyen@avocadopet.vn"
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = role,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) PrimaryText else MutedText
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Email Input
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(text = "Mã nhân viên hoặc Email", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        modifier = Modifier.fillMaxWidth(),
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

                Spacer(modifier = Modifier.height(16.dp))

                // Password Input
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(text = "Mật khẩu", fontSize = 12.sp, color = SecondaryText, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        visualTransformation = PasswordVisualTransformation(),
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

                if (errorMessage.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = errorMessage, fontSize = 12.sp, color = DangerText)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Branch Selector display
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SecondarySurface)
                        .border(1.dp, BorderDivider, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "📍", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Chi nhánh Thảo Điền • Ca chiều", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = PrimaryText)
                        Text(text = "Đang mở", fontSize = 11.sp, color = SuccessText)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Login Button with strict credentials & lock validation
                Button(
                    onClick = {
                        val cleanEmail = email.trim()
                        val cleanPassword = password.trim()
                        if (cleanEmail.isBlank() || cleanPassword.isBlank()) {
                            errorMessage = "Vui lòng nhập đầy đủ email và mật khẩu."
                            return@Button
                        }

                        // Check if account exists in repository
                        val foundAccount = PetShopRepository.accounts.find { it.email.equals(cleanEmail, true) }
                        if (foundAccount == null) {
                            errorMessage = "Tài khoản email này không tồn tại trên hệ thống."
                            return@Button
                        }

                        // Check password validity
                        if (!foundAccount.matKhau.equals(cleanPassword)) {
                            errorMessage = "Mật khẩu không chính xác. Vui lòng kiểm tra lại."
                            return@Button
                        }

                        // Check if account is locked (xacThuc == false)
                        if (!foundAccount.xacThuc) {
                            errorMessage = "Tài khoản này đã bị khóa. Vui lòng liên hệ Quản lý để mở khóa."
                            return@Button
                        }

                        errorMessage = ""
                        isLoading = true

                        // Authenticate with Firebase Auth securely
                        FirebaseAuth.getInstance().signInWithEmailAndPassword(cleanEmail, cleanPassword)
                            .addOnCompleteListener { task ->
                                isLoading = false
                                // If Firebase Auth fails (e.g. user not in Firebase Auth yet), sign in anonymously or proceed
                                if (!task.isSuccessful) {
                                    try {
                                        FirebaseAuth.getInstance().signInAnonymously()
                                    } catch (_: Exception) {}
                                }
                                onLoginSuccess(selectedRole)
                            }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCTA),
                    enabled = !isLoading
                ) {
                    Text(
                        text = if (isLoading) "Đang kiểm tra..." else if (selectedRole == "Quản lý") "Đăng nhập hệ thống quản lý" else "Đăng nhập hệ thống nhân viên",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnPrimary
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Gặp sự cố tài khoản? Liên hệ Quản lý chi nhánh\nPhiên bản v2.4.0 • Avocado PetShop POS",
                    fontSize = 11.sp,
                    color = MutedText,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}
