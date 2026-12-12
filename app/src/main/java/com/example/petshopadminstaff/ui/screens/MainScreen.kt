package com.example.petshopadminstaff.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.petshopadminstaff.data.OrderItem
import com.example.petshopadminstaff.ui.theme.*

@Composable
fun MainScreen(role: String, onLogout: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var initialOrderToDetail by remember { mutableStateOf<OrderItem?>(null) }
    var showBrandScreen by remember { mutableStateOf(false) }
    var showCategoryScreen by remember { mutableStateOf(false) }
    var showPromotionScreen by remember { mutableStateOf(false) }
    val isManager = role == "Quản lý"

    // Staff indices: 0 = Tổng quan, 1 = Đơn hàng, 2 = Sản phẩm, 3 = Hỗ trợ
    // Manager indices: 0 = Tổng quan, 1 = Sản phẩm, 2 = Đơn hàng, 3 = Quản trị
    val ordersTabIndex = if (isManager) 2 else 1
    val productsTabIndex = if (isManager) 1 else 2

    Scaffold(
        bottomBar = {
            if (!showBrandScreen && !showCategoryScreen && !showPromotionScreen) {
                NavigationBar(
                    containerColor = CardSurface,
                    tonalElevation = 8.dp
                ) {
                    if (!isManager) {
                        // Staff Navigation
                        NavigationBarItem(
                            selected = selectedTab == 0,
                            onClick = {
                                selectedTab = 0
                                initialOrderToDetail = null
                            },
                            icon = { Text(text = "🏠", fontSize = 20.sp) },
                            label = { Text(text = "Tổng quan", fontSize = 11.sp) },
                            colors = navBarItemColors()
                        )
                        NavigationBarItem(
                            selected = selectedTab == 1,
                            onClick = {
                                selectedTab = 1
                                initialOrderToDetail = null
                            },
                            icon = { Text(text = "📦", fontSize = 20.sp) },
                            label = { Text(text = "Đơn hàng", fontSize = 11.sp) },
                            colors = navBarItemColors()
                        )
                        NavigationBarItem(
                            selected = selectedTab == 2,
                            onClick = {
                                selectedTab = 2
                                initialOrderToDetail = null
                            },
                            icon = { Text(text = "🏷️", fontSize = 20.sp) },
                            label = { Text(text = "Sản phẩm", fontSize = 11.sp) },
                            colors = navBarItemColors()
                        )
                        NavigationBarItem(
                            selected = selectedTab == 3,
                            onClick = {
                                selectedTab = 3
                                initialOrderToDetail = null
                            },
                            icon = { Text(text = "💬", fontSize = 20.sp) },
                            label = { Text(text = "Hỗ trợ", fontSize = 11.sp) },
                            colors = navBarItemColors()
                        )
                    } else {
                        // Manager Navigation
                        NavigationBarItem(
                            selected = selectedTab == 0 && !showBrandScreen && !showCategoryScreen && !showPromotionScreen,
                            onClick = {
                                selectedTab = 0
                                initialOrderToDetail = null
                                showBrandScreen = false
                                showCategoryScreen = false
                                showPromotionScreen = false
                            },
                            icon = { Text(text = "📊", fontSize = 20.sp) },
                            label = { Text(text = "Tổng quan", fontSize = 11.sp) },
                            colors = navBarItemColors()
                        )
                        NavigationBarItem(
                            selected = selectedTab == 1 && !showBrandScreen && !showCategoryScreen && !showPromotionScreen,
                            onClick = {
                                selectedTab = 1
                                initialOrderToDetail = null
                                showBrandScreen = false
                                showCategoryScreen = false
                                showPromotionScreen = false
                            },
                            icon = { Text(text = "🏷️", fontSize = 20.sp) },
                            label = { Text(text = "Sản phẩm", fontSize = 11.sp) },
                            colors = navBarItemColors()
                        )
                        NavigationBarItem(
                            selected = selectedTab == 2 && !showBrandScreen && !showCategoryScreen && !showPromotionScreen,
                            onClick = {
                                selectedTab = 2
                                initialOrderToDetail = null
                                showBrandScreen = false
                                showCategoryScreen = false
                                showPromotionScreen = false
                            },
                            icon = { Text(text = "📦", fontSize = 20.sp) },
                            label = { Text(text = "Đơn hàng", fontSize = 11.sp) },
                            colors = navBarItemColors()
                        )
                        NavigationBarItem(
                            selected = selectedTab == 3 && !showBrandScreen && !showCategoryScreen && !showPromotionScreen,
                            onClick = {
                                selectedTab = 3
                                initialOrderToDetail = null
                                showBrandScreen = false
                                showCategoryScreen = false
                                showPromotionScreen = false
                            },
                            icon = { Text(text = "⚙️", fontSize = 20.sp) },
                            label = { Text(text = "Quản trị", fontSize = 11.sp) },
                            colors = navBarItemColors()
                        )
                    }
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
            if (showBrandScreen) {
                BrandManagementScreen(onBack = { showBrandScreen = false })
            } else if (showCategoryScreen) {
                CategoryManagementScreen(onBack = { showCategoryScreen = false })
            } else if (showPromotionScreen) {
                PromotionManagementScreen(onBack = { showPromotionScreen = false })
            } else if (!isManager) {
                // Staff Screens
                when (selectedTab) {
                    0 -> DashboardScreen(
                        role = role,
                        onNavigateToOrders = {
                            initialOrderToDetail = null
                            selectedTab = ordersTabIndex
                        },
                        onNavigateToProducts = { selectedTab = productsTabIndex },
                        onLogout = onLogout,
                        onViewOrderDetail = { order ->
                            initialOrderToDetail = order
                            selectedTab = ordersTabIndex
                        }
                    )
                    1 -> OrderManagementScreen(
                        onLogout = onLogout,
                        initialOrderToDetail = initialOrderToDetail
                    )
                    2 -> ProductManagementScreen(isStaff = true, onLogout = onLogout)
                    3 -> SupportReportsScreen(initialSection = "Hỗ trợ", isStaffOnly = true, onLogout = onLogout)
                }
            } else {
                // Manager Screens
                when (selectedTab) {
                    0 -> DashboardScreen(
                        role = role,
                        onNavigateToOrders = {
                            initialOrderToDetail = null
                            showBrandScreen = false
                            showCategoryScreen = false
                            showPromotionScreen = false
                            selectedTab = ordersTabIndex
                        },
                        onNavigateToProducts = {
                            showBrandScreen = false
                            showCategoryScreen = false
                            showPromotionScreen = false
                            selectedTab = productsTabIndex
                        },
                        onNavigateToBrands = {
                            showBrandScreen = true
                            showCategoryScreen = false
                            showPromotionScreen = false
                        },
                        onNavigateToCategories = {
                            showCategoryScreen = true
                            showBrandScreen = false
                            showPromotionScreen = false
                        },
                        onNavigateToPromotions = {
                            showPromotionScreen = true
                            showBrandScreen = false
                            showCategoryScreen = false
                        },
                        onNavigateToReports = {
                            showBrandScreen = false
                            showCategoryScreen = false
                            showPromotionScreen = false
                            selectedTab = 3
                        },
                        onNavigateToSupport = { section ->
                            showBrandScreen = false
                            showCategoryScreen = false
                            showPromotionScreen = false
                            selectedTab = 3
                        },
                        onLogout = onLogout,
                        onViewOrderDetail = { order ->
                            initialOrderToDetail = order
                            showBrandScreen = false
                            showCategoryScreen = false
                            showPromotionScreen = false
                            selectedTab = ordersTabIndex
                        }
                    )
                    1 -> ProductManagementScreen(isStaff = false, onLogout = onLogout)
                    2 -> OrderManagementScreen(
                        onLogout = onLogout,
                        initialOrderToDetail = initialOrderToDetail
                    )
                    3 -> SupportReportsScreen(initialSection = "Nhân viên", isStaffOnly = false, onLogout = onLogout)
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
