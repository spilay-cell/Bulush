package com.example.bulu.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bulu.ui.viewmodel.GameViewModel
import com.example.bulu.data.model.Group

@Composable
fun GameScreen(viewModel: GameViewModel, onOpenManagement: () -> Unit) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Üst Kısım: Sayaç ve Başlık
        HeaderSection(uiState.timeLeft, uiState.isTimerRunning, onOpenManagement)

        Spacer(modifier = Modifier.height(16.dp))

        // Orta Kısım: Soru Alanı (4 Satır)
        QuestionArea(
            text = uiState.currentQuestion?.text ?: "",
            guessedLetters = uiState.guessedLetters
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Alt Kısım: Puan Tabloları ve Klavye
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            ScoreBoard(uiState.groupA, uiState.selectedGroupId == "A", onSelect = { viewModel.selectGroup("A") }, onWarning = { viewModel.addWarning("A") })
            ScoreBoard(uiState.groupB, uiState.selectedGroupId == "B", onSelect = { viewModel.selectGroup("B") }, onWarning = { viewModel.addWarning("B") })
            ScoreBoard(uiState.groupC, uiState.selectedGroupId == "C", onSelect = { viewModel.selectGroup("C") }, onWarning = { viewModel.addWarning("C") })
        }

        Spacer(modifier = Modifier.height(16.dp))

        TurkishKeyboard(
            guessedLetters = uiState.guessedLetters,
            wrongLetters = uiState.wrongLetters,
            onLetterClick = { viewModel.guessLetter(it) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Kontrol Butonları
        ActionButtons(
            onStartTimer = { viewModel.startTimer(60) },
            onNextQuestion = { viewModel.nextQuestion() },
            onSolveCorrect = { viewModel.solveSentence(true) },
            onSolveWrong = { viewModel.solveSentence(false) }
        )
    }
}

@Composable
fun HeaderSection(timeLeft: Int, isRunning: Boolean, onOpenManagement: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        IconButton(onClick = onOpenManagement) {
            Icon(Icons.Default.Settings, contentDescription = "Yönetim")
        }
        Text(
            text = "SÜRE: $timeLeft",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = if (timeLeft < 10) Color.Red else Color.Black,
            modifier = Modifier.padding(8.dp)
        )
        if (isRunning) {
            CircularProgressIndicator(modifier = Modifier.size(24.dp))
        } else {
            Spacer(modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
fun QuestionArea(text: String, guessedLetters: Set<Char>) {
    val lines = text.split("\n")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFEFEFEF), RoundedCornerShape(8.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        lines.forEach { line ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                line.forEach { char ->
                    LetterBox(
                        char = char,
                        isRevealed = guessedLetters.contains(char.uppercaseChar()) || !char.isLetter()
                    )
                }
            }
        }
    }
}

@Composable
fun LetterBox(char: Char, isRevealed: Boolean) {
    Box(
        modifier = Modifier
            .padding(2.dp)
            .size(30.dp, 40.dp)
            .background(
                if (!char.isLetter()) Color.Transparent else if (isRevealed) Color.White else Color.DarkGray,
                RoundedCornerShape(4.dp)
            )
            .border(1.dp, Color.Gray, RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (isRevealed) {
            Text(
                text = char.toString(),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ScoreBoard(group: Group, isSelected: Boolean, onSelect: () -> Unit, onWarning: () -> Unit) {
    Card(
        modifier = Modifier
            .width(110.dp)
            .clickable { onSelect() }
            .border(if (isSelected) 4.dp else 0.dp, Color.Blue, RoundedCornerShape(8.dp)),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(group.name, fontWeight = FontWeight.Bold)
            Text("${group.score} P", fontSize = 24.sp, color = Color.Blue)
            Row {
                repeat(group.warnings) {
                    Text("⚠️", fontSize = 12.sp)
                }
            }
            Button(onClick = onWarning, colors = ButtonDefaults.buttonColors(containerColor = Color.Red), contentPadding = PaddingValues(0.dp)) {
                Text("UYARI", fontSize = 10.sp)
            }
        }
    }
}

@Composable
fun TurkishKeyboard(guessedLetters: Set<Char>, wrongLetters: Set<Char>, onLetterClick: (Char) -> Unit) {
    val letters = "ABCÇDEFGĞHIİJKLMNOÖPRSŞTUÜVYZ".toCharArray()
    
    LazyVerticalGrid(
        columns = GridCells.Adaptive(40.dp),
        modifier = Modifier.height(150.dp)
    ) {
        items(letters.toList()) { char ->
            val isGuessed = guessedLetters.contains(char)
            val isWrong = wrongLetters.contains(char)
            
            Button(
                onClick = { onLetterClick(char) },
                enabled = !isGuessed && !isWrong,
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        isGuessed -> Color.Green
                        isWrong -> Color.Red
                        else -> MaterialTheme.colorScheme.primary
                    }
                ),
                modifier = Modifier.padding(2.dp).size(40.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(char.toString(), fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun ActionButtons(onStartTimer: () -> Unit, onNextQuestion: () -> Unit, onSolveCorrect: () -> Unit, onSolveWrong: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Button(onClick = onStartTimer) { Text("SÜRE BAŞLAT") }
        Button(onClick = onNextQuestion) { Text("YENİ SORU") }
        Button(onClick = onSolveCorrect, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))) { Text("D") }
        Button(onClick = onSolveWrong, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336))) { Text("Y") }
    }
}
