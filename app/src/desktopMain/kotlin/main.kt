import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bulu.App
import com.example.bulu.util.SoundManagerProvider
import com.example.bulu.util.DesktopSoundManager

fun main() = application {
    // Initialize Sound Manager for Desktop
    SoundManagerProvider.instance = DesktopSoundManager
    com.example.bulu.util.StorageManagerProvider.instance = com.example.bulu.util.DesktopStorageManager
    com.example.bulu.QuestionsRepository.initialize()
    
    val state = rememberWindowState(placement = WindowPlacement.Maximized)
    val viewModel = remember { com.example.bulu.GameViewModel() }
    val uiState by viewModel.uiState.collectAsState()

    Window(
        onCloseRequest = { viewModel.requestExit() },
        state = state,
        title = "BULUŞ 3.1 - MANİSA FEN LİSESİ by_A.n",
        undecorated = true
    ) {
        MaterialTheme {
            Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                // Özel Başlık Çubuğu
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val currentLoc = this@Window.window.location
                                this@Window.window.setLocation(
                                    currentLoc.x + dragAmount.x.toInt(),
                                    currentLoc.y + dragAmount.y.toInt()
                                )
                            }
                        }
                ) {
                    Box(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                        // Sol Kısım: Başlık
                        Text(
                            text = "BULUŞ 3.1  by. A.n",
                            modifier = Modifier.align(Alignment.CenterStart),
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            letterSpacing = 1.sp
                        )

                        // Orta Kısım: Kayan Yazı Panosu
                        val effectiveMarqueeText = if (uiState.selectedUnit != null && uiState.selectedClassRoom != null) {
                            val displayName = uiState.selectedClassRoom!!.name.replace("_", "/").replace("-", "/")
                            "$displayName – ${uiState.marqueeText}"
                        } else {
                            uiState.marqueeText
                        }

                        com.example.bulu.ui.MarqueeButton(
                            text = effectiveMarqueeText,
                            onDoubleClick = { viewModel.setShowMarqueeDialog(true) },
                            modifier = Modifier
                                .align(Alignment.Center)
                                .width(600.dp)
                                .height(38.dp)
                        )
                        
                        // Sağ Kısım: Kontrol Butonları
                        Row(
                            modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Simge Durumuna Küçült
                            TitleBarButton(
                                text = "—", 
                                onClick = { this@Window.window.isMinimized = true }
                            )
                            
                            // Ekranı Kapla / Geri Getir
                            TitleBarButton(
                                text = if (state.placement == WindowPlacement.Maximized) "❐" else "□",
                                onClick = { 
                                    state.placement = if (state.placement == WindowPlacement.Maximized) 
                                        WindowPlacement.Floating else WindowPlacement.Maximized 
                                }
                            )
                            
                            // Kapat
                            TitleBarButton(
                                text = "✕",
                                isClose = true,
                                onClick = { viewModel.requestExit() }
                            )
                        }
                    }
                }

                // Kayan Yazı Düzenleme Diyaloğu
                if (uiState.showMarqueeDialog) {
                    var tempText by remember { mutableStateOf(uiState.marqueeText) }
                    AlertDialog(
                        onDismissRequest = { viewModel.setShowMarqueeDialog(false) },
                        title = { Text("Kayar Yazı Düzenle") },
                        text = {
                            OutlinedTextField(
                                value = tempText,
                                onValueChange = { tempText = it },
                                label = { Text("Metin") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        },
                        confirmButton = {
                            Button(onClick = {
                                viewModel.updateMarquee(tempText)
                                viewModel.setShowMarqueeDialog(false)
                            }) { Text("Kaydet") }
                        },
                        dismissButton = {
                            TextButton(onClick = { viewModel.setShowMarqueeDialog(false) }) { Text("İptal") }
                        }
                    )
                }
                
                // Uygulama İçeriği
                Box(modifier = Modifier.weight(1f)) {
                    App(
                        viewModel = viewModel,
                        onExit = { viewModel.requestExit() },
                        onMinimize = { this@Window.window.isMinimized = true },
                        onMaximize = { 
                            state.placement = if (state.placement == WindowPlacement.Maximized) 
                                WindowPlacement.Floating else WindowPlacement.Maximized 
                        },
                        isMaximized = state.placement == WindowPlacement.Maximized
                    )
                }
            }
        }
    }
}

@Composable
fun TitleBarButton(
    text: String,
    isClose: Boolean = false,
    onClick: () -> Unit
) {
    var isHovered by remember { mutableStateOf(false) }
    
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .width(55.dp)
            .background(
                when {
                    isClose && isHovered -> Color.Red
                    isHovered -> Color.White.copy(alpha = 0.2f)
                    else -> Color.Transparent
                }
            )
            .clickable { onClick() }
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = if (isClose) 18.sp else 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}
