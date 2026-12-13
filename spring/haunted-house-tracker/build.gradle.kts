import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin("jvm")
    kotlin("plugin.spring")
    id("org.springframework.boot")
    id("io.spring.dependency-management")
}

// Keep Jackson on the 3.x line pinned in gradle/libs.versions.toml (the Spring Boot BOM reads this).
extra["jackson-bom.version"] = libs.versions.jackson.get()

dependencies {
    implementation(libs.spektr.dsl)
    implementation(libs.kotlin.logging)
    implementation(project(":common"))
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.spring.boot.starter.webflux)
    implementation(libs.spring.ws.core)
    implementation(libs.jakarta.xml.bind.api)
    implementation(libs.jaxb.runtime)
    implementation(libs.reactor.kotlin.extensions)
    implementation(libs.kotlin.reflect)
    implementation(libs.kotlinx.coroutines.reactor)
    implementation(libs.jackson.annotations)
    implementation(libs.jackson.module.kotlin)

    annotationProcessor(libs.spring.boot.configuration.processor)

    testImplementation(libs.spektr.test)
    testImplementation(libs.spring.boot.starter.actuator.test)
    testImplementation(libs.spring.boot.starter.webflux.test)
    testImplementation(libs.spring.boot.testcontainers)
    testImplementation(libs.testcontainers)
    testImplementation(libs.testcontainers.junit.jupiter)
    testImplementation(libs.mockito.kotlin)
    testImplementation(libs.reactor.test)
    testImplementation(libs.kotlin.test.junit5)
    testImplementation(libs.kotlinx.coroutines.test)
    testRuntimeOnly(libs.junit.platform.launcher)
}

val compileKotlin: KotlinCompile by tasks

compileKotlin.compilerOptions {
    freeCompilerArgs.set(listOf("-Xannotation-default-target=param-property"))
}

// The tests start the spektr:local image; pullSpektrImage (root build) provides it.
tasks.test {
    useJUnitPlatform()
    dependsOn(rootProject.tasks.named("pullSpektrImage"))
}
