plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
}

dependencies {
    implementation(project(":shared:core"))
    implementation(project(":shared:database"))
    implementation(project(":shared:router"))
    implementation(libs.compose.desktop)
    implementation(libs.compose.material3)
    implementation(libs.kotlinx.coroutines.core)
}

compose.desktop {
    application {
        mainClass = "com.fenix.reels.desktop.app.MainKt"
    }
}


tasks.withType<JavaExec>().configureEach {
    workingDir = rootProject.projectDir
}
