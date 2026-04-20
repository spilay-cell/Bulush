package com.example.bulu.data.model

data class Group(
    val id: String, // "A", "B", "C"
    val name: String,
    val score: Int = 0,
    val warnings: Int = 0
)
