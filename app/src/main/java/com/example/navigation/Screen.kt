package com.example.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Categories : Screen("categories")
    object ProductListing : Screen("product_listing")
    object ProductDetails : Screen("product_details")
    object Cart : Screen("cart")
    object Checkout : Screen("checkout")
    object Payment : Screen("payment")
    object OrderConfirmation : Screen("order_confirmation")
    object Orders : Screen("orders")
    object Profile : Screen("profile")
}
