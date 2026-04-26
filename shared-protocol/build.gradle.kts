plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.kotlinSerialization)
}

group = "ru.ikrom.mirea.queens"
version = "1.0.0"

dependencies {
    implementation(libs.kotlinx.serialization.json)
    implementation(project(":shared-domain"))
}
