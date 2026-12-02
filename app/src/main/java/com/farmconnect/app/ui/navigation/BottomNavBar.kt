package com.farmconnect.app.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.farmconnect.app.ui.theme.ForestGreenLight
import com.farmconnect.app.ui.theme.ForestGreenPrimary
import com.farmconnect.app.ui.theme.SecondaryText
import com.farmconnect.app.ui.theme.SkeuBevelBorder

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Home : BottomNavItem(Screen.Home.route, "Home", Icons.Default.Home)
    object Explore : BottomNavItem(Screen.Explore.route, "Explore", Icons.Default.Search)
    object Sell : BottomNavItem(Screen.CreateListing.route, "Sell", Icons.Default.AddCircle)
    object Chats : BottomNavItem(Screen.ChatList.route, "Chats", Icons.AutoMirrored.Filled.Chat)
    object Profile : BottomNavItem(Screen.Profile.route, "Profile", Icons.Default.Person)
}

@Composable
fun FarmConnectBottomNavBar(
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit
) {
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Explore,
        BottomNavItem.Sell,
        BottomNavItem.Chats,
        BottomNavItem.Profile
    )

    val dockGradient = Brush.verticalGradient(
        colors = listOf(Color.White, Color(0xFFF2F6F1), Color(0xFFE5ECE3))
    )
    val dockBorder = BorderStroke(1.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.9f), SkeuBevelBorder)))

    NavigationBar(
        containerColor = Color.Transparent,
        tonalElevation = 0.dp,
        modifier = Modifier
            .shadow(8.dp)
            .background(dockGradient)
            .border(dockBorder)
    ) {
        items.forEachIndexed { index, item ->
            val selected = selectedIndex == index
            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = if (selected) Color.White else SecondaryText
                    )
                },
                label = {
                    Text(
                        text = item.title,
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) ForestGreenPrimary else SecondaryText
                    )
                },
                selected = selected,
                onClick = { onTabSelected(index) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = ForestGreenPrimary,
                    selectedIconColor = Color.White,
                    unselectedIconColor = SecondaryText
                )
            )
        }
    }
}

@Composable
fun FarmConnectBottomNavBar(
    navController: NavController
) {
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Explore,
        BottomNavItem.Sell,
        BottomNavItem.Chats,
        BottomNavItem.Profile
    )

    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry.value?.destination?.route

    val selectedIndex = when (currentRoute) {
        Screen.Explore.route -> 1
        Screen.CreateListing.route -> 2
        Screen.ChatList.route -> 3
        Screen.Profile.route -> 4
        else -> 0
    }

    FarmConnectBottomNavBar(
        selectedIndex = selectedIndex,
        onTabSelected = { index ->
            val targetRoute = items[index].route
            if (currentRoute != targetRoute) {
                navController.navigate(targetRoute) {
                    popUpTo(Screen.Home.route) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }
    )
}
