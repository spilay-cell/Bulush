package com.example.bulu

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object QuestionsRepository {
    
    // Key: Grade ("9.Sınıf" vb), Value: list of Questions
    private val _questionsDb = MutableStateFlow<Map<String, List<Question>>>(emptyMap())
    val questionsDb: StateFlow<Map<String, List<Question>>> = _questionsDb.asStateFlow()

    private val defaults = listOf(
        Question("0", "1", "İSLAM DİNİNİN TEMEL KAYNAKLARI KURAN VE SÜNNETTİR", "9.Sınıf"),
        Question("1", "1", "ALLAHIN İSİMLERİNE ESMAÜL HÜSNA DENİR", "9.Sınıf"),
        Question("2", "2", "PEYGAMBERİMİZİN SÖZ VE DAVRANIŞLARINA SÜNNET DENİR", "9.Sınıf"),
    )

    fun initialize() {
        if (!loadFromStorage()) {
            // Load defaults if no saved data found
            _questionsDb.value = mapOf("9.Sınıf" to defaults)
        }
    }

    fun updateQuestion(grade: String, id: String, unit: String, text: String) {
        _questionsDb.update { map ->
            val currentList = map[grade]?.toMutableList() ?: mutableListOf()
            val index = currentList.indexOfFirst { it.id == id }
            if (index != -1) {
                currentList[index] = currentList[index].copy(unit = unit, text = text)
            } else {
                currentList.add(Question(id = id, unit = unit, text = text, grade = grade))
            }
            map + (grade to currentList)
        }
        saveToStorage() // Persist immediately
    }

    fun compactUnitQuestions(grade: String, unit: String) {
        _questionsDb.update { map ->
            val currentList = map[grade] ?: return@update map
            
            val otherUnitQuestions = currentList.filter { it.unit != unit }
            val thisUnitQuestions = currentList.filter { it.unit == unit && it.text.isNotBlank() }
                .sortedBy { 
                    it.id.substringAfterLast("_").toIntOrNull() ?: 0
                }

            val compacted = thisUnitQuestions.mapIndexed { index, q ->
                q.copy(id = "${unit}_$index")
            }

            map + (grade to (otherUnitQuestions + compacted))
        }
        saveToStorage()
    }
    
    fun removeQuestion(grade: String, id: String) {
        _questionsDb.update { map ->
            val currentList = map[grade]?.toMutableList() ?: mutableListOf()
            currentList.removeAll { it.id == id }
            if (currentList.isEmpty()) {
                map - grade
            } else {
                map + (grade to currentList)
            }
        }
        saveToStorage() // Persist immediately
    }

    fun getQuestionsForGrade(grade: String): List<Question> {
        return _questionsDb.value[grade] ?: emptyList()
    }
    
    fun getQuestionAt(grade: String? = null, unit: String? = null, index: Int = 0): Question {
        var all = _questionsDb.value.values.flatten()
        if (grade != null) {
            all = all.filter { it.grade == grade }
        }
        if (unit != null) {
            all = all.filter { it.unit == unit }
        }
        
        if (all.isEmpty()) return Question("tmp", "1", "VERİ GİRİŞİ YAPINIZ", grade ?: "Boş")
        
        val safeIndex = if (all.isNotEmpty()) index % all.size else 0
        return all[safeIndex]
    }

    private fun loadFromStorage(): Boolean {
        val dataStr = com.example.bulu.util.StorageManagerProvider.instance.loadQuestions()
        if (dataStr.isNullOrBlank()) return false
        
        try {
            val lines = dataStr.lines()
            val loadedMap = mutableMapOf<String, MutableList<Question>>()
            for (line in lines) {
                if (line.isBlank()) continue
                val parts = line.split("|_|")
                if (parts.size >= 4) {
                    val q = Question(id = parts[0], unit = parts[1], text = parts[2], grade = parts[3])
                    val list = loadedMap.getOrPut(q.grade) { mutableListOf() }
                    list.add(q)
                }
            }
            if (loadedMap.isNotEmpty()) {
                _questionsDb.value = loadedMap
                return true
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return false
    }

    private fun saveToStorage() {
        try {
            val lines = mutableListOf<String>()
            _questionsDb.value.forEach { (grade, questions) ->
                questions.forEach { q ->
                    // Uses |_| as delimiter and removes it from user inputs
                    val safeId = q.id.replace("|_|", "")
                    val safeUnit = q.unit.replace("|_|", "").replace("\n", " ")
                    val safeText = q.text.replace("|_|", "").replace("\n", " ")
                    val safeGrade = q.grade.replace("|_|", "").replace("\n", " ")
                    lines.add("$safeId|_|$safeUnit|_|$safeText|_|$safeGrade")
                }
            }
            com.example.bulu.util.StorageManagerProvider.instance.saveQuestions(lines.joinToString("\n"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
