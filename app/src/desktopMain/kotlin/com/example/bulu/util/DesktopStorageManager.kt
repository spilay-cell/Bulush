package com.example.bulu.util

import java.io.File

object DesktopStorageManager : StorageManager {
    // Portable mode: search for "bulu_data" folder in multiple candidate locations
    private val baseDir: File = resolveBaseDir()

    private val saveFile = File(baseDir, "bulus_sorular_data.txt")
    private val explanationFile = File(baseDir, "bulus_explanation_data.txt")
    private val marqueeFile = File(baseDir, "bulus_marquee_data.txt")
    private val userNotesFile = File(baseDir, "bulus_user_notes_data.txt")
    private val classRoomsFile = File(baseDir, "bulus_classrooms_data.txt")
    private val continuityFile = File(baseDir, "bulus_game_continuity.txt")
    private val timerConfigFile = File(baseDir, "bulus_timer_data.txt")

    private fun resolveBaseDir(): File {
        val candidateDirs = mutableListOf<File>()

        // 1. Current working directory
        candidateDirs.add(File(System.getProperty("user.dir")))

        // 2. Compose application resources directory (packaged apps)
        //    Typical structure: app/bulu/lib/app/resources -> go up to app/bulu
        try {
            System.getProperty("compose.application.resources.dir")?.let { resDir ->
                val resFile = File(resDir)
                resFile.parentFile?.parentFile?.let { appRoot ->
                    candidateDirs.add(appRoot)
                    candidateDirs.add(File(appRoot, "bin"))
                }
            }
        } catch (_: Exception) {}

        // 3. Linux: resolve actual executable location via /proc/self/exe
        try {
            val procExe = File("/proc/self/exe")
            if (procExe.exists()) {
                val exeDir = procExe.canonicalFile.parentFile
                if (exeDir != null) {
                    candidateDirs.add(exeDir)
                    exeDir.parentFile?.let { candidateDirs.add(it) }
                }
            }
        } catch (_: Exception) {}

        // 4. Windows/Generic: resolve via class code source location
        try {
            val codeSource = DesktopStorageManager::class.java.protectionDomain?.codeSource?.location
            if (codeSource != null) {
                val jarDir = File(codeSource.toURI()).parentFile
                if (jarDir != null) {
                    candidateDirs.add(jarDir)
                    jarDir.parentFile?.let { candidateDirs.add(it) }
                    jarDir.parentFile?.parentFile?.let { candidateDirs.add(it) }
                }
            }
        } catch (_: Exception) {}

        // Search each candidate for a writable "bulu_data" folder
        for (dir in candidateDirs) {
            val buluData = File(dir, "bulu_data")
            if (buluData.exists() && buluData.isDirectory && buluData.canWrite()) {
                println("[Buluş] Portatif veri dizini bulundu: ${buluData.absolutePath}")
                return buluData
            }
        }

        // No portable dir found, fall back to user home
        val homeDir = File(System.getProperty("user.home"))
        println("[Buluş] Portatif dizin bulunamadı, ana dizin kullanılıyor: ${homeDir.absolutePath}")
        return homeDir
    }

    override fun saveQuestions(content: String) {
        try {
            saveFile.writeText(content, Charsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace() // Log silently
        }
    }

    override fun loadQuestions(): String? {
        return try {
            if (saveFile.exists()) saveFile.readText(Charsets.UTF_8) else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override fun saveExplanation(content: String) {
        try {
            explanationFile.writeText(content, Charsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun loadExplanation(): String? {
        return try {
            if (explanationFile.exists()) explanationFile.readText(Charsets.UTF_8) else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override fun saveMarquee(content: String) {
        try {
            marqueeFile.writeText(content, Charsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun loadMarquee(): String? {
        return try {
            if (marqueeFile.exists()) marqueeFile.readText(Charsets.UTF_8) else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override fun saveUserNotes(content: String) {
        try {
            userNotesFile.writeText(content, Charsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun loadUserNotes(): String? {
        return try {
            if (userNotesFile.exists()) userNotesFile.readText(Charsets.UTF_8) else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }



    override fun saveClassRoomsData(content: String) {
        try {
            classRoomsFile.writeText(content, Charsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun loadClassRoomsData(): String? {
        return try {
            if (classRoomsFile.exists()) classRoomsFile.readText(Charsets.UTF_8) else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override fun saveContinuityData(content: String) {
        try {
            continuityFile.writeText(content, Charsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun loadContinuityData(): String? {
        return try {
            if (continuityFile.exists()) continuityFile.readText(Charsets.UTF_8) else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // YENİ METODLAR
    override fun saveContinuityData(identifier: String, content: String) {
        try {
            val file = getContinuityFileFor(identifier)
            file.writeText(content, Charsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun loadContinuityData(identifier: String): String? {
        return try {
            val file = getContinuityFileFor(identifier)
            if (file.exists()) file.readText(Charsets.UTF_8) else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override fun listSavedContinuityGames(): List<String> {
        val home = baseDir
        val prefix = "bulus_game_continuity_"
        val suffix = ".txt"
        
        val list = mutableListOf<String>()
        
        // Önce eski genel dosyayı kontrol et (Varsa listeye ekle)
        if (continuityFile.exists()) {
            list.add("Genel Kayıt")
        }

        home.listFiles { _, name -> name.startsWith(prefix) && name.endsWith(suffix) }?.forEach { file ->
            val id = file.name.removePrefix(prefix).removeSuffix(suffix)
            if (id.isNotEmpty()) {
                list.add(id)
            }
        }
        return list.distinct()
    }

    override fun renameContinuityData(oldIdentifier: String, newIdentifier: String) {
        try {
            val oldFile = getContinuityFileFor(oldIdentifier)
            if (oldFile.exists()) {
                val newFile = getContinuityFileFor(newIdentifier)
                oldFile.renameTo(newFile)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun deleteContinuityData(identifier: String) {
        try {
            if (identifier == "Genel Kayıt") {
                if (continuityFile.exists()) continuityFile.delete()
            } else {
                val file = getContinuityFileFor(identifier)
                if (file.exists()) file.delete()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getContinuityFileFor(identifier: String): File {
        // Dosya isminde geçersiz karakterleri temizle (Sınıf isimleri güvenli olmalı)
        // Türkçede kullanılan harfleri de dahil ettik: ÇŞĞÜÖİ
        val safeId = identifier.replace(Regex("[^a-zA-Z0-9ÇŞĞÜÖİçşğüöı_-]"), "_")
        return File(baseDir, "bulus_game_continuity_$safeId.txt")
    }

    override fun getCurrentDateString(): String {
        return java.time.LocalDateTime.now()
            .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
    }

    override fun getCurrentTimeMillis(): Long {
        return System.currentTimeMillis()
    }
    


    override fun saveTimerConfig(seconds: Int) {
        try {
            timerConfigFile.writeText(seconds.toString(), Charsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun loadTimerConfig(): Int? {
        return try {
            if (timerConfigFile.exists()) timerConfigFile.readText(Charsets.UTF_8).toIntOrNull() else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
