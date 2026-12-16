plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "io.termoio.app"
    compileSdk = 35
    defaultConfig {
        applicationId = "io.termoio.app"
        minSdk = 26
        // API 34 para o protótipo de distribuição direta; revisar antes da publicação.
        targetSdk = 34
        versionCode = 13
        versionName = "0.7.5-alpha"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    // A mesma interface aprovada é empacotada, sem cópias manuais divergentes.
    sourceSets.getByName("main").assets.srcDir("../../frontend")
    lint { abortOnError = true }
}
// Impedir a produção de um APK vazio se os arquivos de interface não estiverem presentes.
tasks.named("preBuild") {
    doFirst {
        val root = project.file("../../frontend")
        listOf("index.html", "css/app.css", "js/core.js", "js/app.js").forEach {
            check(root.resolve(it).isFile) { "Frontend ausente: $it" }
        }
    }
}
dependencies {
    implementation("androidx.webkit:webkit:1.12.1")
    testImplementation("junit:junit:4.13.2")
}
