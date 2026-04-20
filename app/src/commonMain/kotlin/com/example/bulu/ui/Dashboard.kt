package com.example.bulu.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bulu.GameGroup
import com.example.bulu.GameState
import com.example.bulu.GameViewModel
import com.example.bulu.QuestionsRepository
import com.example.bulu.Question
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.basicMarquee
import androidx.compose.ui.graphics.Brush
import androidx.compose.animation.core.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.clickable
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.graphicsLayer

@Composable
fun Dashboard(
    state: GameState,
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val totalQuestions = QuestionsRepository.getQuestionsForGrade(state.selectedGrade ?: "").filter { it.unit == state.selectedUnit }.size
    val selectionComplete = state.selectedUnit != null && state.selectedClassRoom != null
    
    Row(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .padding(top = 0.dp, start = 12.dp, end = 12.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ================== LEFT PANEL (Actions & Status) ==================
        Column(
            modifier = Modifier.weight(3f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Aksiyon Butonları
            Surface(
                modifier = Modifier.fillMaxWidth().weight(1.2f),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                shadowElevation = 6.dp
            ) {
                Row(modifier = Modifier.padding(12.dp).fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimerButton(
                        state = state,
                        viewModel = viewModel,
                        modifier = Modifier.weight(1f),
                        enabled = selectionComplete
                    )
                    ActionButton(
                        text = "BAŞLA",
                        bgColor = MaterialTheme.colorScheme.secondary,
                        onClick = { viewModel.startGame() },
                        modifier = Modifier.weight(1f),
                        enabled = state.selectedUnit != null && state.selectedClassRoom != null
                    )
                    ActionButton(
                        text = "CEVAP",
                        bgColor = MaterialTheme.colorScheme.secondary,
                        onClick = { viewModel.revealAll() },
                        modifier = Modifier.weight(1f),
                        enabled = state.isQuestionActive
                    )
                }
            }

            // Seçim ve Bilgilendirme Bölümü (Modern Surface)
            Surface(
                modifier = Modifier.fillMaxWidth().weight(1.7f),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(12.dp).fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Sol Buton Sütunu
                    Column(
                        modifier = Modifier.weight(1.5f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Sıradaki Soru Butonu
                        ActionButton(
                            text = "SIRADAKİ SORU",
                            bgColor = MaterialTheme.colorScheme.secondary,
                            onClick = { viewModel.nextQuestion() },
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            enabled = selectionComplete
                        )

                        // Yarışmayı Bitir Butonu
                        Button(
                            onClick = { viewModel.endMatch() },
                            enabled = selectionComplete,
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary, 
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("YARIŞMAYI BİTİR", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                        }
                    }

                    // Bilgi Kutuları
                    Row(
                        modifier = Modifier.weight(2.4f).fillMaxHeight(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InfoButton(
                            label = "SINIF", 
                            value = state.selectedGrade?.filter { it.isDigit() }?.let { "$it." } ?: "", 
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                        InfoButton(
                            label = "ÜNİTE", 
                            value = state.selectedUnit?.let { "$it." } ?: "", 
                            modifier = Modifier.weight(0.7f).fillMaxHeight()
                        )
                        InfoButton(
                            label = "SORU", 
                            value = if (state.currentQuestion != null) "${state.currentQuestionIndex + 1}." else "", 
                            modifier = Modifier.weight(0.7f).fillMaxHeight()
                        )
                    }
                }
            }
            
            // Ceza ve Uyarı Paneli (Revize Edilmiş Bitişik Tasarım)
            Surface(
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp).fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(3) { index ->
                        val groupLetter = when(index) { 0 -> "A" 1 -> "B" else -> "C" }
                        val warningCount = state.groups.getOrNull(index)?.warnings ?: 0
                        
                        // Tek bir birleşik "Oval Köşeli Dikdörtgen" Konteyner
                        Surface(
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.tertiary,
                            border = BorderStroke(2.dp, MaterialTheme.colorScheme.tertiary),
                            onClick = { viewModel.addWarning(index) },
                            enabled = selectionComplete
                        ) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                // Sol Kısım (Harf Butonu Görünümlü)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = groupLetter,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                                
                                // Sağ Kısım (Sayı Penceresi - Oval Beyaz Alan)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .padding(4.dp)
                                        .background(Color.White, RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = warningCount.toString(),
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (warningCount > 0) MaterialTheme.colorScheme.tertiary else Color.LightGray
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ================== RIGHT PANEL (Groups & Gameplay) ==================
        Surface(
            modifier = Modifier.weight(7.5f),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            shadowElevation = 4.dp
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Secondary Actions Row (MILIMETRIK HIZALAMA)
                Row(
                    modifier = Modifier.fillMaxWidth().height(48.dp), 
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Sınıf - Ünite Seç Butonu (D-Y-A butonlarının üstünde)
                    ActionButton(
                        text = "SINIF - ÜNİTE SEÇ",
                        bgColor = MaterialTheme.colorScheme.primary,
                        onClick = { viewModel.navigate("Seçim Ekranı") },
                        modifier = Modifier.weight(2f).fillMaxHeight(),
                        enabled = true
                    )
                    
                    // Atış Butonları (Grid'in başladığı ve bittiği yerde, weight 6.5f)
                    Row(
                        modifier = Modifier.weight(6.5f).fillMaxHeight(), 
                        horizontalArrangement = Arrangement.spacedBy(24.dp) 
                    ) {
                        ModernAttackButton("A", { viewModel.startAttack(state.activeGroupIndex, 0) }, Modifier.weight(1f), enabled = selectionComplete && state.activeGroupIndex != 0)
                        ModernAttackButton("B", { viewModel.startAttack(state.activeGroupIndex, 1) }, Modifier.weight(1f), enabled = selectionComplete && state.activeGroupIndex != 1)
                        ModernAttackButton("C", { viewModel.startAttack(state.activeGroupIndex, 2) }, Modifier.weight(1f), enabled = selectionComplete && state.activeGroupIndex != 2)
                    }

                    // En sağda Toplam Puan butonu (weight 1.5f - Skor kutuları genişliği ile tam uyumlu)
                    Button(
                        onClick = { viewModel.commitTpPuan() },
                        enabled = selectionComplete,
                        modifier = Modifier.weight(1.5f).fillMaxHeight(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("TOPLAM PUAN", fontWeight = FontWeight.Bold, fontSize = 20.sp, textAlign = TextAlign.Center)
                    }
                }

                // Group Rows
                Column(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.groups.forEachIndexed { index, group ->
                        GroupRow(
                            groupIndex = index,
                            group = group,
                            isActive = index == state.activeGroupIndex,
                            onCorrect = { viewModel.calculateScore(index, true) },
                            onWrong = { viewModel.calculateScore(index, false) },
                            isQuestionActive = state.isQuestionActive,
                            onToggleCrossedOut = { 
                                // Sadece C grubuna (index 2) çift tıklanınca C grup devre dışı/aktif kalsın
                                if (index == 2) {
                                    viewModel.toggleGroupCrossedOut(index) 
                                }
                            },
                            onTotalScoreClick = { viewModel.setQuestionActive(false) },
                            enabled = selectionComplete,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // PENDING ATTACK MESSAGE (Fragmented Button Style)
                if (state.pendingAttack != null || state.attackNotification != null) {
                    val isPending = state.pendingAttack != null
                    val srcName = when {
                        state.pendingAttack != null -> state.groups.getOrNull(state.pendingAttack!!.sourceGroupIndex)?.name?.uppercase() ?: ""
                        state.attackNotification != null -> state.groups.getOrNull(state.attackNotification!!.sourceGroupIndex)?.name?.uppercase() ?: ""
                        else -> ""
                    }
                    val tgtName = when {
                        state.pendingAttack != null -> state.groups.getOrNull(state.pendingAttack!!.targetGroupIndex)?.name?.uppercase() ?: ""
                        state.attackNotification != null -> state.groups.getOrNull(state.attackNotification!!.targetGroupIndex)?.name?.uppercase() ?: ""
                        else -> ""
                    }
                    
                    Surface(
                        modifier = Modifier.padding(vertical = 4.dp).fillMaxWidth().height(60.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp).fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Dart İkonu
                            Text("🎯", fontSize = 26.sp)

                            Text(
                                text = "ATIŞ BAŞLADI:", 
                                fontSize = 17.sp, 
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )

                                // Kaynak Grup Düğmesi
                                Surface(
                                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f))
                                ) {
                                    Text(
                                        text = "\"$srcName GRUBU\"",
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }

                                // İnce Ok
                                Text("→", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)

                                // Hedef Grup Düğmesi
                                Surface(
                                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f))
                                ) {
                                    Text(
                                        text = "\"$tgtName GRUBUNA\"",
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }

                                // Çift Ok
                                Text("⇒", fontSize = 24.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)

                                if (isPending) {
                                    // Bir Harf Seçin Düğmesi
                                    Surface(
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.wrapContentWidth()
                                    ) {
                                        Text(
                                            text = "BİR HARF SEÇİN",
                                            color = Color.White,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                        )
                                    }
                                } else if (state.attackNotification != null) {
                                    // Atış Sonucu Düğmesi
                                    val success = state.attackNotification.isSuccess
                                    Surface(
                                        color = if (success) Color(0xFF2E7D32) else Color(0xFFC62828),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.wrapContentWidth(),
                                        shadowElevation = 4.dp
                                    ) {
                                        Text(
                                            text = if (success) "ATIŞ BAŞARILI" else "ATIŞ BAŞARISIZ",
                                            color = Color.White,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.weight(1f))
                                
                                if (isPending) {
                                    Surface(
                                        onClick = { viewModel.cancelAttack() },
                                        color = MaterialTheme.colorScheme.error,
                                        shape = RoundedCornerShape(8.dp),
                                        shadowElevation = 6.dp,
                                        modifier = Modifier.wrapContentWidth()
                                    ) {
                                        Text(
                                            text = "İPTAL", 
                                            color = Color.White, 
                                            fontWeight = FontWeight.Black, 
                                            fontSize = 20.sp,
                                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                        }
                    }
                }
            }
        }
    }

    if (state.showEndMatchConfirmation) {
        AlertDialog(
            onDismissRequest = { viewModel.cancelEndMatch() },
            title = { 
                Text(
                    "Yarışmayı Bitir", 
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                ) 
            },
            text = { Text("Yarışmayı sonlandırmak ve raporu kaydetmek istiyor musunuz?", fontSize = 16.sp) },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmEndMatch() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                ) {
                    Text("EVET", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { viewModel.cancelEndMatch() }) {
                    Text("HAYIR", fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
fun ActionButton(
    text: String,
    bgColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxHeight(),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = bgColor,
            disabledContainerColor = bgColor.copy(alpha = 0.3f),
            disabledContentColor = Color.White.copy(alpha = 0.5f)
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(text, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
    }
}

@Composable
fun InfoItem(label: String, value: String) {
    Column {
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun ModernAttackButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxHeight(),
        shape = RoundedCornerShape(8.dp),
        color = if (enabled) MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f),
        border = BorderStroke(1.dp, if (enabled) MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                "ATIŞ $text", 
                fontSize = 20.sp, 
                fontWeight = FontWeight.Bold, 
                color = if (enabled) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GroupRow(
    groupIndex: Int,
    group: GameGroup,
    isActive: Boolean,
    onCorrect: () -> Unit,
    onWrong: () -> Unit,
    isQuestionActive: Boolean,
    onToggleCrossedOut: () -> Unit,
    onTotalScoreClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val groupLetter = when(groupIndex) {
        0 -> "A"
        1 -> "B"
        else -> "C"
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // [D] [Letter] [Y]
        Row(
            modifier = Modifier.weight(2f).fillMaxHeight(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleDYButton("D", ColorCorrect, onCorrect, Modifier.weight(1f).fillMaxHeight(), enabled = isActive && isQuestionActive)
            
            Surface(
                modifier = Modifier
                    .weight(1f).fillMaxHeight()
                    .combinedClickable(
                        enabled = enabled,
                        onClick = {}, 
                        onDoubleClick = onToggleCrossedOut
                    ),
                shape = RoundedCornerShape(12.dp),
                color = when {
                    !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                    isActive -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    2.dp, 
                    when {
                        !enabled -> MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
                        isActive -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.outline
                    }
                ),
                shadowElevation = if (isActive && enabled) 8.dp else 0.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        groupLetter, 
                        fontSize = 26.sp, 
                        fontWeight = FontWeight.Black,
                        color = when {
                            !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                            isActive -> MaterialTheme.colorScheme.onPrimary
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                    )
                    if (group.isCrossedOut) {
                         androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                            drawLine(Color.Red, androidx.compose.ui.geometry.Offset.Zero, androidx.compose.ui.geometry.Offset(size.width, size.height), 3.dp.toPx())
                            drawLine(Color.Red, androidx.compose.ui.geometry.Offset(size.width, 0f), androidx.compose.ui.geometry.Offset(0f, size.height), 3.dp.toPx())
                        }
                    }
                }
            }
            
            CircleDYButton("Y", ColorIncorrect, onWrong, Modifier.weight(1f).fillMaxHeight(), enabled = isActive && isQuestionActive)
        }

        // GRID
        Row(
            modifier = Modifier.weight(6.5f).fillMaxHeight().clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.background),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            repeat(13) { i ->
                val points = if (group.isCrossedOut) 0 else group.roundHistory.getOrNull(i)
                val isLatest = i == group.roundHistory.size - 1
                
                val pulseScale by animateFloatAsState(
                    targetValue = if (isLatest && (points == com.example.bulu.GameViewModel.SC_D || points == com.example.bulu.GameViewModel.SC_Y)) 1.1f else 1.0f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(800, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    )
                )

                val cellBgColor = when {
                    isActive && i == group.roundHistory.size && !group.isCrossedOut -> MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                    points == com.example.bulu.GameViewModel.SC_D -> ColorCorrect
                    points == com.example.bulu.GameViewModel.SC_Y -> ColorIncorrect
                    points != null -> Color(0xFFDDEBFA) 
                    else -> Color.Transparent
                }

                val borderStroke = when {
                    points == com.example.bulu.GameViewModel.SC_D -> BorderStroke(2.dp, Color.White.copy(alpha = 0.5f))
                    points == com.example.bulu.GameViewModel.SC_Y -> BorderStroke(2.dp, Color.White.copy(alpha = 0.5f))
                    else -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                }

                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight()
                        .padding(2.dp)
                        .graphicsLayer(scaleX = pulseScale, scaleY = pulseScale)
                        .clip(RoundedCornerShape(6.dp))
                        .background(cellBgColor)
                        .border(borderStroke, RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (points != null || group.isCrossedOut) {
                        val p = points ?: 0
                        val textStr = when (p) {
                            com.example.bulu.GameViewModel.SC_PAS -> "Pas"
                            com.example.bulu.GameViewModel.SC_D -> "D"
                            com.example.bulu.GameViewModel.SC_Y -> "Y"
                            else -> p.toString()
                        }
                        val color = when (p) {
                            com.example.bulu.GameViewModel.SC_PAS -> MaterialTheme.colorScheme.onSurfaceVariant
                            com.example.bulu.GameViewModel.SC_D -> Color.White
                            com.example.bulu.GameViewModel.SC_Y -> Color.White
                            else -> if (p >= 0) MaterialTheme.colorScheme.primary else ColorIncorrect
                        }
                        Text(
                            text = textStr,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = color,
                            style = LocalTextStyle.current.copy(
                                shadow = if (p == com.example.bulu.GameViewModel.SC_D || p == com.example.bulu.GameViewModel.SC_Y) 
                                    androidx.compose.ui.graphics.Shadow(Color.Black.copy(alpha = 0.3f), blurRadius = 4f) else null
                            )
                        )
                    }
                }
            }
        }

        // Scores
        Row(
            modifier = Modifier.weight(1.5f).fillMaxHeight(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ScoreBox(
                text = if (group.isCrossedOut) "0" else group.score.toString(), 
                bgColor = if (enabled) Color(0xFFDDEBFA) else Color(0xFFF5F5F5), 
                modifier = Modifier.weight(0.7f),
                textColor = if (enabled) Color.Unspecified else Color.Gray,
                enabled = enabled
            )
            ScoreBox(
                text = if (group.isCrossedOut) "0" else group.totalScore.toString(), 
                bgColor = if (enabled) Color(0xFFFFF4D2) else Color(0xFFF5F5F5), 
                modifier = Modifier.weight(0.8f), 
                textColor = if (enabled) Color.Blue else Color.Gray,
                enabled = enabled,
                onClick = { onTotalScoreClick() }
            )
        }
    }
}

@Composable
fun CircleDYButton(text: String, color: Color, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Surface(
        onClick = if (enabled) onClick else ({}),
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = if (enabled) color.copy(alpha = 0.15f) else Color.Gray.copy(alpha = 0.1f),
        border = BorderStroke(1.dp, if (enabled) color.copy(alpha = 0.5f) else Color.Gray.copy(alpha = 0.2f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text, color = if (enabled) color else Color.Gray.copy(alpha = 0.4f), fontWeight = FontWeight.Black, fontSize = 20.sp)
        }
    }
}

@Composable
fun ScoreBox(
    text: String, 
    bgColor: Color, 
    modifier: Modifier, 
    textColor: Color = Color.Unspecified,
    enabled: Boolean = true,
    onClick: () -> Unit = {}
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxHeight(),
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text, 
                fontSize = 22.sp, 
                fontWeight = FontWeight.Black, 
                color = if (textColor == Color.Unspecified) MaterialTheme.colorScheme.onSurface else textColor
            )
        }
    }
}

@Composable
fun InfoButton(label: String, value: String, modifier: Modifier) {
    Surface(
        modifier = modifier.fillMaxHeight(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black, textAlign = TextAlign.Center)
            Text(label, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MarqueeButton(
    text: String,
    onDoubleClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Sabit Retro LCD Renkleri (Siyah yazı, yeşilimsi gri arka plan)
    val bgColor = Color(0xFF8B9B79) 
    val textColor = Color(0xFF1E2619) 
    val gridColor = Color(0xFF7A8768).copy(alpha = 0.35f)

    val spacer = "     " 
    val repeatedText = "$text$spacer$text$spacer$text$spacer" // Metni uzatarak her zaman kaymasını sağla

    Surface(
        modifier = modifier.pointerInput(Unit) {
            detectTapGestures(
                onDoubleTap = { onDoubleClick() }
            )
        },
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(4.dp, Brush.verticalGradient(
            colors = listOf(
                Color(0xFFF5F5F5), // Üst metalik parlama
                Color(0xFFB0B0B0), // Orta metal
                Color(0xFF707070), // Alt gölge
                Color(0xFF252525)  // En alt derinlik
            )
        )),
        shadowElevation = 12.dp
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // 1. LCD Nokta Matris arka planı (Soluk pikseller)
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                val dotRadius = 0.8.dp.toPx()
                val spacing = 3.5.dp.toPx() 
                for (x in 0..size.width.toInt() step spacing.toInt()) {
                    for (y in 0..size.height.toInt() step spacing.toInt()) {
                        drawCircle(
                            color = gridColor,
                            radius = dotRadius,
                            center = androidx.compose.ui.geometry.Offset(x.toFloat(), y.toFloat())
                        )
                    }
                }
            }

            // 2. LCD Aktif Yazı
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = repeatedText,
                    color = textColor,
                    fontSize = 26.sp,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, // Dijital ekran hissi için
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 3.sp, // Segmentli yapı görünümü için boşluklu
                    modifier = Modifier.basicMarquee(
                        iterations = Int.MAX_VALUE,
                        animationMode = androidx.compose.foundation.MarqueeAnimationMode.Immediately,
                        repeatDelayMillis = 0,
                        initialDelayMillis = 0,
                        spacing = androidx.compose.foundation.MarqueeSpacing(0.dp),
                        velocity = 95.dp
                    ),
                    maxLines = 1,
                    style = androidx.compose.ui.text.TextStyle(
                        // Gerçekçi LCD segment derinliği
                        shadow = androidx.compose.ui.graphics.Shadow(
                            color = Color.Black.copy(alpha = 0.15f),
                            blurRadius = 2f,
                            offset = androidx.compose.ui.geometry.Offset(1.5f, 1.5f)
                        )
                    )
                )
            }
            
            // 3. Cam Altı İç Gölgelendirme (İçe gömülü pano hissi)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.25f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.15f)
                            )
                        )
                    )
            )

            // 4. Premium Cam Yansıması
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            0.0f to Color.White.copy(alpha = 0.05f),
                            0.3f to Color.White.copy(alpha = 0.12f),
                            0.35f to Color.Transparent,
                            1.0f to Color.Transparent,
                            start = androidx.compose.ui.geometry.Offset(0f, 0f),
                            end = androidx.compose.ui.geometry.Offset(1000f, 1000f)
                        )
                    )
            )

            // 5. Scanlines (Tarama çizgileri)
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 2.dp.toPx()
                for (y in 0..size.height.toInt() step step.toInt()) {
                    drawLine(
                        color = Color.Black.copy(alpha = 0.05f),
                        start = androidx.compose.ui.geometry.Offset(0f, y.toFloat()),
                        end = androidx.compose.ui.geometry.Offset(size.width, y.toFloat()),
                        strokeWidth = 0.5.dp.toPx()
                    )
                }
            }
        }
    }
}

// === Tema Mekanizması ve Algoritmik 32 Renk Dizilimi === //

data class DigitalBoardTheme(
    val bg: Color,
    val text: Color,
    val grid: Color,
    val shadowColor: Color,
    val shadowBlurRadius: Float,
    val shadowOffset: androidx.compose.ui.geometry.Offset
)

fun getDigitalThemes(): List<DigitalBoardTheme> {
    val themes = mutableListOf<DigitalBoardTheme>()
    
    // 1 Orijinal Klasik LCD Ekranı (Yeşilimsi-Gri, Siyah Yazı)
    themes.add(DigitalBoardTheme(
        bg = Color(0xFF8E9B79), 
        text = Color(0xFF1E2619), 
        grid = Color(0xFF7A8768).copy(alpha = 0.4f), 
        shadowColor = Color(0xFFB4C2A3),
        shadowBlurRadius = 0f, 
        shadowOffset = androidx.compose.ui.geometry.Offset(2f, 2f) // Keskin LCD yansıması
    ))
    
    // HSV Algoritması ile Toplam 32 Renk'e tamamlama
    for (i in 1..31) {
        val hue = (i * (360f / 31f)) % 360f
        if (i <= 15) {
            // Açık Yüzeyli Retro Serisi (Renkli hesap makineleri)
            themes.add(DigitalBoardTheme(
                bg = hsvToColor(hue, 0.25f, 0.7f),
                text = hsvToColor(hue, 0.6f, 0.2f),
                grid = hsvToColor(hue, 0.35f, 0.6f).copy(alpha = 0.4f),
                shadowColor = hsvToColor(hue, 0.15f, 0.85f),
                shadowBlurRadius = 0f,
                shadowOffset = androidx.compose.ui.geometry.Offset(2f, 2f)
            ))
        } else {
            // Koyu Yüzeyli Modern OLED Serisi (Renkli Parlak LED panelleri)
            themes.add(DigitalBoardTheme(
                bg = hsvToColor(hue, 0.8f, 0.15f), 
                text = hsvToColor(hue, 0.7f, 0.95f),
                grid = hsvToColor(hue, 0.9f, 0.1f).copy(alpha = 0.6f),
                shadowColor = hsvToColor(hue, 0.8f, 0.95f).copy(alpha = 0.5f), // Gerçek parlak gölge
                shadowBlurRadius = 15f, // LED için neon parlama efekti
                shadowOffset = androidx.compose.ui.geometry.Offset(0f, 0f)
            ))
        }
    }
    return themes
}

// Klasik HSL/HSV'den Compose Color'a Çevirici
fun hsvToColor(hue: Float, saturation: Float, value: Float): Color {
    val c = value * saturation
    val x = c * (1 - kotlin.math.abs((hue / 60) % 2 - 1))
    val m = value - c
    var r = 0f; var g = 0f; var b = 0f
    when {
        hue < 60 -> { r = c; g = x; b = 0f }
        hue < 120 -> { r = x; g = c; b = 0f }
        hue < 180 -> { r = 0f; g = c; b = x }
        hue < 240 -> { r = 0f; g = x; b = c }
        hue < 300 -> { r = x; g = 0f; b = c }
        else -> { r = c; g = 0f; b = x }
    }
    return Color(red = r + m, green = g + m, blue = b + m)
}

@Composable
fun TimerButton(
    state: GameState,
    viewModel: GameViewModel,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var width by remember { mutableStateOf(0f) }
    
    val text = if (state.isTimerRunning) {
        state.timerRemainingSeconds.toString()
    } else if (state.isShowingTimerAdjustment) {
        state.timerAdjustmentValue.toString()
    } else {
        "SÜRE"
    }

    val bgColor = if (!enabled) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                  else if (state.isTimerRunning) MaterialTheme.colorScheme.error 
                  else MaterialTheme.colorScheme.secondary

    Surface(
        modifier = modifier
            .fillMaxHeight()
            .onGloballyPositioned { width = it.size.width.toFloat() }
            .pointerInput(width, enabled) {
                if (enabled) {
                    detectTapGestures { offset ->
                        when {
                            offset.x < width * 0.35f -> viewModel.adjustTimer(-5)
                            offset.x > width * 0.65f -> viewModel.adjustTimer(5)
                            else -> viewModel.startStopTimer()
                        }
                    }
                }
            },
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        shadowElevation = 8.dp
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp)) {
            // - Button
            Surface(
                modifier = Modifier.size(34.dp).align(Alignment.CenterStart),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.25f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("-", color = Color.White, fontWeight = FontWeight.Black, fontSize = 21.sp)
                }
            }

            // Center Text
            Text(
                text = text, 
                color = Color.White, 
                fontWeight = FontWeight.ExtraBold, 
                fontSize = if (state.isTimerRunning || state.isShowingTimerAdjustment) 27.sp else 24.sp,
                modifier = Modifier.align(Alignment.Center)
            )

            // + Button
            Surface(
                modifier = Modifier.size(34.dp).align(Alignment.CenterEnd),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.25f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("+", color = Color.White, fontWeight = FontWeight.Black, fontSize = 21.sp)
                }
            }
        }
    }
}





