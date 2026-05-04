package com.example.prepsphereai.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

data class PastPaperItem(val name: String)
data class PastPaperYear(val year: String, val papers: List<PastPaperItem>)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PastPapersScreen(navController: NavController) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Past Papers", "Solutions")

    val pastPaperYears = listOf(
        PastPaperYear("2023 Past Papers", listOf(PastPaperItem("English Essay"), PastPaperItem("Current Affairs"), PastPaperItem("Pakistan Studies"))),
        PastPaperYear("2022 Past Papers", listOf(PastPaperItem("General Science & Ability"), PastPaperItem("Islamic Studies"))),
        PastPaperYear("2021 Past Papers", listOf(PastPaperItem("Political Science - Paper I"), PastPaperItem("History of USA")))
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Preparation Hub", fontWeight = FontWeight.Bold) }
            )
        },
        bottomBar = {
            BottomNavBar(navController = navController)
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            TabRow(selectedTabIndex = selectedTabIndex) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(title) }
                    )
                }
            }
            when (selectedTabIndex) {
                0 -> PastPapersContent(pastPaperYears)
                1 -> SolutionsContent()
            }
        }
    }
}

@Composable
fun PastPapersContent(pastPaperYears: List<PastPaperYear>) {
    val expandedState = remember { mutableStateMapOf<String, Boolean>() }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(pastPaperYears) { paperYear ->
            val isExpanded = expandedState[paperYear.year] ?: false
            YearSection(
                title = paperYear.year,
                isExpanded = isExpanded,
                onToggle = { expandedState[paperYear.year] = !isExpanded }
            )
            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(start = 16.dp, top = 8.dp)) {
                    paperYear.papers.forEach { paper ->
                        PaperItem(paper = paper)
                    }
                }
            }
        }
    }
}

@Composable
fun YearSection(title: String, isExpanded: Boolean, onToggle: () -> Unit) {
    Surface(
        tonalElevation = 2.dp,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.clickable(onClick = onToggle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Icon(
                imageVector = if (isExpanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                contentDescription = "Toggle"
            )
        }
    }
}

@Composable
fun PaperItem(paper: PastPaperItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Download, contentDescription = "Download", tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(16.dp))
        Text(paper.name, modifier = Modifier.weight(1f))
        TextButton(onClick = { /* TODO */ }) {
            Text("View")
        }
    }
}

@Composable
fun SolutionsContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text("Solutions Coming Soon!", style = MaterialTheme.typography.titleMedium)
    }
}