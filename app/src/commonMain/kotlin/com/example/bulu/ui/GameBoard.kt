package com.example.bulu.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Surface
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bulu.GameState

@Composable
fun GameBoard(
    state: GameState,
    modifier: Modifier = Modifier
) {
    val phrase = state.currentQuestion?.text?.trim()?.uppercase() ?: "BİR SORU SEÇİN"
    
    // Split into words, then fit words into max 4 lines of ~30 chars each.
    val lines = splitPhraseIntoLines(phrase, maxLines = 4, maxCharsPerLine = 30)
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        for (line in lines) {
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(vertical = 16.dp).fillMaxWidth()
            ) {
                for (char in line) {
                    LetterTile(
                        char = char,
                        isRevealed = state.revealedLetters.contains(char) || !char.isLetter()
                    )
                }
            }
        }
    }
}

@Composable
fun LetterTile(char: Char, isRevealed: Boolean) {
    val isSpace = char == ' '
    
    Surface(
        modifier = Modifier
            .padding(horizontal = 2.dp)
            .size(56.dp, 76.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (isSpace) Color.Transparent 
                else if (isRevealed) MaterialTheme.colorScheme.primaryContainer 
                else MaterialTheme.colorScheme.surfaceVariant,
        border = if (isSpace) null else BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        shadowElevation = if (isSpace) 0.dp else 4.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (!isSpace && isRevealed) {
                Text(
                    text = char.toString(),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

// Logic to wrap words into fixed number of lines
private fun splitPhraseIntoLines(phrase: String, maxLines: Int, maxCharsPerLine: Int): List<String> {
    val words = phrase.split(" ")
    val lines = mutableListOf<String>()
    var currentLine = ""
    
    for (word in words) {
        if (currentLine.isEmpty()) {
            currentLine = word
        } else if (currentLine.length + 1 + word.length <= maxCharsPerLine) {
            currentLine += " $word"
        } else {
            lines.add(currentLine)
            currentLine = word
        }
    }
    if (currentLine.isNotEmpty()) {
        lines.add(currentLine)
    }
    
    // Fill remaining lines with empty if needed, or cut if overflow (should be handled by careful question lengths)
    return lines.take(maxLines)
}
