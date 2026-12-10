plugins {
    application
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    implementation(project(":shared:core"))
    implementation(libs.kotlinx.coroutines.core)
}

application {
    mainClass.set("com.fenix.reels.desktop.worker.WorkerMainKt")
}


tasks.withType<JavaExec>().configureEach {
    workingDir = rootProject.projectDir
}
