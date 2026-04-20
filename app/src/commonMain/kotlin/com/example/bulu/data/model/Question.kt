package com.example.bulu.data.model

data class Question(
    val id: Int,
    val unit: Int,
    val text: String, // 4 satırlık metin, '\n' ile ayrılmış
    val answer: String
)
