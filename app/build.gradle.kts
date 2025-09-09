plugins {
    id("com.android.application")                // Aplica o plugin de app Android
    id("org.jetbrains.kotlin.android")           // Habilita Kotlin no módulo Android
    id("com.google.gms.google-services")         // Integra Google/Firebase ao projeto
}

android {
    namespace = "com.example.iwanttobelieve"     // Namespace (coincide com o pacote base)
    compileSdk = 34                               // API alvo de compilação

    defaultConfig {
        applicationId = "com.example.iwanttobelieve" // ID do app
        minSdk = 24                                   // Mínimo Android 7.0
        targetSdk = 34                                // API alvo de execução
        versionCode = 1                               // Versão interna
        versionName = "1.0"                           // Versão visível ao usuário
    }

    buildTypes {
        release {
            isMinifyEnabled = false                  // Desativa minificação no release (pode ativar depois)
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"), // Regras padrão do ProGuard
                "proguard-rules.pro"                                     // Regras adicionais (arquivo já existe)
            )
        }
    }

    buildFeatures {
        compose = true                               // Habilita Jetpack Compose
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"    // Versão do KTX/Compose Compiler
    }

    // 🔹 Ajuste para resolver erro do Java 1.8 vs Kotlin 17
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"                             // Alvo da JVM para Kotlin
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"  // Remove licenças duplicadas de libs
        }
    }
}

dependencies {
    // BOM do Compose para alinhar versões entre os artefatos Compose
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))

    // Núcleo Android + ciclo de vida + Activity Compose
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")
    implementation("androidx.activity:activity-compose:1.9.1")

    // UI Compose (básico + preview) e Material 3
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")

    // Navigation Compose (iremos usar para o NavHost das telas)
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // Coil para carregar imagens (posts e avatar)
    implementation("io.coil-kt:coil-compose:2.6.0")

    // Coroutines (para operações assíncronas)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // Firebase via BOM (mantém versões compatíveis entre os serviços)
    implementation(platform("com.google.firebase:firebase-bom:33.2.0"))
    implementation("com.google.firebase:firebase-auth-ktx")      // Autenticação
    implementation("com.google.firebase:firebase-firestore-ktx") // Banco NoSQL
    implementation("com.google.firebase:firebase-storage-ktx")   // Armazenamento de imagens

    // Dependências de debug/testes (opcionais, úteis no desenvolvimento)
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.06.00"))
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")


    implementation("androidx.compose.material:material-icons-extended")
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.11.0")
    implementation("com.google.firebase:firebase-firestore:24.9.1")
    implementation("com.google.firebase:firebase-auth:22.3.0")
}
