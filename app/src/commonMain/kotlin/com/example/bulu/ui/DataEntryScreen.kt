 package com.example.bulu.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.Alignment
import androidx.compose.ui.input.key.*
import androidx.compose.ui.focus.*
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.isShiftPressed
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import com.example.bulu.GameViewModel
import com.example.bulu.QuestionsRepository
import com.example.bulu.Question

@Composable
fun DataEntryScreen(
    grade: String,
    viewModel: GameViewModel
) {
    val questions by QuestionsRepository.questionsDb.collectAsState()
    val gradeQuestions = questions[grade] ?: emptyList()
    
    // We maintain a list of 150 configurable rows as standard.
    val rowCount = 150
    
    val focusManager = LocalFocusManager.current
    val clipboardManager = LocalClipboardManager.current
    
    var selectedIndices by remember { mutableStateOf(setOf<Int>()) }
    var lastSelectedIndex by remember { mutableStateOf<Int?>(null) }
    
    var selectedUnitTab by remember { mutableStateOf("1") }
    var warningMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(warningMessage) {
        if (warningMessage != null) {
            kotlinx.coroutines.delay(3000)
            warningMessage = null
        }
    }

    LaunchedEffect(selectedUnitTab) {
        QuestionsRepository.compactUnitQuestions(grade, selectedUnitTab)
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        if (selectedIndices.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "${selectedIndices.size} satır seçildi", 
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(Modifier.weight(1f))
                    Button(
                        onClick = {
                            val textToCopy = selectedIndices.sorted().joinToString("\n") { idx ->
                                val qId = "${selectedUnitTab}_$idx"
                                val q = gradeQuestions.find { it.id == qId } ?: gradeQuestions.find { it.id == idx.toString() && it.unit == selectedUnitTab }
                                "${q?.unit ?: ""} - ${q?.text ?: ""}"
                            }
                            clipboardManager.setText(AnnotatedString(textToCopy))
                            selectedIndices = emptySet()
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("KOPYALA")
                    }
                    Button(
                        onClick = {
                            selectedIndices.forEach { idx ->
                                QuestionsRepository.updateQuestion(grade, "${selectedUnitTab}_$idx", selectedUnitTab, "")
                            }
                            QuestionsRepository.compactUnitQuestions(grade, selectedUnitTab)
                            selectedIndices = emptySet()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("SİL", color = Color.White)
                    }
                    IconButton(onClick = { selectedIndices = emptySet() }) {
                        Icon(Icons.Default.Close, contentDescription = "Kapat", tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${grade.uppercase()} - METİN GİRİŞİ", 
                fontSize = 24.sp, 
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
            Button(
                onClick = {
                    (0 until rowCount).forEach { i ->
                        QuestionsRepository.updateQuestion(grade, "${selectedUnitTab}_$i", selectedUnitTab, "")
                    }
                    QuestionsRepository.compactUnitQuestions(grade, selectedUnitTab)
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("TÜMÜNÜ SİL", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (1..5).forEach { unit ->
                val isSelected = selectedUnitTab == unit.toString()
                Button(
                    onClick = { 
                        selectedUnitTab = unit.toString() 
                        selectedIndices = emptySet()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("$unit. Ünite", fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Normal)
                }
            }
        }
        
        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Soru No", modifier = Modifier.width(32.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Metin gir", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        
        LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(count = rowCount, key = { "${selectedUnitTab}_$it" }) { index ->
                val qId = "${selectedUnitTab}_$index"
                // Match either new ID format or fallback to match old format
                val existingQ = gradeQuestions.find { it.id == qId } ?: gradeQuestions.find { it.id == index.toString() && it.unit == selectedUnitTab }
                
                var questionText by remember { mutableStateOf(androidx.compose.ui.text.input.TextFieldValue(existingQ?.text ?: "")) }
                
                LaunchedEffect(existingQ?.text) {
                    if (existingQ?.text != null && questionText.text != existingQ.text) {
                        questionText = questionText.copy(text = existingQ.text)
                    } else if (existingQ == null && questionText.text.isNotEmpty()) {
                        questionText = questionText.copy(text = "")
                    }
                }
                
                val onUpdate = {
                    QuestionsRepository.updateQuestion(
                        grade = grade,
                        id = qId,
                        unit = selectedUnitTab,
                        text = questionText.text
                    )
                }

                val isSelected = selectedIndices.contains(index)
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) 
                            else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Satır Numarası / Seçim Alanı
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary 
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .pointerInput(index) {
                                awaitPointerEventScope {
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        if (event.type == PointerEventType.Press) {
                                            val isShift = event.keyboardModifiers.isShiftPressed
                                            if (isShift && lastSelectedIndex != null) {
                                                val start = minOf(lastSelectedIndex!!, index)
                                                val end = maxOf(lastSelectedIndex!!, index)
                                                selectedIndices = selectedIndices + (start..end).toSet()
                                            } else {
                                                selectedIndices = if (isSelected) selectedIndices - index else selectedIndices + index
                                                lastSelectedIndex = index
                                            }
                                        }
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (index + 1).toString(),
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    // Only Question Text Field is left

                    BasicTextField(
                        value = questionText,
                        onValueChange = { newValue -> 
                            val newText = newValue.text
                            
                            // Sequential check: Find first empty row above
                            if (newText.isNotEmpty() && newText != existingQ?.text) {
                                var firstEmptyIdx = -1
                                for (i in 0 until index) {
                                    val qIdAbove = "${selectedUnitTab}_$i"
                                    val qAbove = gradeQuestions.find { it.id == qIdAbove } ?: gradeQuestions.find { it.id == i.toString() && it.unit == selectedUnitTab }
                                    if (qAbove == null || qAbove.text.isEmpty()) {
                                        firstEmptyIdx = i
                                        break
                                    }
                                }

                                if (firstEmptyIdx != -1) {
                                    // Move to top empty row
                                    QuestionsRepository.updateQuestion(grade, "${selectedUnitTab}_$firstEmptyIdx", selectedUnitTab, newText)
                                    warningMessage = "Lütfen boşluk bırakmadan sırayla doldurun! Metin ${firstEmptyIdx + 1}. satıra taşındı."
                                    // Clear current row if we are just starting to type
                                    if (existingQ == null || existingQ.text.isEmpty()) {
                                        questionText = androidx.compose.ui.text.input.TextFieldValue("")
                                        onUpdate()
                                    }
                                    return@BasicTextField
                                }
                            }

                            // Toplu yapıştırma kontrolü
                            if (newText.contains("\n") && newText.length - questionText.text.length > 5 && newText.split("\n", "\r\n").size > 1) {
                                var lines = newText.split("\n", "\r\n").map { it.trim() }.filter { it.isNotEmpty() }
                                
                                // Paste into first available empty row
                                var startIdx = index
                                for (i in 0 until index) {
                                    val qIdAbove = "${selectedUnitTab}_$i"
                                    val qAbove = gradeQuestions.find { it.id == qIdAbove } ?: gradeQuestions.find { it.id == i.toString() && it.unit == selectedUnitTab }
                                    if (qAbove == null || qAbove.text.isEmpty()) {
                                        startIdx = i
                                        warningMessage = "Boşluklar otomatik kapatıldı!"
                                        break
                                    }
                                }

                                lines.forEachIndexed { offset, line ->
                                    val targetIndex = startIdx + offset
                                    if (targetIndex < rowCount) {
                                        QuestionsRepository.updateQuestion(grade, "${selectedUnitTab}_$targetIndex", selectedUnitTab, line)
                                    }
                                }
                                questionText = androidx.compose.ui.text.input.TextFieldValue("")
                            } else {
                                questionText = newValue 
                                onUpdate()
                            }
                        },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium),
                        modifier = Modifier.weight(1f)
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .onPreviewKeyEvent { keyEvent ->
                                if (keyEvent.type == KeyEventType.KeyDown) {
                                    if (keyEvent.isShiftPressed) return@onPreviewKeyEvent false
                                    when (keyEvent.key) {
                                        Key.Enter, Key.DirectionDown -> {
                                            focusManager.moveFocus(FocusDirection.Down)
                                            true
                                        }
                                        Key.DirectionUp -> {
                                            focusManager.moveFocus(FocusDirection.Up)
                                            true
                                        }
                                        Key.DirectionRight -> {
                                            if (questionText.selection.start == questionText.text.length && questionText.selection.end == questionText.text.length) {
                                                focusManager.moveFocus(FocusDirection.Right)
                                                true
                                            } else false
                                        }
                                        Key.DirectionLeft -> {
                                            if (questionText.selection.start == 0 && questionText.selection.end == 0) {
                                                focusManager.moveFocus(FocusDirection.Left)
                                                true
                                            } else false
                                        }
                                        else -> false
                                    }
                                } else false
                            }
                    )
                }
            }
        }
        }
        
        // Warning Overlay
        androidx.compose.animation.AnimatedVisibility(
            visible = warningMessage != null,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 32.dp),
            enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.slideInVertically(initialOffsetY = { it }),
            exit = androidx.compose.animation.fadeOut() + androidx.compose.animation.slideOutVertically(targetOffsetY = { it })
        ) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                shape = RoundedCornerShape(12.dp),
                shadowElevation = 8.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("⚠️", fontSize = 20.sp)
                    Text(text = warningMessage ?: "", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

