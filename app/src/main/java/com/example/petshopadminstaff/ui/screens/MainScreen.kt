package com.example.petshopadminstaff.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.petshopadminstaff.ui.theme.*

@Composable
fun MainScreen(role: String) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val isManager = role == "Quản lý"

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = CardSurface,
                tonalElevation = 8.dp
            ) {
                if (!isManager) {
                    // Staff Navigation: Tổng quan, Đơn hàng, Sản phẩm, Hỗ trợ
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Text(text = "🏠", fontSize = 20.sp) },
                        label = { Text(text = "Tổng quan", fontSize = 11.sp) },
                        colors = navBarItemColors()
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Text(text = "📦", fontSize = 20.sp) },
                        label = { Text(text = "Đơn hàng", fontSize = 11.sp) },
                        colors = navBarItemColors()
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Text(text = "🏷️", fontSize = 20.sp) },
                        label = { Text(text = "Sản phẩm", fontSize = 11.sp) },
                        colors = navBarItemColors()
                    )
                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = { Text(text = "💬", fontSize = 20.sp) },
                        label = { Text(text = "Hỗ trợ", fontSize = 11.sp) },
                        colors = navBarItemColors()
                    )
                } else {
                    // Manager Navigation: Tổng quan, Sản phẩm, Đơn hàng, Quản trị / Báo cáo
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Text(text = "📊", fontSize = 20.sp) },
                        label = { Text(text = "Tổng quan", fontSize = 11.sp) },
                        colors = navBarItemColors()
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Text(text = "🏷️", fontSize = 20.sp) },
                        label = { Text(text = "Sản phẩm", fontSize = 11.sp) },
                        colors = navBarItemColors()
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Text(text = "📦", fontSize = 20.sp) },
                        label = { Text(text = "Đơn hàng", fontSize = 11.sp) },
                        colors = navBarItemColors()
                    )
                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = { Text(text = "⚙️", fontSize = 20.sp) },
                        label = { Text(text = "Quản trị", fontSize = 11.sp) },
                        colors = navBarItemColors()
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(GlobalBackground)
        ) {
            if (!isManager) {
                // Staff Screens
                when (selectedTab) {
                    0 -> DashboardScreen(
                        role = role,
                        onNavigateToOrders = { selectedTab = 1 },
                        onNavigateToProducts = { selectedTab = 2 }
                    )
                    1 -> OrderManagementScreen()
                    2 -> ProductManagementScreen(isStaff = true)
                    3 -> SupportReportsScreen(initialSection = "Hỗ trợ", isStaffOnly = true)
                }
            } else {
                // Manager Screens
                when (selectedTab) {
                    0 -> DashboardScreen(
                        role = role,
                        onNavigateToOrders = { selectedTab = 2 },
                        onNavigateToProducts = { selectedTab = 1 }
                    )
                    1 -> ProductManagementScreen(isStaff = false)
                    2 -> OrderManagementScreen()
                    3 -> SupportReportsScreen(initialSection = "Báo cáo", isStaffOnly = false)
                }
            }
        }
    }
}

@Composable
fun navBarItemColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = PrimaryCTA,
    selectedTextColor = PrimaryCTA,
    unselectedIconColor = MutedText,
    unselectedTextColor = MutedText,
    indicatorColor = SecondarySurface
)
