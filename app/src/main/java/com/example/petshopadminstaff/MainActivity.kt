package com.example.petshopadminstaff

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.petshopadminstaff.data.PetShopRepository
import com.example.petshopadminstaff.ui.screens.LoginScreen
import com.example.petshopadminstaff.ui.screens.MainScreen
import com.example.petshopadminstaff.ui.theme.PetShopAdminStaffTheme
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Ensure Firebase Auth session is active for Firestore rules
        val auth = FirebaseAuth.getInstance()
        if (auth.currentUser == null) {
            auth.signInAnonymously()
        }

        // Sync data from Firebase Firestore on startup
        PetShopRepository.syncWithFirestore()

        setContent {
            PetShopAdminStaffTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    var isLoggedIn by remember { mutableStateOf(false) }
                    var userRole by remember { mutableStateOf("Nhân viên") }

                    if (!isLoggedIn) {
                        LoginScreen(
                            onLoginSuccess = { role ->
                                userRole = role
                                isLoggedIn = true
                            }
                        )
                    } else {
                        MainScreen(
                            role = userRole,
                            onLogout = {
                                FirebaseAuth.getInstance().signOut()
                                isLoggedIn = false
                            }
                        )
                    }
                }
            }
        }
    }
}
