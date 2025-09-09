// Define plugins que poderão ser usados nos módulos, com suas versões
plugins {
    id("com.android.application") version "8.12.2" apply false   // Plugin Android para apps
    id("org.jetbrains.kotlin.android") version "1.9.24" apply false // Plugin Kotlin para Android
    id("com.google.gms.google-services") version "4.4.2" apply false // Plugin do Firebase (Google Services)
}

allprojects {
    // 🔹 Garante que todos os módulos usem Java 17
    tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
        kotlinOptions {
            jvmTarget = "17"
        }
    }

    tasks.withType<JavaCompile>().configureEach {
        sourceCompatibility = JavaVersion.VERSION_17.toString()
        targetCompatibility = JavaVersion.VERSION_17.toString()
    }
}
