package com.example.ta_papb.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ta_papb.data.SupabaseManager
import com.example.ta_papb.feature.auth.LoginScreen
import com.example.ta_papb.feature.auth.RegisterScreen
import com.example.ta_papb.feature.catalog.BookCatalogScreen
import com.example.ta_papb.feature.community.CommunityScreen
import com.example.ta_papb.feature.history.HistoryScreen
import com.example.ta_papb.feature.home.HomeScreen
import com.example.ta_papb.feature.review.ReviewScreen
import com.example.ta_papb.feature.wishlist.WishlistScreen

@Composable
fun NavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "root"
    ) {
        // Route penentu awal: cek user sudah login atau belum
        composable("root") {
            var deciding by remember { mutableStateOf(true) }

            LaunchedEffect(Unit) {
                // jika pakai supabase-kt v2, session akan otomatis diload dari storage [web:306]
                val user = SupabaseManager.auth.currentUserOrNull()
                if (user != null) {
                    navController.navigate("home") {
                        popUpTo("root") { inclusive = true }
                    }
                } else {
                    navController.navigate("login") {
                        popUpTo("root") { inclusive = true }
                    }
                }
                deciding = false
            }

            if (deciding) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onToRegister = { navController.navigate("register") }
            )
        }

        composable("register") {
            RegisterScreen(
                onRegisterSuccess = { navController.popBackStack() },
                onBackToLogin = { navController.popBackStack() }
            )
        }

        composable("home") {
            HomeScreen(
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                onReview = { navController.navigate("review") },
                onWishlist = { navController.navigate("wishlist") },
                onKatalog = { navController.navigate("katalog") },
                onHistory = { navController.navigate("history") },
                onCommunity = { navController.navigate("community") }
            )
        }

        composable("review") { ReviewScreen() }
        composable("wishlist") { WishlistScreen() }
        composable("katalog") { BookCatalogScreen() }
        composable("history") { HistoryScreen() }
        composable("community") { CommunityScreen() }
    }
}
