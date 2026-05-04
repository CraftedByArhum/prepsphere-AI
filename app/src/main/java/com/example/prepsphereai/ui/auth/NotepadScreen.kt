package com.example.prepsphereai.ui.notepad

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

// Data class for notes
data class AdvancedNote(
    val id: Int,
    val title: String,
    val content: String,
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val isList: Boolean = false,
    val images: List<String> = emptyList(),
    val drawings: List<String> = emptyList()
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotepadScreen(navController: NavController) {
    var currentNote by remember { mutableStateOf("") }
    var noteTitle by remember { mutableStateOf("") }
    var isBold by remember { mutableStateOf(false) }
    var isItalic by remember { mutableStateOf(false) }
    var isList by remember { mutableStateOf(false) }
    var showImageOptions by remember { mutableStateOf(false) }
    var showDrawingPad by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Notepad",
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = { /* Save note */ }) {
                        Icon(Icons.Default.Save, contentDescription = "Save")
                    }
                    IconButton(onClick = { /* Share note */ }) {
                        Icon(Icons.Default.Share, contentDescription = "Share")
                    }
                }
            )
        },
        bottomBar = {
            // Advanced toolbar
            Column {
                if (showImageOptions) {
                    ImageOptionsDialog(
                        onCameraClick = { /* Open camera */ },
                        onGalleryClick = { /* Open gallery */ },
                        onDismiss = { showImageOptions = false }
                    )
                }

                if (showDrawingPad) {
                    DrawingPad(
                        onSaveDrawing = { /* Save drawing */ },
                        onDismiss = { showDrawingPad = false }
                    )
                }

                NotepadToolbar(
                    onBoldClick = { isBold = !isBold },
                    onItalicClick = { isItalic = !isItalic },
                    onListClick = { isList = !isList },
                    onImageClick = { showImageOptions = true },
                    onDrawClick = { showDrawingPad = true },
                    onHighlightClick = { /* Highlight text */ },
                    isBold = isBold,
                    isItalic = isItalic,
                    isList = isList
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Title input
            OutlinedTextField(
                value = noteTitle,
                onValueChange = { noteTitle = it },
                label = { Text("Note Title") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Content area with formatting
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.White)
            ) {
                BasicTextField(
                    value = currentNote,
                    onValueChange = { currentNote = it },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    textStyle = LocalTextStyle.current.copy(
                        fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
                        fontStyle = if (isItalic) androidx.compose.ui.text.font.FontStyle.Italic
                        else androidx.compose.ui.text.font.FontStyle.Normal
                    )
                )
            }
        }
    }
}

@Composable
fun NotepadToolbar(
    onBoldClick: () -> Unit,
    onItalicClick: () -> Unit,
    onListClick: () -> Unit,
    onImageClick: () -> Unit,
    onDrawClick: () -> Unit,
    onHighlightClick: () -> Unit,
    isBold: Boolean,
    isItalic: Boolean,
    isList: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Text formatting
            IconButton(
                onClick = onBoldClick,
                modifier = Modifier.background(if (isBold) Color.LightGray else Color.Transparent)
            ) {
                Icon(Icons.Default.FormatBold, contentDescription = "Bold")
            }

            IconButton(
                onClick = onItalicClick,
                modifier = Modifier.background(if (isItalic) Color.LightGray else Color.Transparent)
            ) {
                Icon(Icons.Default.FormatItalic, contentDescription = "Italic")
            }

            IconButton(
                onClick = onListClick,
                modifier = Modifier.background(if (isList) Color.LightGray else Color.Transparent)
            ) {
                Icon(Icons.Default.List, contentDescription = "List")
            }

            // Media tools
            IconButton(onClick = onImageClick) {
                Icon(Icons.Default.Image, contentDescription = "Add Image")
            }

            IconButton(onClick = onDrawClick) {
                Icon(Icons.Default.Brush, contentDescription = "Draw")
            }

            IconButton(onClick = onHighlightClick) {
                Icon(Icons.Default.FormatColorText, contentDescription = "Highlight")
            }
        }
    }
}

@Composable
fun ImageOptionsDialog(
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Image From") },
        text = {
            Column {
                Button(
                    onClick = {
                        onCameraClick()
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Camera")
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        onGalleryClick()
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Gallery")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun DrawingPad(onSaveDrawing: (String) -> Unit, onDismiss: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text("Drawing Pad", style = MaterialTheme.typography.titleMedium)

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.White)
            ) {
                // Drawing area - you can add actual drawing functionality later
                Text(
                    "Draw here...\n(Touch to draw)",
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.LightGray)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }

                Button(onClick = { onSaveDrawing("drawing_data") }) {
                    Text("Save Drawing")
                }
            }
        }
    }
}