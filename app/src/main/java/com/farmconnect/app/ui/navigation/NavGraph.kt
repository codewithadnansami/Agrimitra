package com.farmconnect.app.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.farmconnect.app.ui.screens.auth.LoginScreen
import com.farmconnect.app.ui.screens.auth.PasswordResetScreen
import com.farmconnect.app.ui.screens.auth.RegisterScreen
import com.farmconnect.app.ui.screens.auth.RoleSelectionScreen
import com.farmconnect.app.ui.screens.auth.SplashScreen
import com.farmconnect.app.ui.screens.broker.BrokerDashboardScreen
import com.farmconnect.app.ui.screens.chat.IndividualChatScreen
import com.farmconnect.app.ui.screens.listing.ProductDetailScreen
import com.farmconnect.app.ui.screens.negotiation.MakeOfferScreen
import com.farmconnect.app.ui.screens.negotiation.ManageOffersScreen
import com.farmconnect.app.ui.screens.orders.OrdersScreen
import com.farmconnect.app.ui.viewmodel.AuthViewModel
import com.farmconnect.app.ui.viewmodel.BrokerViewModel
import com.farmconnect.app.ui.viewmodel.ChatViewModel
import com.farmconnect.app.ui.viewmodel.OfferViewModel
import com.farmconnect.app.ui.viewmodel.OrderViewModel
import com.farmconnect.app.ui.viewmodel.ProductDetailViewModel

@Composable
fun FarmConnectNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier,
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(350)) + fadeIn(tween(350))
        },
        exitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(350)) + fadeOut(tween(350))
        },
        popEnterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(350)) + fadeIn(tween(350))
        },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(350)) + fadeOut(tween(350))
        }
    ) {
        composable(Screen.Splash.route) {
            val authViewModel: AuthViewModel = viewModel()
            val currentUser by authViewModel.currentUser.collectAsState()

            SplashScreen(
                onNavigateNext = {
                    val destination = if (currentUser != null) Screen.Home.route else Screen.Login.route
                    navController.navigate(destination) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.RoleSelection.route) {
            RoleSelectionScreen(
                onRoleSelected = { role ->
                    navController.navigate(Screen.Register.route)
                },
                onNavigateLogin = {
                    navController.navigate(Screen.Login.route)
                }
            )
        }

        composable(Screen.PasswordReset.route) {
            val authViewModel: AuthViewModel = viewModel()
            PasswordResetScreen(
                viewModel = authViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.Login.route) {
            val authViewModel: AuthViewModel = viewModel()
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            val authViewModel: AuthViewModel = viewModel()
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                },
                onNavigateLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Home.route) {
            MainTabScreen(
                initialTabRoute = Screen.Home.route,
                onProductClick = { product ->
                    navController.navigate(Screen.ProductDetails.createRoute(product.id))
                },
                onCategoryClick = { cat ->
                    navController.navigate(Screen.Explore.route)
                },
                onChatSelected = { chatId ->
                    navController.navigate(Screen.IndividualChat.createRoute(chatId))
                },
                onListingCreated = { newProductId ->
                    navController.navigate(Screen.ProductDetails.createRoute(newProductId))
                },
                onNavigateBrokerDashboard = {
                    navController.navigate(Screen.BrokerDashboard.route)
                },
                onNavigateFavourites = {
                    navController.navigate(Screen.Explore.route)
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Explore.route) {
            MainTabScreen(
                initialTabRoute = Screen.Explore.route,
                onProductClick = { product ->
                    navController.navigate(Screen.ProductDetails.createRoute(product.id))
                },
                onCategoryClick = {},
                onChatSelected = { chatId ->
                    navController.navigate(Screen.IndividualChat.createRoute(chatId))
                },
                onListingCreated = { newProductId ->
                    navController.navigate(Screen.ProductDetails.createRoute(newProductId))
                },
                onNavigateBrokerDashboard = {
                    navController.navigate(Screen.BrokerDashboard.route)
                },
                onNavigateFavourites = {},
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.CreateListing.route) {
            MainTabScreen(
                initialTabRoute = Screen.CreateListing.route,
                onProductClick = { product ->
                    navController.navigate(Screen.ProductDetails.createRoute(product.id))
                },
                onCategoryClick = {},
                onChatSelected = { chatId ->
                    navController.navigate(Screen.IndividualChat.createRoute(chatId))
                },
                onListingCreated = { newProductId ->
                    navController.navigate(Screen.ProductDetails.createRoute(newProductId))
                },
                onNavigateBrokerDashboard = {
                    navController.navigate(Screen.BrokerDashboard.route)
                },
                onNavigateFavourites = {},
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.ChatList.route) {
            MainTabScreen(
                initialTabRoute = Screen.ChatList.route,
                onProductClick = { product ->
                    navController.navigate(Screen.ProductDetails.createRoute(product.id))
                },
                onCategoryClick = {},
                onChatSelected = { chatId ->
                    navController.navigate(Screen.IndividualChat.createRoute(chatId))
                },
                onListingCreated = { newProductId ->
                    navController.navigate(Screen.ProductDetails.createRoute(newProductId))
                },
                onNavigateBrokerDashboard = {
                    navController.navigate(Screen.BrokerDashboard.route)
                },
                onNavigateFavourites = {},
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Profile.route) {
            MainTabScreen(
                initialTabRoute = Screen.Profile.route,
                onProductClick = { product ->
                    navController.navigate(Screen.ProductDetails.createRoute(product.id))
                },
                onCategoryClick = {},
                onChatSelected = { chatId ->
                    navController.navigate(Screen.IndividualChat.createRoute(chatId))
                },
                onListingCreated = { newProductId ->
                    navController.navigate(Screen.ProductDetails.createRoute(newProductId))
                },
                onNavigateBrokerDashboard = {
                    navController.navigate(Screen.BrokerDashboard.route)
                },
                onNavigateFavourites = {},
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.ProductDetails.route,
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: ""
            val productDetailViewModel: ProductDetailViewModel = viewModel(backStackEntry)
            productDetailViewModel.loadProduct(productId)

            ProductDetailScreen(
                viewModel = productDetailViewModel,
                onBackClick = { navController.popBackStack() },
                onMakeOfferClick = { pid ->
                    navController.navigate(Screen.MakeOffer.createRoute(pid))
                },
                onRequireLogin = {
                    navController.navigate(Screen.Login.route)
                },
                onChatCreated = { chatId ->
                    navController.navigate(Screen.IndividualChat.createRoute(chatId))
                }
            )
        }

        composable(
            route = Screen.IndividualChat.route,
            arguments = listOf(navArgument("chatId") { type = NavType.StringType })
        ) { backStackEntry ->
            val chatId = backStackEntry.arguments?.getString("chatId") ?: ""
            val chatViewModel: ChatViewModel = viewModel()
            IndividualChatScreen(
                chatId = chatId,
                viewModel = chatViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.MakeOffer.route,
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: ""
            val offerViewModel: OfferViewModel = viewModel()
            MakeOfferScreen(
                productId = productId,
                viewModel = offerViewModel,
                onBackClick = { navController.popBackStack() },
                onOfferSubmitted = {
                    navController.navigate(Screen.ManageOffers.route) {
                        popUpTo(Screen.MakeOffer.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.ManageOffers.route) {
            val offerViewModel: OfferViewModel = viewModel()
            ManageOffersScreen(
                viewModel = offerViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.Orders.route) {
            val orderViewModel: OrderViewModel = viewModel()
            OrdersScreen(viewModel = orderViewModel)
        }

        composable(Screen.BrokerDashboard.route) {
            val brokerViewModel: BrokerViewModel = viewModel()
            BrokerDashboardScreen(
                viewModel = brokerViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
