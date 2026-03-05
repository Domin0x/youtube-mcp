plugins {
    kotlin("jvm") version "2.1.0"
    application
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

group = "com.example"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    // MCP SDK
    implementation("io.modelcontextprotocol:kotlin-sdk:0.8.3")

    // YouTube Data API v3
    implementation("com.google.apis:google-api-services-youtube:v3-rev20251217-2.0.0")

    // Google OAuth (desktop flow with local callback server)
    implementation("com.google.oauth-client:google-oauth-client-jetty:1.36.0")

    // Logging: SLF4J + Logback (stderr only)
    implementation("ch.qos.logback:logback-classic:1.5.6")

    // Test
    testImplementation(kotlin("test"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
    testImplementation("io.mockk:mockk:1.13.10")
}

application {
    mainClass.set("MainKt")
}

tasks.test {
    useJUnitPlatform()
}

tasks.shadowJar {
    archiveBaseName.set("youtube-mcp")
    archiveClassifier.set("all")
    archiveVersion.set("")
    mergeServiceFiles()
}

kotlin {
    jvmToolchain(23)
}
