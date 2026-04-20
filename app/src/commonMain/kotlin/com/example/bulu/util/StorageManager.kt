package com.example.bulu.util

interface StorageManager {
    fun saveQuestions(content: String)
    fun loadQuestions(): String?
    fun saveExplanation(content: String)
    fun loadExplanation(): String?
    fun saveMarquee(content: String)
    fun loadMarquee(): String?
    fun saveUserNotes(content: String)
    fun loadUserNotes(): String?
    fun saveClassRoomsData(content: String)
    fun loadClassRoomsData(): String?
    fun saveContinuityData(content: String) // Mevcut metod, geriye dönük uyumluluk için
    fun loadContinuityData(): String?       // Mevcut metod
    
    // Yeni metodlar
    fun saveContinuityData(identifier: String, content: String)
    fun loadContinuityData(identifier: String): String?
    fun listSavedContinuityGames(): List<String>
    fun renameContinuityData(oldIdentifier: String, newIdentifier: String)
    fun deleteContinuityData(identifier: String)
    
    fun getCurrentDateString(): String
    fun getCurrentTimeMillis(): Long
    
    fun saveTimerConfig(seconds: Int)
    fun loadTimerConfig(): Int?
}

object StorageManagerProvider {
    lateinit var instance: StorageManager
}
