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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompositionPreparationScreen(navController: NavController) {
    val compositionPdfs = listOf(
        PdfDocument(
            id = "comp_1",
            title = "Composition Writing Guide",
            description = "Complete guide to effective composition writing",
            fileName = "composition_guide.pdf"
        ),
        PdfDocument(
            id = "comp_2",
            title = "Precis Writing Techniques",
            description = "Master the art of precis writing",
            fileName = "precis_techniques.pdf"
        ),
        PdfDocument(
            id = "comp_3",
            title = "Letter & Application Writing",
            description = "Formal and informal letter writing",
            fileName = "letter_writing.pdf"
        ),
        PdfDocument(
            id = "comp_4",
            title = "Story Writing",
            description = "Creative story writing techniques",
            fileName = "story_writing.pdf"
        ),
        PdfDocument(
            id = "comp_5",
            title = "Report Writing",
            description = "Professional report writing skills",
            fileName = "report_writing.pdf"
        )
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Composition & Precis",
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
                        "Composition & Precis Resources",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Complete guides for composition, precis, and various writing forms",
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
                items(compositionPdfs) { pdf ->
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