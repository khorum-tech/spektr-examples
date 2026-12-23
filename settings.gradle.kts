rootProject.name = "spektr-examples"

pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}

// Shared domain classes, free of any framework so every example can use them.
include("common")

// Spring Boot examples: two apps that call each other (REST and SOAP), each with a test-api module
// that builds the endpoint JAR Spektr loads to stand in for the other app.
include(
    "spring:ghost-book",
    "spring:ghost-book:test-api",
    "spring:haunted-house-tracker",
    "spring:haunted-house-tracker:test-api",
)
