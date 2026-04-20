package com.example.bulu.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bulu.data.model.Group
import com.example.bulu.data.model.Question
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    // Örnek sorular (Daha sonra JSON'dan veya DB'den yüklenecek)
    private val _questionsList = MutableStateFlow<List<Question>>(listOf(
        Question(1, 9, "İMANIN ŞARTLARI\nALLAH'A İNANMAK\nMELEKLERE İNANMAK\nKİTAPLARA İNANMAK", "İMAN"),
        Question(2, 9, "İSLAM'IN ŞARTLARI\nNAMAZ KILMAK\nORUÇ TUTMAK\nZEKAT VERMEK", "İSLAM")
    ))
    val questionsList: StateFlow<List<Question>> = _questionsList.asStateFlow()

    private var currentQuestionIndex = 0

    init {
        loadQuestion(0)
    }

    fun loadQuestion(index: Int) {
        val list = _questionsList.value
        if (list.isNotEmpty()) {
            currentQuestionIndex = index % list.size
            _uiState.update { it.copy(
                currentQuestion = list[currentQuestionIndex],
                guessedLetters = emptySet(),
                wrongLetters = emptySet(),
                isTimerRunning = false
            ) }
            stopTimer()
        }
    }

    fun addQuestion(unit: Int, text: String, answer: String) {
        val newQuestion = Question(
            id = (_questionsList.value.maxOfOrNull { it.id } ?: 0) + 1,
            unit = unit,
            text = text,
            answer = answer
        )
        _questionsList.update { it + newQuestion }
    }

    fun deleteQuestion(question: Question) {
        _questionsList.update { it - question }
        if (_uiState.value.currentQuestion?.id == question.id) {
            nextQuestion()
        }
    }

    fun nextQuestion() {
        val list = _questionsList.value
        if (list.isNotEmpty()) {
            loadQuestion((currentQuestionIndex + 1) % list.size)
        }
    }

    fun selectGroup(groupId: String) {
        _uiState.update { it.copy(selectedGroupId = groupId) }
    }

    fun guessLetter(char: Char) {
        val currentState = _uiState.value
        val questionText = currentState.currentQuestion?.text?.uppercase() ?: ""
        val normalizedChar = char.uppercaseChar()

        if (currentState.guessedLetters.contains(normalizedChar) || currentState.wrongLetters.contains(normalizedChar)) return

        if (questionText.contains(normalizedChar)) {
            val count = questionText.count { it == normalizedChar }
            updateScore(currentState.selectedGroupId, count * 10)
            _uiState.update { it.copy(guessedLetters = it.guessedLetters + normalizedChar) }
            // TODO: SoundManager.playSuccess()
        } else {
            updateScore(currentState.selectedGroupId, -10)
            _uiState.update { it.copy(wrongLetters = it.wrongLetters + normalizedChar) }
            // TODO: SoundManager.playFail()
        }
    }

    private fun updateScore(groupId: String, points: Int) {
        _uiState.update { state ->
            when (groupId) {
                "A" -> state.copy(groupA = state.groupA.copy(score = state.groupA.score + points))
                "B" -> state.copy(groupB = state.groupB.copy(score = state.groupB.score + points))
                "C" -> state.copy(groupC = state.groupC.copy(score = state.groupC.score + points))
                else -> state
            }
        }
    }

    fun addWarning(groupId: String) {
        _uiState.update { state ->
            val updatedGroup = when (groupId) {
                "A" -> state.groupA
                "B" -> state.groupB
                "C" -> state.groupC
                else -> return@update state
            }.let { 
                val newWarnings = (it.warnings + 1) % 3
                if (it.warnings == 2 && newWarnings == 0) {
                    it.copy(warnings = 0, score = it.score - 50) // 3. uyarıda -50 ceza
                } else {
                    it.copy(warnings = newWarnings)
                }
            }
            
            when (groupId) {
                "A" -> state.copy(groupA = updatedGroup)
                "B" -> state.copy(groupB = updatedGroup)
                "C" -> state.copy(groupC = updatedGroup)
                else -> state
            }
        }
    }

    fun startTimer(seconds: Int) {
        stopTimer()
        _uiState.update { it.copy(timeLeft = seconds, isTimerRunning = true) }
        timerJob = viewModelScope.launch {
            while (_uiState.value.timeLeft > 0) {
                delay(1000)
                _uiState.update { it.copy(timeLeft = it.timeLeft - 1) }
            }
            _uiState.update { it.copy(isTimerRunning = false) }
            // TODO: SoundManager.playTimerEnd()
        }
    }

    fun stopTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(isTimerRunning = false) }
    }

    fun makeShot(targetGroupId: String) {
        val shooterGroupId = _uiState.value.selectedGroupId
        if (shooterGroupId == targetGroupId) return

        // Atış Mantığı: Atışı yapan grup +20, hedef grup -20
        updateScore(shooterGroupId, 20)
        updateScore(targetGroupId, -20)
    }

    fun solveSentence(isCorrect: Boolean) {
        val shooterGroupId = _uiState.value.selectedGroupId
        if (isCorrect) {
            // Excel mantığına göre bonus (Basitleştirilmiş: +100 puan)
            updateScore(shooterGroupId, 100)
            // Tüm harfleri aç
            _uiState.value.currentQuestion?.text?.uppercase()?.filter { it.isLetter() }?.forEach { char ->
                _uiState.update { it.copy(guessedLetters = it.guessedLetters + char) }
            }
        } else {
            updateScore(shooterGroupId, -50)
        }
    }
}
