package com.example.bulu.util

import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.SourceDataLine
import kotlin.math.sin
import kotlinx.coroutines.*

object DesktopSoundManager : SoundManager {
    private val scope = CoroutineScope(Dispatchers.Default)

    override fun playSuccess() {
        playTone(523.25, 150) // C5
    }

    override fun playFail() {
        playTone(261.63, 300) // C4
    }

    override fun playTimerEnd() {
        scope.launch {
            // A more musical "Tataaa!" melody (G4 - G4 - C5)
            playTone(392.00, 100) // G4
            delay(80)
            playTone(392.00, 100) // G4
            delay(80)
            playTone(523.25, 600) // C5 (Trumpet-like ending)
        }
    }

    override fun playCorrectAnswer() {
        playClick()
    }
 
    override fun playWrongAnswer() {
        playClick()
    }

    override fun playMatchEnd() {
        scope.launch {
            // Ascending success melody
            playTone(261.63, 100) // C4
            delay(100)
            playTone(329.63, 100) // E4
            delay(100)
            playTone(392.00, 100) // G4
            delay(100)
            playTone(523.25, 400) // C5
        }
    }

    private fun playClick() {
        // "tınk/tık" cam bilye çarpışma sesi (yüksek frekanslı, kısa, keskin)
        try {
            val msecs = 40
            val buf = ByteArray(1)
            val af = AudioFormat(8000f, 8, 1, true, false)
            val sdl: SourceDataLine = AudioSystem.getSourceDataLine(af)
            sdl.open(af)
            sdl.start()
            
            val totalSamples = msecs * 8
            for (i in 0 until totalSamples) {
                // Hızlı sönen ve frekansı hafifçe değişen bir dalga (cam sesi genelde tiz olur)
                val baseFreq = 2800.0
                
                // Exponential decay (çok hızlı sönümleme)
                val volume = Math.pow(1.0 - (i.toDouble() / totalSamples.toDouble()), 3.0)
                
                val angle = i / (8000.0 / baseFreq) * 2.0 * java.lang.Math.PI
                
                buf[0] = (sin(angle) * 127.0 * volume).toInt().toByte()
                sdl.write(buf, 0, 1)
            }
            sdl.drain()
            sdl.stop()
            sdl.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Plays a tone with a simple volume envelope (fade-out) to make it sound better.
     */
    private fun playTone(hz: Double, msecs: Int) {
        try {
            val buf = ByteArray(1)
            val af = AudioFormat(8000f, 8, 1, true, false)
            val sdl: SourceDataLine = AudioSystem.getSourceDataLine(af)
            sdl.open(af)
            sdl.start()
            
            val totalSamples = msecs * 8
            for (i in 0 until totalSamples) {
                val angle = i / (8000.0 / hz) * 2.0 * Math.PI
                
                // Simple Fade-out envelope (Decay)
                val volume = 1.0 - (i.toDouble() / totalSamples.toDouble())
                
                buf[0] = (sin(angle) * 127.0 * volume).toInt().toByte()
                sdl.write(buf, 0, 1)
            }
            sdl.drain()
            sdl.stop()
            sdl.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
