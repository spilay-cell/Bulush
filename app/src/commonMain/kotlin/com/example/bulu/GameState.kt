package com.example.bulu

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// We use uuid or simple random string for id 
data class Question(
    val id: String,
    val unit: String,
    val text: String,
    val grade: String = "9.Sınıf"
)

data class GameGroup(
    val name: String,
    val score: Int = 0,
    val totalScore: Int = 0,
    val warnings: Int = 0,
    val roundHistory: List<Int> = emptyList(),
    val isCrossedOut: Boolean = false,
    val updateCounter: Long = 0
)

data class AttackCommand(val sourceGroupIndex: Int, val targetGroupIndex: Int)

data class AttackNotification(
    val letter: Char,
    val isSuccess: Boolean,
    val sourceGroupIndex: Int,
    val targetGroupIndex: Int
)

data class BubbleEffect(
    val id: Long,
    val char: Char,
    val count: Int,
    val offX: Float = 0f,
    val offY: Float = 0f,
    val timestamp: Long = 0
)

data class MatchRecord(
    val date: String,
    val unit: String,
    val questionCount: Int,
    val groupScores: Map<String, Int>
)

data class ClassRoom(
    val name: String,
    val history: List<MatchRecord> = emptyList()
)

data class SavedGameSummary(
    val date: String,
    val questionIndex: Int,
    val unit: String?,
    val groupScores: Map<String, Int>
)

data class GameState(
    val currentScreen: String = "Ana Sayfa",
    val selectedGrade: String? = null,
    val selectedUnit: String? = null,
    val classRooms: List<ClassRoom> = emptyList(),
    val selectedClassRoom: ClassRoom? = null,
    val currentQuestion: Question? = null,
    val pendingAttack: AttackCommand? = null,
    val revealedLetters: Set<Char> = emptySet(),
    val wrongLetters: Set<Char> = emptySet(),
    val groups: List<GameGroup> = listOf(
        GameGroup("A Grubu"),
        GameGroup("B Grubu"),
        GameGroup("C Grubu")
    ),
    val activeGroupIndex: Int = 0,
    val currentQuestionIndex: Int = 0,
    val timerRemainingSeconds: Int = 0,
    val isTimerRunning: Boolean = false,
    val timerAdjustmentValue: Int = 30,
    val isShowingTimerAdjustment: Boolean = false,
    val isQuestionActive: Boolean = false,
    val matchEndMessage: String? = null,
    val attackNotification: AttackNotification? = null,
    val activeBubbles: List<BubbleEffect> = emptyList(),
    val hasSavedGame: Boolean = false,
    val savedGames: List<String> = emptyList(),
    val savedGameSummaries: Map<String, SavedGameSummary> = emptyMap(),
    val showRestoreSelection: Boolean = false,
    val showExitConfirmation: Boolean = false,
    val showEndMatchConfirmation: Boolean = false,
    val showInitialWarning: Boolean = false,
    val marqueeText: String = "MANİSA FEN LİSESİ",
    val showMarqueeDialog: Boolean = false,
    val globalUpdateCounter: Long = 0
) {
    val activeGroup: GameGroup
        get() = groups[activeGroupIndex]
}
