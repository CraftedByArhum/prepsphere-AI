package com.example.prepsphereai.ui.auth

import android.net.Uri
import android.content.ContentValues
import android.content.Context
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.prepsphereai.navigation.Screen
import com.example.prepsphereai.mocktest.TestViewModel
import kotlinx.coroutines.delay
import java.io.File

// ML Kit Imports
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

// --- DATA CLASS DEFINITION ---
data class SubjectiveTestState(
    val selectedEssay: String? = null,
    val essayTopics: List<String> = emptyList(),
    val showEssaySelection: Boolean = true,
    val imageUri: Uri? = null,
    val ocrText: String = "",
    val finalCombinedData: String = "",
    val timeRemaining: Long = 150 * 60 * 1000L, // 2.5 hours
    val isTestActive: Boolean = true,
    val isUploadTime: Boolean = false,
    val uploadTimeRemaining: Long = 5 * 60 * 1000L // 5 minutes
)

// Helper function to format time
fun formatTime(milliseconds: Long): String {
    val hours = milliseconds / (1000 * 60 * 60)
    val minutes = (milliseconds % (1000 * 60 * 60)) / (1000 * 60)
    val seconds = (milliseconds % (1000 * 60)) / 1000

    return if (hours > 0) {
        String.format("%02d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%02d:%02d", minutes, seconds)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestScreen(
    navController: NavHostController,
    testViewModel: TestViewModel = viewModel()
) {
    val uiState by testViewModel.uiState.collectAsState()
    var showExitWarning by remember { mutableStateOf(false) }
    var testForceClosed by remember { mutableStateOf(false) }

    // AUTO SWITCH TO SUBJECTIVE AFTER MCQ COMPLETION
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    // Auto-switch to subjective when MCQ completes
    LaunchedEffect(uiState.isTestOver) {
        if (uiState.isTestOver) {
            selectedTabIndex = 1 // Automatically switch to subjective tab
        }
    }

    // If test is force closed, show message
    if (testForceClosed) {
        TestTerminatedScreen(navController)
        return
    }

    // Show exit warning dialog
    if (showExitWarning) {
        AlertDialog(
            onDismissRequest = { showExitWarning = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = "Warning", tint = Color.Red)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Warning: Test Termination")
                }
            },
            text = {
                Column {
                    Text("You are about to exit the test!", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("• All progress will be lost")
                    Text("• Test cannot be resumed")
                    Text("• This action cannot be undone")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Are you sure you want to exit?", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        testForceClosed = true
                        showExitWarning = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Exit Test")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitWarning = false }) {
                    Text("Continue Test")
                }
            }
        )
    }

    val tabs = listOf("MCQ Test", "Subjective Test")

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text("Test - Secure Mode", fontWeight = FontWeight.Bold)
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent
                ),
                navigationIcon = {}
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {

            if (selectedTabIndex == 0) {
                TestProgressCard(
                    current = uiState.currentQuestionIndex + 1,
                    progressIndex = uiState.currentQuestionIndex,
                    total = uiState.questions.size
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.primary,
                indicator = { tabPositions ->
                    if (selectedTabIndex < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                            height = 3.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = {
                            selectedTabIndex = index
                        },
                        text = { Text(title, fontWeight = FontWeight.SemiBold) },
                        enabled = true
                    )
                }
            }

            when (selectedTabIndex) {
                0 -> McqTestContent(navController, testViewModel, onAttemptExit = { showExitWarning = true })
                1 -> SubjectiveTestContent(
                    navController = navController,
                    testViewModel = testViewModel,
                    isMcqCompleted = uiState.isTestOver,
                    score = uiState.score,
                    total = uiState.questions.size,
                    onAttemptExit = { showExitWarning = true }
                )
            }
        }
    }
}

@Composable
fun TestTerminatedScreen(navController: NavHostController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.Warning,
            contentDescription = "Test Terminated",
            modifier = Modifier.size(80.dp),
            tint = Color.Red
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            "TEST TERMINATED",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.Red,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "The test has been closed due to violation of test rules.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "All progress has been lost and the test cannot be resumed.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { navController.navigate(Screen.Home.route + "/Student") },
            modifier = Modifier.fillMaxWidth(0.7f)
        ) {
            Text("Return to Home")
        }
    }
}

@Composable
fun TestProgressCard(current: Int, progressIndex: Int, total: Int) {
    val progress = progressIndex.toFloat() / total.coerceAtLeast(1)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Test Progress", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "$current",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "/$total Questions",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${(progress * 100).toInt()}% Completed",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

@Composable
fun McqTestContent(
    navController: NavHostController,
    testViewModel: TestViewModel,
    onAttemptExit: () -> Unit
) {
    val uiState by testViewModel.uiState.collectAsState()
    val currentQuestion = uiState.currentQuestion

    if (currentQuestion != null && !uiState.isTestOver) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Warning banner - SIMPLIFIED without BorderStroke
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = "Warning",
                        tint = Color(0xFF856404),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Secure Mode - Do not switch apps or exit",
                        color = Color(0xFF856404),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Question: Q${uiState.currentQuestionIndex + 1}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = currentQuestion.question,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            currentQuestion.options.forEach { option ->
                val isSelected = uiState.selectedAnswer == option

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color.Transparent)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { testViewModel.selectAnswer(option) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .border(
                                width = 2.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                shape = CircleShape
                            )
                            .padding(4.dp)
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(text = option, color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = { testViewModel.nextQuestion() },
                    enabled = uiState.selectedAnswer != null,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .width(120.dp)
                        .height(50.dp)
                ) {
                    Text("Next", fontSize = 16.sp)
                }
            }

            // Emergency Exit Button
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(
                onClick = onAttemptExit,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Emergency Exit", color = Color.Red)
            }
        }
    } else if (uiState.isTestOver) {
        // MCQ COMPLETED - Auto switching to subjective in 2 seconds
        LaunchedEffect(Unit) {
            delay(2000L)
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text("MCQ Completed! Switching to subjective test...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }
}

@Composable
fun SubjectiveTestContent(
    navController: NavHostController,
    testViewModel: TestViewModel,
    isMcqCompleted: Boolean,
    score: Int,
    total: Int,
    savedState: SubjectiveTestState = SubjectiveTestState(),
    onSaveState: (SubjectiveTestState) -> Unit = {},
    onAttemptExit: () -> Unit
) {
    // Existing variables
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var isGrading by remember { mutableStateOf(false) }
    var timeRemaining by remember { mutableLongStateOf(150 * 60 * 1000L) } // 2.5 HOURS
    var isTestActive by remember { mutableStateOf(true) }
    var isUploadTime by remember { mutableStateOf(false) }
    var uploadTimeRemaining by remember { mutableLongStateOf(5 * 60 * 1000L) } // 5 MINUTES
    var isTestCompleted by remember { mutableStateOf(false) }
    var showMcqWarning by remember { mutableStateOf(!isMcqCompleted) }

    // --- NEW VARIABLES ---
    var finalCombinedData by remember { mutableStateOf("") }
    var tempImageUri by remember { mutableStateOf<Uri?>(null) } // Helper to store URI

    val essayTopicText = "Discuss the impact of artificial intelligence on modern education. Analyze both the positive contributions and potential challenges, providing examples where appropriate."

    val context = LocalContext.current

    // OCR Logic
    LaunchedEffect(imageUri) {
        imageUri?.let { uri ->
            try {
                val image = InputImage.fromFilePath(context, uri)
                val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                recognizer.process(image)
                    .addOnSuccessListener { visionText ->
                        // Combine the Topic + Scanned Text
                        finalCombinedData = "$$essayTopicText$$${visionText.text}"
                    }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Handle REAL Dynamic Grading
    LaunchedEffect(isGrading) {
        if (isGrading) {
            testViewModel.gradeEssayOnServer(finalCombinedData) { success ->
                isGrading = false
                isTestCompleted = true
            }
        }
    }

    // Timer for main test
    LaunchedEffect(isTestActive) {
        while (isTestActive && timeRemaining > 0) {
            delay(1000L)
            timeRemaining -= 1000L
        }
        if (timeRemaining <= 0) {
            isTestActive = false
            isUploadTime = true
        }
    }

    // Timer for upload time
    LaunchedEffect(isUploadTime) {
        while (isUploadTime && uploadTimeRemaining > 0) {
            delay(1000L)
            uploadTimeRemaining -= 1000L
        }
        if (uploadTimeRemaining <= 0) {
            isUploadTime = false
            isTestCompleted = true
        }
    }

    // Camera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            imageUri = tempImageUri // Triggers OCR
        }
    }

    // Function to start upload process manually
    fun startUploadProcess() {
        isTestActive = false
        isUploadTime = true
    }

    // If test is completed, show final review screen
    if (isTestCompleted) {
        FinalTestReviewScreen(navController)
        return
    }

    // Show warning if user tries to access subjective before MCQ
    if (showMcqWarning) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.Info,
                contentDescription = "Complete MCQ First",
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Complete MCQ Test First",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Please complete the MCQ test before starting the subjective section.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Warning banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = "Warning",
                    tint = Color(0xFF856404),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Secure Mode - Do not switch apps or exit. Test will terminate.",
                    color = Color(0xFF856404),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Timer Display
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = when {
                    isUploadTime -> Color(0xFFFF6B6B).copy(alpha = 0.2f)
                    timeRemaining < 15 * 60 * 1000L -> Color(0xFFFFA726).copy(alpha = 0.2f)
                    else -> MaterialTheme.colorScheme.primaryContainer
                }
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (isUploadTime) "UPLOAD TIME REMAINING" else "WRITING TIME REMAINING",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isUploadTime) Color(0xFFD32F2F) else MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isUploadTime) {
                        formatTime(uploadTimeRemaining)
                    } else {
                        formatTime(timeRemaining)
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isUploadTime) Color(0xFFD32F2F) else MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isUploadTime)
                        "Upload your answer sheet using camera only"
                    else
                        "Write your answers for subjective test",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // UPLOAD NOW BUTTON
                if (isTestActive && !isUploadTime) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { startUploadProcess() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CAF50),
                            contentColor = Color.White
                        )
                    ) {
                        Text("📸 Upload Answer Sheet Now", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (isTestActive) {
            // WRITING TIME
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "Instructions:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "• Write your answers on paper\n" +
                            "• You have 2.5 hours to complete\n" +
                            "• Make sure your handwriting is clear\n" +
                            "• Upload anytime using 'Upload Now' button\n" +
                            "• When time is up, you'll have 5 minutes to upload via camera\n" +
                            "• DO NOT switch apps or exit - test will terminate",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Essay Topic:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(
                        text = essayTopicText,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Emergency Exit Button
            Spacer(modifier = Modifier.height(24.dp))
            TextButton(
                onClick = onAttemptExit,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Emergency Exit", color = Color.Red)
            }
        } else if (isUploadTime) {
            // UPLOAD TIME
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "UPLOAD ANSWER SHEET",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Take a clear photo using camera\n(No gallery upload allowed)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))

                // CAMERA ONLY UPLOAD BOX
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        .clickable {
                            try {
                                val tempFile = File.createTempFile(
                                    "answer_sheet_${System.currentTimeMillis()}",
                                    ".jpg",
                                    context.filesDir
                                )
                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.provider",
                                    tempFile
                                )
                                tempImageUri = uri
                                cameraLauncher.launch(uri)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        if (imageUri != null) {
                            // SHOW SUCCESS STATE
                            Icon(
                                painter = painterResource(android.R.drawable.checkbox_on_background),
                                contentDescription = "Success",
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "Image Captured!",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4CAF50)
                            )
                        } else {
                            // SHOW CAMERA ICON
                            Icon(
                                painter = painterResource(android.R.drawable.ic_menu_camera),
                                contentDescription = "Camera",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "TAP TO OPEN CAMERA",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Camera only - No gallery access",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // UPLOAD BUTTON
                Button(
                    onClick = { isGrading = true },
                    enabled = !isGrading && imageUri != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isGrading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Uploading...")
                    } else {
                        Text("SUBMIT ANSWER SHEET", fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun FinalTestReviewScreen(navController: NavHostController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.Info,
            contentDescription = "Test Complete",
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Test Successfully Completed!",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Both MCQ and subjective tests are completed.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(24.dp))

        // REVIEW EVALUATION BUTTON
        Button(
            onClick = {
                navController.navigate(Screen.Summary.route + "?type=full_test")
            },
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(50.dp)
        ) {
            Text("Review Evaluation")
        }

        Spacer(modifier = Modifier.height(12.dp))

        // GO TO HOME BUTTON
        Button(
            onClick = {
                navController.navigate(Screen.Home.route + "/Student")
            },
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        ) {
            Text("Go to Home")
        }
    }
}

// Function to create image URI for camera
fun createImageUri(context: Context): Uri {
    val filename = "IMG_${System.currentTimeMillis()}.jpg"
    val contentValues = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, filename)
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES)
    }
    return context.contentResolver.insert(
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
        contentValues
    )!!
}