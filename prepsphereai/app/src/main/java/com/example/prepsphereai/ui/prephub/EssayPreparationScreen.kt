package com.example.prepsphereai.ui.prephub

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.prepsphereai.navigation.Screen
import androidx.compose.foundation.clickable  // ← ADD THIS IMPORT

data class PdfDocument(
    val id: String,
    val title: String,
    val description: String,
    val fileName: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EssayPreparationScreen(navController: NavController) {
    val essayPdfs = listOf(
        PdfDocument(
            id = "essay_1",
            title = "Essay Writing Basics",
            description = "Fundamental principles of essay writing",
            fileName = "essay_basics.pdf"
        ),
        PdfDocument(
            id = "essay_2",
            title = "Argumentative Essays",
            description = "How to write compelling argumentative essays",
            fileName = "argumentative_essays.pdf"
        ),
        PdfDocument(
            id = "essay_3",
            title = "Descriptive Essays",
            description = "Master the art of descriptive writing",
            fileName = "descriptive_essays.pdf"
        ),
        PdfDocument(
            id = "essay_4",
            title = "Narrative Essays",
            description = "Learn to write engaging narrative essays",
            fileName = "narrative_essays.pdf"
        ),
        PdfDocument(
            id = "essay_5",
            title = "Essay Structure & Outline",
            description = "Proper structure and outlining techniques",
            fileName = "essay_structure.pdf"
        )
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Essay Preparation",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // Header
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        "Essay Writing Resources",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Comprehensive guides and examples for mastering essay writing",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // PDF List
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(essayPdfs) { pdf ->
                    PdfDocumentCard(
                        pdf = pdf,
                        onClick = {
                            navController.navigate("${Screen.PdfViewer.route}/${pdf.fileName}")
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PdfDocumentCard(pdf: PdfDocument, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.PictureAsPdf,
                contentDescription = "PDF",
                tint = Color.Red,
                modifier = Modifier.size(32.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = pdf.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = pdf.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = "Open PDF",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}