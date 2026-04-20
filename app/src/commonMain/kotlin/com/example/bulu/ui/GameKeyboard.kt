package com.example.bulu.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Alignment
import androidx.compose.material3.Surface
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInWindow
import com.example.bulu.GameState
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.text.font.FontFamily

@Composable
fun GameKeyboard(
    state: GameState,
    onGuess: (Char, Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val alphabetRows = listOf(
        listOf('A', 'B', 'C', 'Ç', 'D', 'E', 'F', 'G', 'Ğ', 'H', 'I', 'İ', 'J', 'K', 'L'),
        listOf('M', 'N', 'O', 'Ö', 'P', 'R', 'S', 'Ş', 'T', 'U', 'Ü', 'V', 'Y', 'Z')
    )

    Column(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (row in alphabetRows) {
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val spacerWeight = (15 - row.size) / 2f
                if (spacerWeight > 0) {
                    Spacer(modifier = Modifier.weight(spacerWeight))
                }
                for (char in row) {
                    val isRevealed = state.revealedLetters.contains(char)
                    val isWrong = state.wrongLetters.contains(char)
                    
                    val isKeyEnabled = !isRevealed && !isWrong && state.isQuestionActive
                    
                    val buttonColor = when {
                        isRevealed -> ColorCorrect
                        isWrong -> ColorIncorrect
                        else -> if (state.isQuestionActive) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
                    }
                    val contentColor = when {
                        isRevealed || isWrong -> Color.White
                        else -> if (state.isQuestionActive) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                    }

                    var keyBounds by remember { mutableStateOf(Rect.Zero) }

                    Surface(
                        onClick = { 
                            val centerX = keyBounds.left + keyBounds.width / 2f
                            val centerY = keyBounds.top + keyBounds.height / 2f
                            onGuess(char, centerX, centerY) 
                        },
                        enabled = isKeyEnabled,
                        shape = RoundedCornerShape(8.dp),
                        color = buttonColor,
                        modifier = Modifier
                            .padding(horizontal = 2.dp)
                            .fillMaxHeight()
                            .weight(1f)
                            .onGloballyPositioned { coords ->
                                keyBounds = coords.boundsInWindow()
                            },
                        border = if (!isRevealed && !isWrong) BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)) else null,
                        shadowElevation = if (!isRevealed && !isWrong) 2.dp else 0.dp
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = char.toString(),
                                fontSize = 24.sp,
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Black,
                                color = contentColor
                            )
                        }
                    }
                }
                if (spacerWeight > 0) {
                    Spacer(modifier = Modifier.weight(spacerWeight))
                }
            }
        }
    }
}
