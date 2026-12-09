import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm") version "2.4.21"
    application
}

repositories {
    mavenCentral()
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

application {
    mainClass.set("MainKt")
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}

val verifyCampus = tasks.register<JavaExec>("verifyCampus") {
    group = "verification"
    description = "Verifies seeded data and campus service behavior."
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("verification.CampusServicesCheck")
}

tasks.test {
    // The checks run as a Kotlin main so the IntelliJ module needs only the Kotlin runtime.
    failOnNoDiscoveredTests.set(false)
    dependsOn(verifyCampus)
}

for (member in listOf("A", "B")) {
    tasks.register<JavaExec>("demoMember$member") {
        group = "application"
        description = "Runs the independent Member $member console demo."
        classpath = sourceSets.test.get().runtimeClasspath
        mainClass.set("demo.Member${member}Demo")
        standardInput = System.`in`
    }
}
