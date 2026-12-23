plugins {
    kotlin("jvm")
    id("org.khorum.oss.plugins.open.spektr")
}

val currentVersion = file("version.txt").readText().trim()
version = currentVersion

group = "org.khorum.oss.spektr.haunted-house-tracker"

dependencies {
    implementation(libs.spektr.dsl)
    implementation(platform(libs.jackson.bom))
    implementation(libs.kotlin.logging)
    implementation(project(":common"))
    implementation(libs.jackson.module.kotlin)
    implementation(libs.kotlin.reflect)
}

spektr {
    apiProvider {
        jarBaseName = "ghost-book-test-api"
        versionFile = "version.txt"
        dockerJarsDir = "spring/docker/endpoint-jars"
    }
}

tasks.build { dependsOn(tasks.cacheAndVersionJar) }

tasks.jar {
    enabled = false
}
