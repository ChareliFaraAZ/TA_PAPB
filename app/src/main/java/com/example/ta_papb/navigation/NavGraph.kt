package com.example.ta_papb.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ta_papb.feature.auth.LoginScreen
import com.example.ta_papb.feature.auth.RegisterScreen
import com.example.ta_papb.feature.home.HomeScreen
import com.example.ta_papb.feature.review.ReviewScreen
import com.example.ta_papb.feature.wishlist.WishlistScreen
import com.example.ta_papb.feature.catalog.BookCatalogScreen
import com.example.ta_papb.feature.history.HistoryScreen
import com.example.ta_papb.feature.community.CommunityScreen   // <-- import community

@Composable
fun NavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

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
                onCommunity = { navController.navigate("community") }   // <-- ke community
            )
        }

        composable("review") { ReviewScreen() }

        composable("wishlist") { WishlistScreen() }

        composable("katalog") { BookCatalogScreen() }

        composable("history") { HistoryScreen() }

        composable("community") {                            // <-- destinasi community
            CommunityScreen()
        }
    }
}
