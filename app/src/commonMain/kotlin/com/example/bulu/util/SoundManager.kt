package com.example.bulu.util

interface SoundManager {
    fun playSuccess()
    fun playFail()
    fun playTimerEnd()
    fun playCorrectAnswer()
    fun playWrongAnswer()
    fun playMatchEnd()
}

object SoundManagerProvider {
    var instance: SoundManager = NoOpSoundManager
}

// Masaüstü veya Android için ayrı ayrı implement edilecek.
// Şimdilik boş bir implementasyon (Expect/Actual veya Interface injection kullanılabilir)
object NoOpSoundManager : SoundManager {
    override fun playSuccess() {}
    override fun playFail() {}
    override fun playTimerEnd() {}
    override fun playCorrectAnswer() {}
    override fun playWrongAnswer() {}
    override fun playMatchEnd() {}
}
