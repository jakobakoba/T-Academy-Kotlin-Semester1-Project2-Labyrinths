plugins {
    kotlin("jvm") version "2.2.0"
    application
    id("com.github.johnrengelman.shadow") version "8.1.0"
}

group = "academy"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation(kotlin("stdlib"))

    // picocli — CLI библиотека
    implementation("info.picocli:picocli:4.7.0")

    // SLF4J API
    implementation("org.slf4j:slf4j-api:2.0.13")

    // Реализация логгера (Simple Logger — можно заменить на logback или log4j2)
    implementation("org.slf4j:slf4j-simple:2.0.13")

    // Jackson YAML (YAML parsing)
    implementation("com.fasterxml.jackson.core:jackson-databind:2.16.1")
    implementation("com.fasterxml.jackson.dataformat:jackson-dataformat-yaml:2.16.1")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.16.1")

    // Тестирование (по желанию)
    testImplementation("org.junit.jupiter:junit-jupiter:5.9.3")
    testImplementation("org.assertj:assertj-core:3.24.2")
    testImplementation(kotlin("test"))
}

application {
    mainClass.set("ApplicationKt") // Имя файла без `Kt`: Application.kt → ApplicationKt
}
tasks.shadowJar {
    archiveFileName.set("app.jar")
    mergeServiceFiles()
    manifest {
        attributes(Pair("Main-Class", application.mainClass.get()))
    }
}
tasks.test {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(24)
}
