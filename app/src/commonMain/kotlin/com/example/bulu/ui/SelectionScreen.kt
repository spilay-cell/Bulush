package com.example.bulu.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import com.example.bulu.GameState

import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.style.TextAlign

@Composable
fun SelectionScreen(
    state: GameState,
    onGradeSelected: (String) -> Unit,
    onClassRoomSelected: (com.example.bulu.ClassRoom) -> Unit,
    onUnitSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val uiToDbGrade = mapOf(
        "9. SINIF" to "9.Sınıf",
        "10. SINIF" to "10.Sınıf",
        "11. SINIF" to "11.Sınıf",
        "12. SINIF" to "12.Sınıf"
    )

    val currentSelectedUiGrade = uiToDbGrade.entries.firstOrNull { it.value == state.selectedGrade }?.key

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f))
            .pointerInput(Unit) { detectTapGestures { onDismiss() } },
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .width(600.dp)
                .height(480.dp)
                .pointerInput(Unit) { detectTapGestures { } },
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            shadowElevation = 24.dp
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "SINIF VE ÜNİTE SEÇİMİ",
                    fontWeight = FontWeight.Black,
                    fontSize = 28.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 32.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Grades Column
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "SINIF", 
                            fontSize = 12.sp, 
                            fontWeight = FontWeight.Bold, 
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                        val grades = listOf("9. SINIF", "10. SINIF", "11. SINIF", "12. SINIF")
                        grades.forEach { gradeLabel ->
                            ModernSelectionButton(
                                text = gradeLabel,
                                isSelected = currentSelectedUiGrade == gradeLabel,
                                onClick = { onGradeSelected(uiToDbGrade[gradeLabel] ?: "9.Sınıf") }
                            )
                        }
                    }

                    // Class Room (Şube) Column
                    Column(
                        modifier = Modifier.weight(0.5f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "ŞUBE", 
                            fontSize = 12.sp, 
                            fontWeight = FontWeight.Bold, 
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                        if (state.classRooms.isEmpty()) {
                            Text("Sınıf bulunamadı. Lütfen 'Sınıflar' sekmesinden ekleyin.", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                        } else {
                            // Sınıf listesini kaydırılabilir yapabiliriz veya en son eklenen 5 sınıfı gösterebiliriz
                            // For simplicity, showing a column that scrolls
                            Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                val isGradeSelected = state.selectedGrade != null
                                state.classRooms.forEach { room ->
                                    ModernSelectionButton(
                                        text = room.name,
                                        isSelected = state.selectedClassRoom?.name == room.name,
                                        onClick = { 
                                            onClassRoomSelected(room)
                                        },
                                        disabled = !isGradeSelected
                                    )
                                }
                            }
                        }
                    }

                    // Units Column
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "ÜNİTE", 
                            fontSize = 12.sp, 
                            fontWeight = FontWeight.Bold, 
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                        val units = listOf("1. ÜNİTE", "2. ÜNİTE", "3. ÜNİTE", "4. ÜNİTE", "5. ÜNİTE")
                        val isClassSelected = state.selectedClassRoom != null
                        units.forEach { unitLabel ->
                            ModernSelectionButton(
                                text = unitLabel,
                                isSelected = false,
                                onClick = { 
                                    if (isClassSelected) {
                                        val unitValue = unitLabel.substringBefore(".")
                                        onUnitSelected(unitValue)
                                    }
                                },
                                disabled = !isClassSelected
                            )
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
                
                Text(
                    text = "Buluş 3.1",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun ModernSelectionButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    disabled: Boolean = false
) {
    Surface(
        onClick = onClick,
        enabled = !disabled,
        modifier = Modifier.fillMaxWidth().height(48.dp),
        shape = RoundedCornerShape(16.dp),
        color = if (disabled) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f) else if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, if (disabled) Color.Transparent else if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        shadowElevation = if (isSelected && !disabled) 8.dp else 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = if (disabled) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f) else if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
