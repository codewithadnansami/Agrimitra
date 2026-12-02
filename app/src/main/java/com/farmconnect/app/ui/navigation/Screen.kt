package com.farmconnect.app.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object RoleSelection : Screen("role_selection")
    object PasswordReset : Screen("password_reset")
    object Home : Screen("home")
    object Explore : Screen("explore")
    object CreateListing : Screen("create_listing")
    object EditListing : Screen("edit_listing/{productId}") {
        fun createRoute(productId: String) = "edit_listing/$productId"
    }
    object ProductDetails : Screen("product_details/{productId}") {
        fun createRoute(productId: String) = "product_details/$productId"
    }
    object ChatList : Screen("chat_list")
    object IndividualChat : Screen("chat/{chatId}") {
        fun createRoute(chatId: String) = "chat/$chatId"
    }
    object MakeOffer : Screen("make_offer/{productId}") {
        fun createRoute(productId: String) = "make_offer/$productId"
    }
    object ManageOffers : Screen("manage_offers")
    object Orders : Screen("orders")
    object OrderDetails : Screen("order_details/{orderId}") {
        fun createRoute(orderId: String) = "order_details/$orderId"
    }
    object Profile : Screen("profile")
    object EditProfile : Screen("edit_profile")
    object SellerDashboard : Screen("seller_dashboard")
    object BrokerDashboard : Screen("broker_dashboard")
    object Favourites : Screen("favourites")
    object Notifications : Screen("notifications")
    object UserReviews : Screen("user_reviews/{userId}") {
        fun createRoute(userId: String) = "user_reviews/$userId"
    }
    object PublicProfile : Screen("user_profile/{userId}") {
        fun createRoute(userId: String) = "user_profile/$userId"
    }
}
