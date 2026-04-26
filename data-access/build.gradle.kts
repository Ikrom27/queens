plugins {
    alias(libs.plugins.kotlinJvm)
}

group = "ru.ikrom.mirea.queens"
version = "1.0.0"

dependencies {
    implementation(libs.kotlinx.serialization.json)
    implementation(project(":shared-domain"))
    implementation("org.postgresql:postgresql:42.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
}
