package com.example.bulu.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.BorderStroke

@Composable
fun BottomNavBar(
    currentScreen: String,
    onScreenSelected: (String) -> Unit,
    onExit: () -> Unit
) {
    val screens = listOf("Ana Sayfa", "Sınıflar", "Açıklama", "9.Sınıf", "10.Sınıf", "11.Sınıf", "12.Sınıf")

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = Modifier.fillMaxWidth().height(80.dp),
        shadowElevation = 16.dp
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            screens.forEach { screen ->
                val isSelected = currentScreen == screen
                Button(
                    onClick = { onScreenSelected(screen) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier.padding(end = 8.dp),
                    elevation = if (isSelected) ButtonDefaults.buttonElevation(defaultElevation = 4.dp) else null
                ) {
                    Text(text = screen.uppercase(), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onExit,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .width(120.dp)
                    .height(48.dp)
            ) {
                Text("ÇIKIŞ", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            }
        }
    }
}
