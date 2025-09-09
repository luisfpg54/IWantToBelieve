package com.example.iwanttobelieve.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.iwanttobelieve.ui.feed.FeedScreen
import com.example.iwanttobelieve.ui.post.NewPostScreen
import com.example.iwanttobelieve.ui.profile.ProfileScreen
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person

@Composable
fun MainScreen() {
    val navController = rememberNavController()

    // Itens da BottomNavigation
    val items = listOf(
        BottomNavItem(Destinations.FEED, "Feed", Icons.Filled.Home),
        BottomNavItem(Destinations.NEW_POST, "Novo", Icons.Filled.Add),
        BottomNavItem(Destinations.PROFILE, "Perfil", Icons.Filled.Person)
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                items.forEach { item ->
                    NavigationBarItem(
                        selected = currentRoute == item.route,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Destinations.FEED,
            modifier = Modifier.padding(padding)
        ) {
            composable(Destinations.FEED) { FeedScreen() }
            composable(Destinations.NEW_POST) { NewPostScreen(navController) }
            composable(Destinations.PROFILE) { ProfileScreen(navController) }
        }
    }
}
