package com.example.bulu

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

import com.example.bulu.ui.*
import com.example.bulu.util.VerticalScrollbarProxy
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.draw.drawBehind

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(
    viewModel: GameViewModel = remember { GameViewModel() },
    onExit: () -> Unit = {},
    onMinimize: () -> Unit = {},
    onMaximize: () -> Unit = {},
    isMaximized: Boolean = false
) {
    val state by viewModel.uiState.collectAsState()

    BuluTheme {
            Box(modifier = Modifier.fillMaxSize()) {
                // Main app layout
                Scaffold(
                    bottomBar = {
                        BottomNavBar(
                            currentScreen = state.currentScreen,
                            onScreenSelected = { viewModel.navigate(it) },
                            onExit = { viewModel.exitProgram() }
                        )
                    }
                ) { paddingValues ->
                    Surface(
                        modifier = Modifier.fillMaxSize().padding(paddingValues),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        when (state.currentScreen) {
                            "Ana Sayfa", "Seçim Ekranı" -> GameScreen(state, viewModel)
                            "Sınıflar" -> ClassScreen(state, viewModel)
                            "Açıklama" -> ExplanationScreen()
                            else -> DataEntryScreen(
                                grade = state.currentScreen,
                                viewModel = viewModel
                            )
                        }
                    }
                }

                // Selection Screen
                if (state.currentScreen == "Seçim Ekranı") {
                    SelectionScreen(
                        state = state,
                        onGradeSelected = { viewModel.selectGrade(it) },
                        onClassRoomSelected = { viewModel.selectClassRoom(it) },
                        onUnitSelected = { viewModel.selectUnit(it) },
                        onDismiss = { viewModel.navigate("Ana Sayfa") }
                    )
                }

                // Initial Warning Overlay (Premium Redesigned)
                AnimatedVisibility(
                    visible = state.showInitialWarning,
                    enter = fadeIn(animationSpec = tween(600)) + expandVertically(animationSpec = tween(600)),
                    exit = fadeOut(animationSpec = tween(500)) + shrinkVertically(animationSpec = tween(500))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(Color.Black.copy(alpha = 0.4f), Color.Black.copy(alpha = 0.8f)),
                                    center = Offset.Unspecified,
                                    radius = Float.POSITIVE_INFINITY
                                )
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { viewModel.dismissInitialWarning() },
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = MaterialTheme.colorScheme.surfaceColorAtElevation(8.dp).copy(alpha = 0.95f),
                            shadowElevation = 24.dp,
                            border = BorderStroke(
                                1.dp, 
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)
                                    )
                                )
                            ),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 40.dp, vertical = 32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                // Animated Icon / Badge
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                                    modifier = Modifier.size(80.dp),
                                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("💡", fontSize = 40.sp)
                                    }
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "BULUŞ YARIŞMASI 3.1",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.primary,
                                        letterSpacing = 2.sp
                                    )
                                    Text(
                                        text = "Sınıf-Şube ve Ünite seçmeyi Unutmayın",
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 32.sp
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                                    modifier = Modifier.padding(top = 8.dp)
                                ) {
                                    Text(
                                        text = "DEVAM ETMEK İÇİN EKRANA DOKUNUN",
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        letterSpacing = 1.sp
                                    )
                                }
                            }
                        }
                    }
                    LaunchedEffect(Unit) {
                        kotlinx.coroutines.delay(5000)
                        viewModel.dismissInitialWarning()
                    }
                }


                // Birden Fazla Yarım Kalmış Yarışma Seçimi
                if (state.showRestoreSelection && state.currentScreen != "Sınıflar") {
                    AlertDialog(
                        onDismissRequest = { }, 
                        title = { 
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("🔄", fontSize = 24.sp)
                                Text("Yarışma Seçin", fontWeight = FontWeight.Bold) 
                            }
                        },
                        text = { 
                            val scrollState = rememberScrollState()
                            Box(modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp)) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(end = 12.dp) // Scrollbar için yer bırak
                                        .verticalScroll(scrollState),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text("Birden fazla sınıfın yarışması yarım kalmış. Devam etmek istediğiniz sınıfı seçin:", fontSize = 14.sp)
                                    state.savedGames.forEach { identifier ->
                                        val summary = state.savedGameSummaries[identifier]
                                        if (summary != null) {
                                            SavedGameSummaryCard(
                                                identifier = identifier,
                                                summary = summary,
                                                onContinue = { viewModel.restoreSavedGame(identifier) },
                                                onFinish = { viewModel.finishSavedGame(identifier) }
                                            )
                                        }
                                    }
                                }
                                // Akıllı tahtalarda kaydırmayı kolaylaştırmak için dikey çubuk (Platform Proxy)
                                VerticalScrollbarProxy(
                                    scrollState = scrollState,
                                    modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight()
                                )
                            }
                        },
                        confirmButton = {
                            val outlineColor = MaterialTheme.colorScheme.outline
                            Surface(
                                onClick = { viewModel.cancelRestore() },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = Color.Transparent
                            ) { 
                                Box(
                                    modifier = Modifier.fillMaxSize().drawBehind {
                                        val stroke = Stroke(
                                            width = 2.dp.toPx(),
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                                        )
                                        drawRoundRect(
                                            color = outlineColor,
                                            style = stroke,
                                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx())
                                        )
                                    },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("VAZGEÇ / KAPAT", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp) 
                                }
                            }
                        },
                        shape = RoundedCornerShape(24.dp)
                    )
                }

                // Continuity Restore Dialog (Tekil kayıt durumu)
                if (state.hasSavedGame && !state.showRestoreSelection && state.currentScreen != "Sınıflar") {
                    AlertDialog(
                        onDismissRequest = { }, 
                        title = { 
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("🔄", fontSize = 24.sp)
                                Text("Yarışmaya Devam Et?") 
                            }
                        },
                        text = { 
                            val identifier = state.savedGames.firstOrNull() ?: "Genel"
                            val summary = state.savedGameSummaries[identifier]
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Önceki yarışmanız yarım kalmış görünüyor. Kaldığınız yerden devam etmek istiyor musunuz?", fontSize = 14.sp)
                                if (summary != null) {
                                    SavedGameSummaryCard(
                                        identifier = identifier,
                                        summary = summary,
                                        onContinue = { viewModel.restoreSavedGame(identifier) },
                                        onFinish = { viewModel.finishSavedGame(identifier) }
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            val outlineColor = MaterialTheme.colorScheme.outline
                            Surface(
                                onClick = { viewModel.cancelRestore() },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = Color.Transparent
                            ) { 
                                Box(
                                    modifier = Modifier.fillMaxSize().drawBehind {
                                        val stroke = Stroke(
                                            width = 2.dp.toPx(),
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                                        )
                                        drawRoundRect(
                                            color = outlineColor,
                                            style = stroke,
                                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx())
                                        )
                                    },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("VAZGEÇ", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp) 
                                }
                            }
                        },
                        shape = RoundedCornerShape(24.dp)
                    )
                }

                // Exit Confirmation Dialog
                if (state.showExitConfirmation) {
                    AlertDialog(
                        onDismissRequest = { viewModel.cancelExit() },
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.primary,
                        title = { 
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                Text("🚪", fontSize = 48.sp)
                                Spacer(Modifier.height(8.dp))
                                Text("Çıkış Yapılsın mı?", fontWeight = FontWeight.Black, fontSize = 24.sp) 
                            }
                        },
                        text = { 
                            Text(
                                "Yarışma henüz tamamlanmadı. Çıkış yapmak istediğinizden emin misiniz?\n\n(Mevcut skorlarınız ve durumunuz otomatik olarak kaydedilecektir)", 
                                fontSize = 16.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            ) 
                        },
                        confirmButton = {
                            Button(
                                onClick = { viewModel.confirmExit() },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.height(48.dp).fillMaxWidth(0.45f),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text("ÇIKIŞ YAP", fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            OutlinedButton(
                                onClick = { viewModel.cancelExit() },
                                modifier = Modifier.height(48.dp).fillMaxWidth(0.45f),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text("VAZGEÇ", fontWeight = FontWeight.Bold)
                            }
                        },
                        shape = RoundedCornerShape(28.dp)
                    )
                }

                // Match End Notification Overlay
                AnimatedVisibility(
                    visible = state.matchEndMessage != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shadowElevation = 12.dp,
                            border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 32.dp, vertical = 20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text("🏆", fontSize = 32.sp)
                                Text(
                                    text = state.matchEndMessage ?: "",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }

                // Bubble Overlay Katmanı
                state.activeBubbles.forEach { bubble ->
                    BubblePositionedView(bubble)
                }
            }
    }
}

@Composable
fun BubblePositionedView(bubble: BubbleEffect) {
    val duration = 3000
    val animProgress = remember { Animatable(0f) }
    
    LaunchedEffect(bubble.id) {
        animProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(duration, easing = LinearOutSlowInEasing)
        )
    }

    val progress = animProgress.value
    val offsetY = -progress * 250f
    val alpha = 1f - progress
    val scale = 0.5f + progress * 1.5f

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .offset(
                    x = bubble.offX.dp - 22.dp,
                    y = bubble.offY.dp + offsetY.dp - 22.dp
                )
                .graphicsLayer(
                    alpha = alpha,
                    scaleX = scale,
                    scaleY = scale
                )
                .size(45.dp)
                .background(Color(0xFF03A9F4).copy(alpha = 0.8f), CircleShape)
                .border(2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = bubble.count.toString(),
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                style = TextStyle(
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.5f),
                        offset = Offset(2f, 2f),
                        blurRadius = 4f
                    )
                )
            )
        }
    }
}

@Composable
fun ClassScreen(state: GameState, viewModel: GameViewModel) {
    var newClassName by remember { mutableStateOf("") }
    var showClearAllConfirm by remember { mutableStateOf<ClassRoom?>(null) }
    val focusRequester = remember { FocusRequester() }

    
    Row(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Surface(
            modifier = Modifier.weight(0.5f).fillMaxHeight(),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Sınıflar", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val isValidFormat = remember(newClassName) { 
                        newClassName.isNotEmpty() && newClassName.matches(Regex("^[0-9a-zA-ZÇŞĞÜÖİçşğüöı/\\-_ ]+$")) 
                    }
                    val isUpdating = state.selectedClassRoom != null && 
                                    newClassName.isNotEmpty() && 
                                    newClassName != state.selectedClassRoom.name

                    OutlinedTextField(
                        value = newClassName,
                        onValueChange = { newClassName = it },
                        modifier = Modifier.weight(1f).focusRequester(focusRequester),
                        placeholder = { Text("Örn: 11/A") },
                        label = { Text(if (isUpdating) "Sınıfı Düzenle" else "Sınıf Ekle") },
                        singleLine = true,
                        isError = newClassName.isNotEmpty() && !isValidFormat,
                        supportingText = {
                            if (newClassName.isNotEmpty() && !isValidFormat) {
                                Text("Format: Sayı/Harf (11/A)", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    )
                    Button(
                        onClick = { 
                            if (isUpdating) {
                                viewModel.renameClassRoom(state.selectedClassRoom!!, newClassName)
                            } else {
                                viewModel.addClassRoom(newClassName)
                                newClassName = ""
                            }
                        },
                        enabled = isValidFormat,
                        modifier = Modifier.height(56.dp)
                    ) {
                        Text(if (isUpdating) "GÜNCELLE" else "EKLE")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.classRooms.forEach { room ->
                        val isSelected = state.selectedClassRoom?.name == room.name
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .clickable { 
                                    viewModel.selectClassRoom(room)
                                    // Sınıf seçildiğinde adını yukarıdaki kutucuğa taşı
                                    newClassName = room.name
                                },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            border = BorderStroke(
                                if (isSelected) 2.dp else 1.dp, 
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(room.name, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                
                                IconButton(
                                    onClick = { viewModel.deleteClassRoom(room) },
                                    modifier = Modifier.size(32.dp),
                                    colors = IconButtonDefaults.iconButtonColors(
                                        containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                        contentColor = Color.White
                                    )
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Sil", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        Surface(
            modifier = Modifier.weight(2.5f).fillMaxHeight(),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                val selected = state.selectedClassRoom
                if (selected != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${selected.name} Sınıfı Geçmişi", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        if (selected.history.isNotEmpty()) {
                            TextButton(
                                onClick = { showClearAllConfirm = selected },
                                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                            ) {
                                Text("TÜMÜNÜ SİL", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    if (selected.history.isEmpty() && !state.hasSavedGame) {
                        Text("Henüz bir yarışma yapılmadı.", style = MaterialTheme.typography.bodyLarge)
                    } else {
                        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Aktif/Kaydedilmiş Yarışma Durumu (Nerede Kalındı)
                            Text("TAMAMLANMIŞ RAPORLAR", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha=0.6f))

                            selected.history.reversed().forEach { record ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(8.dp),
                                    shadowElevation = 2.dp
                                ) {
                                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Tarih: ${record.date} | Ünite: ${record.unit}", fontWeight = FontWeight.Bold)
                                            Text("Sorulan Soru: ${record.questionCount}")
                                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                                record.groupScores.forEach { (group, score) ->
                                                    Text("$group: $score Puan", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                        IconButton(
                                            onClick = { viewModel.deleteMatchRecord(selected, record) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Raporu Sil",
                                                tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            "Geçmişi görmek için bir sınıf seçin",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
    if (showClearAllConfirm != null) {
        AlertDialog(
            onDismissRequest = { showClearAllConfirm = null },
            title = { Text("Tüm Geçmişi Sil") },
            text = { Text("${showClearAllConfirm?.name} sınıfının tüm yarışma geçmişi silinecektir. Bu işlem geri alınamaz.") },
            confirmButton = {
                Button(
                    onClick = {
                        showClearAllConfirm?.let { viewModel.clearClassHistory(it) }
                        showClearAllConfirm = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp).padding(horizontal = 8.dp)
                ) {
                    Text("SİL", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showClearAllConfirm = null },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("İPTAL", fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
fun GameScreen(state: GameState, viewModel: GameViewModel) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Dashboard(
                state = state,
                viewModel = viewModel,
                modifier = Modifier.weight(0.3f)
            )
            GameBoard(
                state = state,
                modifier = Modifier.weight(0.55f)
            )
            GameKeyboard(
                state = state,
                onGuess = { char, x, y -> 
                    if (state.pendingAttack != null) {
                        viewModel.executeAttack(char, x, y)
                    } else {
                        viewModel.guessLetter(char, x, y)
                    }
                },
                modifier = Modifier.weight(0.18f)
            )
        }
    }
}

@Composable
fun ExplanationScreen() {
    var explanationText by remember { 
        mutableStateOf(
            com.example.bulu.util.StorageManagerProvider.instance.loadExplanation() 
            ?: """
                🏆 Buluş 3.1: İnteraktif Yarışma Rehberi
                
                Buluş 3.1, akıllı tahtalar için özel olarak tasarlanmış, sınıflar arası veya sınıf içi bilgi yarışmalarını dijitalleştiren, heyecan verici bir rekabet ve öğrenme platformudur.
                
                🎯 Yarışmanın Amacı
                Gizli bir kelimeyi veya cümleyi, harf tahminleri yaparak bulmak ve rakiplerden (A, B ve C Grupları) daha fazla puan toplayarak birinciliğe ulaşmaktır.
                
                🛠️ Adım Adım Kullanım Kılavuzu
                
                1. Hazırlık ve Kayıt
                * Sınıflar Sekmesi: Yarışmaya başlamadan önce "Sınıflar" menüsüne giderek yarışacak şubelerinizi ekleyin.
                * Seçim Ekranı: Ana ekranda sırasıyla Sınıf ➔ Şube ➔ Ünite seçimi yapın.
                
                2. Yarışmayı Başlatma
                * BAŞLA: Seçimler tamamlandığında "BAŞLA" butonuna basarak ilk soruyu aktif hale getirin.
                * SÜRE: Cevaplama süresi belirlemek isterseniz, "SÜRE" yanındaki +/- butonları ile ayarlayın.
                
                3. Oynanış Mekanikleri
                * Harf Tahmini: Aktif olan grup dijital klavyeden bir harf seçer. Doğru tahmin puan kazandırır, yanlış tahmin kaybettirir.
                * Atış (Strateji): Bir grup, rakibinin bulamayacağı bir harfi tahmin ederek ondan puan çalabilir.
                * Uyarı Sistemi: 3. uyarıya ulaşıldığında sistem otomatik olarak o gruptan 50 puan düşer.
                
                4. Puanlama ve Final
                * Toplam Puan: Topplam puanları genel skora ekler.
                * Yarışmayı Bitir: Tüm skorları ilgili sınıfın geçmişine kalıcı olarak kaydeder.
                
                İyi yarışmalar ve bol şanslar!
            """.trimIndent()
        ) 
    }
    var isEditingExplanation by remember { mutableStateOf(false) }
    var tempExplanation by remember { mutableStateOf(explanationText) }
    var userNotes by remember {
        mutableStateOf(
            com.example.bulu.util.StorageManagerProvider.instance.loadUserNotes() ?: ""
        )
    }
    var isEditingNotes by remember { mutableStateOf(false) }
    var tempNotes by remember { mutableStateOf(userNotes) }

    Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(32.dp)) {
            Column(modifier = Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Kullanıcı Notları", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                if (isEditingNotes) {
                    OutlinedTextField(value = tempNotes, onValueChange = { tempNotes = it }, modifier = Modifier.weight(1f).fillMaxWidth(), textStyle = MaterialTheme.typography.titleLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Button(onClick = { isEditingNotes = false; tempNotes = userNotes }) { Text("İptal", style = MaterialTheme.typography.titleMedium) }
                        Button(onClick = { userNotes = tempNotes; com.example.bulu.util.StorageManagerProvider.instance.saveUserNotes(tempNotes); isEditingNotes = false }) { Text("Kaydet", style = MaterialTheme.typography.titleMedium) }
                    }
                } else {
                    Surface(modifier = Modifier.weight(1f).fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha=0.6f), shadowElevation = 2.dp) {
                        Box(modifier = Modifier.padding(24.dp).verticalScroll(rememberScrollState())) {
                            Text(userNotes.ifEmpty { "Sınıflar ve programlarla ilgili notlarınızı buraya ekleyebilirsiniz..." }, style = MaterialTheme.typography.titleLarge, color = if (userNotes.isEmpty()) Color.Gray else Color.Unspecified)
                        }
                    }
                    Button(onClick = { tempNotes = userNotes; isEditingNotes = true }) { Text("Notları Düzenle", style = MaterialTheme.typography.titleMedium) }
                }
            }
            Column(modifier = Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Uygulama Açıklaması", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                if (isEditingExplanation) {
                    OutlinedTextField(value = tempExplanation, onValueChange = { tempExplanation = it }, modifier = Modifier.weight(1f).fillMaxWidth(), textStyle = MaterialTheme.typography.titleLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Button(onClick = { isEditingExplanation = false; tempExplanation = explanationText }) { Text("İptal", style = MaterialTheme.typography.titleMedium) }
                        Button(onClick = { explanationText = tempExplanation; com.example.bulu.util.StorageManagerProvider.instance.saveExplanation(tempExplanation); isEditingExplanation = false }) { Text("Kaydet", style = MaterialTheme.typography.titleMedium) }
                    }
                } else {
                    Surface(modifier = Modifier.weight(1f).fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha=0.6f), shadowElevation = 2.dp) {
                        Box(modifier = Modifier.padding(24.dp).verticalScroll(rememberScrollState())) { Text(explanationText, style = MaterialTheme.typography.titleLarge) }
                    }
                    Button(onClick = { tempExplanation = explanationText; isEditingExplanation = true }) { Text("Açıklamayı Düzenle", style = MaterialTheme.typography.titleMedium) }
                }
            }
        }
    }
}

@Composable
fun SavedGameSummaryCard(
    identifier: String,
    summary: SavedGameSummary,
    onContinue: () -> Unit,
    onFinish: () -> Unit
) {
    val displayName = identifier.replace("_", "/").replace("-", "/")
    val totalScore = summary.groupScores.values.sum()
    
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("📅", fontSize = 18.sp)
                    Text(summary.date, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                }
                Surface(
                    color = MaterialTheme.colorScheme.secondary,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Soru: ${summary.questionIndex}",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp
                    )
                }
            }
            
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "$displayName - Ünite: ${summary.unit ?: "Bilinmeyen"}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp), 
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    summary.groupScores.forEach { (name, score) ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
                        ) {
                            Text(
                                text = "${name.take(1)}: $score",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onContinue,
                    modifier = Modifier.weight(1.5f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("▶️")
                        Text("DEVAM ET", fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedButton(
                    onClick = onFinish,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.tertiary),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("⏹️")
                        Text("BİTİR", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
