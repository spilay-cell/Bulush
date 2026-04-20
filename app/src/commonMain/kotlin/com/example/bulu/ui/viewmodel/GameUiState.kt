package com.example.bulu.ui.viewmodel

import com.example.bulu.data.model.Group
import com.example.bulu.data.model.Question

data class GameUiState(
    val currentQuestion: Question? = null,
    val guessedLetters: Set<Char> = emptySet(),
    val wrongLetters: Set<Char> = emptySet(),
    val groupA: Group = Group("A", "A Grubu"),
    val groupB: Group = Group("B", "B Grubu"),
    val groupC: Group = Group("C", "C Grubu"),
    val timeLeft: Int = 60,
    val isTimerRunning: Boolean = false,
    val selectedGroupId: String = "A",
    val message: String = ""
)
