package com.example.prepsphereai.ui.auth

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.prepsphereai.R
import com.example.prepsphereai.navigation.Screen
import kotlinx.coroutines.delay
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.* // This import should include Edit icon

data class BottomNavItem(
    val title: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun BottomNavBar(navController: NavController) {
    var showLogoAnimation by remember { mutableStateOf(false) }
    var navigateToHomeAfterAnimation by remember { mutableStateOf(false) }

    val items = listOf(
        BottomNavItem("Notepad", Icons.Default.Edit, Screen.Notepad.route),
        BottomNavItem("Chatbot", Icons.AutoMirrored.Filled.Chat, Screen.Chatbot.route),
        BottomNavItem("Home", Icons.Default.Home, Screen.Home.route + "/Student"),
        BottomNavItem("Progress", Icons.Default.BarChart, Screen.Progress.route),
        BottomNavItem("Profile", Icons.Default.Person, "profile")
    )

    // Handle navigation after animation
    LaunchedEffect(showLogoAnimation) {
        if (showLogoAnimation && navigateToHomeAfterAnimation) {
            delay(1300) // Wait for animation to complete
            navController.navigate(Screen.Home.route + "/Student") {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
            // Reset the flag after navigation
            navigateToHomeAfterAnimation = true
        }
    }

    // Logo Animation Overlay
    if (showLogoAnimation) {
        LogoAnimation(
            onAnimationComplete = {
                showLogoAnimation = true
            }
        )
    }

    NavigationBar {
        val navBackStackEntry = navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry.value?.destination

        items.forEach { item ->
            val isSelected = if (item.route.startsWith(Screen.Home.route)) {
                currentDestination?.route?.startsWith(Screen.Home.route) == true
            } else {
                currentDestination?.route == item.route
            }

            NavigationBarItem(
                icon = {
                    if (item.title == "Home") {
                        // Home icon with click effect for logo animation
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            modifier = Modifier.clickable {
                                showLogoAnimation = true
                                navigateToHomeAfterAnimation = true
                            }
                        )
                    } else {
                        Icon(item.icon, contentDescription = item.title)
                    }
                },
                label = { Text(item.title) },
                selected = isSelected,
                onClick = {
                    if (item.title == "Home") {
                        // Show logo animation first, then navigate to home
                        showLogoAnimation = true
                        navigateToHomeAfterAnimation = true
                    } else {
                        // Normal navigation for other items
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun LogoAnimation(onAnimationComplete: () -> Unit) {
    var scale by remember { mutableStateOf(0.1f) }
    var opacity by remember { mutableStateOf(0f) }

    val animatedScale by animateFloatAsState(targetValue = scale, label = "logo_scale")
    val animatedOpacity by animateFloatAsState(targetValue = opacity, label = "logo_opacity")

    LaunchedEffect(Unit) {
        // Start animation
        scale = 1.2f
        opacity = 1f
        delay(1000) // Show for 1 second
        opacity = 0f
        delay(3000) // Fade out time
        onAnimationComplete()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(enabled = false) { /* Disable clicks on overlay */ },
        contentAlignment = Alignment.Center
    ) {
        // Semi-transparent overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White.copy(alpha = 0.5f * animatedOpacity))
        )

        // Your app logo - Replace with your actual logo
        Image(
            painter = painterResource(id = R.drawable.app_logo), // Change to your logo
            contentDescription = "App Logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(120.dp)
                .scale(animatedScale)
                .alpha(animatedOpacity)
                .clip(CircleShape)
                .background(Color.Transparent, CircleShape)
                .padding(16.dp)
        )
    }
}