plugins {
    application
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
}

dependencies {
    implementation(project(":shared:core"))
    implementation(project(":shared:database"))
    implementation(project(":shared:network"))
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.netty)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.ktor.server.call.logging)
    implementation(libs.ktor.server.status.pages)
    implementation(libs.kotlinx.coroutines.core)
}

application {
    mainClass.set("com.fenix.reels.desktop.server.ServerMainKt")
}


tasks.withType<JavaExec>().configureEach {
    workingDir = rootProject.projectDir
}
