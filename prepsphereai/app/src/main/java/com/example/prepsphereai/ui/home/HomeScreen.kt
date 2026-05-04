package com.example.prepsphereai.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.prepsphereai.R
import com.example.prepsphereai.navigation.Screen
import com.example.prepsphereai.ui.auth.BottomNavBar

data class HomeFeature(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val route: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavHostController, userName: String = "Scholar") {
    // List of features to display
    // Removed "Progress Insights" as requested to match the 4-card layout
    val features = listOf(
        HomeFeature("Prep Hub", "Personalized study plans & resources", Icons.Default.Book, Screen.PrepHub.route),
        HomeFeature("Watch Next ", "Smart Video content recommendations", Icons.Default.Lightbulb, Screen.VideoLibrary.route),
        HomeFeature("Paper Bank", "Access past paper question banks", Icons.Default.Inventory, Screen.PastPapers.route),
        HomeFeature("Quick Tests", "Simulate exams & track performance", Icons.AutoMirrored.Filled.ListAlt, Screen.Test.route)
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Current Exam", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background // Match background
                )
            )
        },
        bottomBar = {
            BottomNavBar(navController = navController)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally // Center everything horizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // ✅ Profile Picture (Centered)
            // This will be dynamic later. For now, using the placeholder.
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_background),
                contentDescription = "Profile Picture",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ✅ Welcome Message (Centered)
            Text(
                text = "Hello, $userName!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Let's conquer your studies today.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))

            // ✅ 2-Column Grid with 4 items (Progress removed)
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(features) { feature ->
                    FeatureCard(feature = feature, navController = navController)
                }
            }
        }
    }
}

@Composable
fun FeatureCard(feature: HomeFeature, navController: NavHostController) {
    Card(
        modifier = Modifier
            .aspectRatio(1f) // Makes the card a square
            .clickable { navController.navigate(feature.route) },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)), // Slightly transparent/darker
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween, // Space out icon and text
            horizontalAlignment = Alignment.CenterHorizontally // Center content horizontally
        ) {
            Icon(
                imageVector = feature.icon,
                contentDescription = feature.title,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = feature.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = feature.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}