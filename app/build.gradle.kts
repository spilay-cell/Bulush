plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.kotlin.compose)
}

kotlin {
    jvm("desktop")

    sourceSets {
        val desktopMain by getting {
            dependencies {
                implementation(compose.desktop.currentOs)
                implementation(libs.kotlinx.coroutines.core)
                
                // Using standard Compose libraries directly
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.material3)
                implementation(compose.ui)
                implementation(compose.components.resources)
                implementation(compose.components.uiToolingPreview)
                
                // Keep viewmodel for compose
                implementation(libs.androidx.lifecycle.viewmodel)
                implementation(libs.androidx.lifecycle.viewmodel.compose)
                implementation(libs.androidx.lifecycle.runtime.compose)
            }
        }
        val commonMain by getting {
            // Keep common dependencies if needed, or simply dump everything in desktopMain 
            // since we removed commonMain from our source roots inside build. gradle logic, 
            // wait, commonMain is initialized by default in KMP. 
        }
    }
}

compose.desktop {
    application {
        mainClass = "MainKt"
        nativeDistributions {
            targetFormats(
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Exe,
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Deb,
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.Rpm,
                org.jetbrains.compose.desktop.application.dsl.TargetFormat.AppImage
            )
            packageName = "bulu"
            packageVersion = "1.0.0"
            description = "Bulu - Yarışma ve Soru Uygulaması"
            copyright = "© 2026 Bulu"
            vendor = "Bulu"
            
            linux {
                shortcut = true
                appCategory = "Education"
                iconFile.set(project.file("src/desktopMain/resources/logo.png"))
            }
            windows {
                shortcut = true
                iconFile.set(project.file("src/desktopMain/resources/logo.png"))
            }

            buildTypes.release.proguard {
                isEnabled.set(false)
            }
        }
    }
}
