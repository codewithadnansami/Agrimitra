package com.farmconnect.app.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.farmconnect.app.data.model.Category
import com.farmconnect.app.data.model.Product
import com.farmconnect.app.ui.screens.chat.ChatListScreen
import com.farmconnect.app.ui.screens.explore.ExploreScreen
import com.farmconnect.app.ui.screens.home.HomeScreen
import com.farmconnect.app.ui.screens.listing.CreateListingScreen
import com.farmconnect.app.ui.screens.profile.ProfileScreen
import com.farmconnect.app.ui.viewmodel.ChatViewModel
import com.farmconnect.app.ui.viewmodel.CreateListingViewModel
import com.farmconnect.app.ui.viewmodel.ExploreViewModel
import com.farmconnect.app.ui.viewmodel.HomeViewModel
import com.farmconnect.app.ui.viewmodel.ProfileViewModel
import kotlinx.coroutines.launch

@Composable
fun MainTabScreen(
    initialTabRoute: String = Screen.Home.route,
    onProductClick: (Product) -> Unit,
    onCategoryClick: (Category) -> Unit,
    onChatSelected: (String) -> Unit,
    onListingCreated: (String) -> Unit,
    onNavigateBrokerDashboard: () -> Unit,
    onNavigateFavourites: () -> Unit,
    onLogout: () -> Unit
) {
    val initialPage = when (initialTabRoute) {
        Screen.Explore.route -> 1
        Screen.CreateListing.route -> 2
        Screen.ChatList.route -> 3
        Screen.Profile.route -> 4
        else -> 0
    }

    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { 5 })
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            FarmConnectBottomNavBar(
                selectedIndex = pagerState.currentPage,
                onTabSelected = { index ->
                    scope.launch {
                        pagerState.animateScrollToPage(index)
                    }
                }
            )
        }
    ) { innerPadding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { page ->
            when (page) {
                0 -> {
                    val homeViewModel: HomeViewModel = viewModel()
                    HomeScreen(
                        viewModel = homeViewModel,
                        onProductClick = onProductClick,
                        onCategoryClick = { cat ->
                            onCategoryClick(cat)
                            scope.launch { pagerState.animateScrollToPage(1) }
                        },
                        onSearchClick = {
                            scope.launch { pagerState.animateScrollToPage(1) }
                        },
                        onNotificationsClick = {},
                        onCreateListingClick = {
                            scope.launch { pagerState.animateScrollToPage(2) }
                        }
                    )
                }
                1 -> {
                    val exploreViewModel: ExploreViewModel = viewModel()
                    ExploreScreen(
                        viewModel = exploreViewModel,
                        onProductClick = onProductClick
                    )
                }
                2 -> {
                    val createListingViewModel: CreateListingViewModel = viewModel()
                    CreateListingScreen(
                        viewModel = createListingViewModel,
                        onBackClick = {
                            scope.launch { pagerState.animateScrollToPage(0) }
                        },
                        onListingCreated = onListingCreated
                    )
                }
                3 -> {
                    val chatViewModel: ChatViewModel = viewModel()
                    ChatListScreen(
                        viewModel = chatViewModel,
                        onChatSelected = onChatSelected
                    )
                }
                4 -> {
                    val profileViewModel: ProfileViewModel = viewModel()
                    ProfileScreen(
                        viewModel = profileViewModel,
                        onNavigateBrokerDashboard = onNavigateBrokerDashboard,
                        onNavigateFavourites = {
                            scope.launch { pagerState.animateScrollToPage(1) }
                        },
                        onLogout = onLogout
                    )
                }
            }
        }
    }
}
