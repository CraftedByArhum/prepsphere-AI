package com.example.prepsphereai.mocktest

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope // Added for viewModelScope
import com.example.prepsphereai.util.loadMcqsFromAssets
import kotlinx.coroutines.Dispatchers // Added for IO dispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch // Added for launch
import kotlinx.coroutines.withContext // Added for background work
import org.json.JSONObject // Added for JSON parsing
import java.io.OutputStreamWriter // Added for network
import java.net.HttpURLConnection // Added for network
import java.net.URL // Added for network

// Data class to hold all the information our UI needs to display
data class TestUiState(
    val questions: List<Question> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val selectedAnswer: String? = null,
    val isAnswerCorrect: Boolean? = null,
    val score: Int = 0,
    val isTestOver: Boolean = false
) {
    val currentQuestion: Question?
        get() = questions.getOrNull(currentQuestionIndex)

    val totalQuestions: Int
        get() = questions.size
}

class TestViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(TestUiState())
    val uiState = _uiState.asStateFlow()

    // NEW: State to store the dynamic essay score received from Render
    private val _essayScore = MutableStateFlow(0)
    val essayScore = _essayScore.asStateFlow()

    init {
        loadQuestions()
    }

    private fun loadQuestions() {
        // This is our dynamic data source.
        // In the future, you can load these questions from Firebase.
        val sampleQuestions = listOf(
            Question(
                1,
                "What is the supreme law of Pakistan?",
                listOf("The Constitution", "The Penal Code", "The Civil Code", "Sharia Law"),
                "The Constitution"
            ),
            Question(
                2,
                "Who is the national poet of Pakistan?",
                listOf("Hafeez Jalandhari", "Faiz Ahmed Faiz", "Allama Iqbal", "Mirza Ghalib"),
                "Allama Iqbal"
            ),
            Question(
                3,
                "Which is the largest city in Pakistan by population?",
                listOf("Lahore", "Faisalabad", "Rawalpindi", "Karachi"),
                "Karachi"
            ),
            Question(
                4,
                "What is the official currency of Pakistan?",
                listOf("Riyal", "Rupee", "Taka", "Dirham"),
                "Rupee"
            ),
            Question(
                5,
                "When did Pakistan win the Cricket World Cup?",
                listOf("1992", "1996", "1999", "2007"),
                "1992"
            )
        )

        val context = getApplication<Application>().applicationContext
        val allQuestions = loadMcqsFromAssets(context)

        val random20Questions = allQuestions
            .shuffled()
            .take(20)

        _uiState.value = TestUiState(questions = random20Questions)
    }

    fun selectAnswer(answer: String) {
        val currentState = _uiState.value
        val isCorrect = currentState.currentQuestion?.correctAnswer == answer

        _uiState.update {
            it.copy(
                selectedAnswer = answer,
                isAnswerCorrect = isCorrect,
                score = if (isCorrect) it.score + 1 else it.score
            )
        }
    }

    fun nextQuestion() {
        val currentState = _uiState.value
        if (currentState.currentQuestionIndex < currentState.questions.size - 1) {
            _uiState.update {
                it.copy(
                    currentQuestionIndex = it.currentQuestionIndex + 1,
                    selectedAnswer = null,
                    isAnswerCorrect = null
                )
            }
        } else {
            // Test is over
            _uiState.update { it.copy(isTestOver = true) }
        }
    }

    // =========================================================================
    //  NEW AI MODEL LOGIC STARTS HERE
    // =========================================================================

    fun gradeEssayOnServer(combinedText: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            // This calls the background function to get the actual mark
            val dynamicScore = sendToApi(combinedText)

            if (dynamicScore != -1) {
                // Success: Add the essay score to the existing MCQ score
                _uiState.update { it.copy(score = it.score + dynamicScore) }
                _essayScore.value = dynamicScore
                onResult(true)
            } else {
                // Failure: Network error or server issue
                onResult(false)
            }
        }
    }

    private suspend fun sendToApi(content: String): Int {
        return withContext(Dispatchers.IO) {
            try {
                // 1. Connect to your specific Render Endpoint
                val url = URL("https://automated-essay-assessment-5k2f.onrender.com/evaluate")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json; utf-8")
                conn.setRequestProperty("Accept", "application/json")
                conn.doOutput = true

                // 2. Create the JSON body: {"content": "$Question$Answer"}
                val jsonInputString = JSONObject().apply {
                    put("content", content)
                }.toString()

                // 3. Send the data
                OutputStreamWriter(conn.outputStream).use { os ->
                    os.write(jsonInputString)
                    os.flush()
                }

                // 4. Read the response
                val responseCode = conn.responseCode
                if (responseCode == 200) {
                    val response = conn.inputStream.bufferedReader().use { it.readText() }

                    // 5. Parse the dynamic mark: {"mark": 92}
                    val jsonResponse = JSONObject(response)
                    return@withContext jsonResponse.getInt("mark")
                } else {
                    return@withContext -1
                }
            } catch (e: Exception) {
                e.printStackTrace()
                return@withContext -1
            }
        }
    }
}