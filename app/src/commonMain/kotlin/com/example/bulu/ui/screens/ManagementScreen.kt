package com.example.bulu.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bulu.data.model.Question

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagementScreen(
    questions: List<Question>,
    onAddQuestion: (unit: Int, text: String, answer: String) -> Unit,
    onDeleteQuestion: (Question) -> Unit,
    onBack: () -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Soru Yönetimi") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Geri") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Soru Ekle")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp)
        ) {
            items(questions) { question ->
                QuestionItem(question, onDelete = { onDeleteQuestion(question) })
            }
        }

        if (showAddDialog) {
            AddQuestionDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { unit, text, answer ->
                    onAddQuestion(unit, text, answer)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun QuestionItem(question: Question, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Ünite: ${question.unit}", style = MaterialTheme.typography.labelSmall)
                Text(question.text)
                Text("Cevap: ${question.answer}", style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Sil")
            }
        }
    }
}

@Composable
fun AddQuestionDialog(onDismiss: () -> Unit, onConfirm: (Int, String, String) -> Unit) {
    var unit by remember { mutableStateOf("9") }
    var text by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yeni Soru Ekle") },
        text = {
            Column {
                OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Ünite") })
                OutlinedTextField(
                    value = text, 
                    onValueChange = { text = it }, 
                    label = { Text("Cümle (Satırları \\n ile ayırın)") },
                    modifier = Modifier.height(150.dp)
                )
                OutlinedTextField(value = answer, onValueChange = { answer = it }, label = { Text("Cevap") })
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(unit.toIntOrNull() ?: 9, text, answer) }) {
                Text("Ekle")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal") }
        }
    )
}
