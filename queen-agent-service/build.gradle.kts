plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.shadow)
}

group = "ru.ikrom.mirea.queens"
version = "1.0.0"

dependencies {
    implementation(project(":shared-domain"))
    implementation(project(":shared-protocol"))
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.netty)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.server.status.pages)
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.cio)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.logback.classic)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
}

tasks.shadowJar {
    archiveClassifier.set("")
    archiveBaseName.set("queen-agent")
    manifest {
        attributes["Main-Class"] = "ru.ikrom.mirea.queens.agent.MainKt"
    }
    mergeServiceFiles()
}
