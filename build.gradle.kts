plugins {
    id("org.jetbrains.kotlin.jvm") version "2.1.21"
}

group = "com.fx"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {

    // Jsoup (Crawler)
    implementation("org.jsoup:jsoup:1.21.2")

    // Ktor Client (논블로킹 HTTP)
    implementation("io.ktor:ktor-client-cio:2.3.6")
    implementation("org.slf4j:slf4j-simple:2.0.13")

    // Coroutine
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactor:1.7.3")

    testImplementation("org.jetbrains.kotlin:kotlin-test")
}

kotlin {
    jvmToolchain(21)
}