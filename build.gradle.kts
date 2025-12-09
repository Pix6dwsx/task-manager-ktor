plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ktor)
    id("org.jetbrains.kotlin.plugin.serialization") version "2.0.0"
}

group = "com.pix6dwsx"
version = "0.0.1"

application {
    mainClass = "io.ktor.server.netty.EngineMain"
}

repositories {
    mavenCentral()
}

val ktorVersion = "3.0.0"
val logbackVersion = "1.5.6" // безопасная ветка

dependencies {
    // Ktor
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.netty)

    // Конфиг через YAML
    implementation(libs.ktor.server.config.yaml)

    // Логи: SLF4J-биндинг (обязательно должен быть в runtime)
    implementation("ch.qos.logback:logback-classic:$logbackVersion")

    // JSON + обработчик ошибок
    implementation("io.ktor:ktor-server-content-negotiation-jvm:$ktorVersion")
    implementation("io.ktor:ktor-serialization-kotlinx-json-jvm:$ktorVersion")
    implementation("io.ktor:ktor-server-status-pages-jvm:$ktorVersion")


    // Тесты
    testImplementation(libs.ktor.server.test.host)
    testImplementation(libs.kotlin.test.junit)
}

/**
 * Фиксируем версию logback, чтобы не подтянулась 1.4.x транзитивно,
 * но НИЧЕГО не исключаем глобально.
 */
configurations.configureEach {
    resolutionStrategy.eachDependency {
        if (requested.group == "ch.qos.logback") {
            useVersion(logbackVersion)
            because("avoid CVEs in logback 1.4.x")
        }
    }
    resolutionStrategy.force(
        "ch.qos.logback:logback-classic:$logbackVersion",
        "ch.qos.logback:logback-core:$logbackVersion"
    )
}

kotlin {
    jvmToolchain(17)
}