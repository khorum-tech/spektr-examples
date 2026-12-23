plugins {
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.spring) apply false
    alias(libs.plugins.spring.boot) apply false
    alias(libs.plugins.spring.dependency.management) apply false
    alias(libs.plugins.spektr) apply false
}

// Every module builds on Java 21. Folders that only group modules (such as spring/) have no build file.
subprojects {
    plugins.withId("org.jetbrains.kotlin.jvm") {
        extensions.configure<JavaPluginExtension> {
            toolchain {
                languageVersion = JavaLanguageVersion.of(21)
            }
        }
    }
}

// Pulls the Spektr image named in gradle/libs.versions.toml and tags it spektr:local, the image the
// example tests start. Skip it (-PspektrImage=local) to test an image you built yourself, for example
// from a Spektr checkout: ./gradlew :app:jibDockerBuild -Djib.to.image=spektr:local
tasks.register<Exec>("pullSpektrImage") {
    group = "docker"
    description = "Pulls docker.io/khorum/spektr at the catalog version and tags it spektr:local"
    val image = "docker.io/khorum/spektr:${libs.versions.spektr.image.get()}"
    onlyIf { providers.gradleProperty("spektrImage").orNull != "local" }
    commandLine("sh", "-c", "docker pull '$image' && docker tag '$image' spektr:local")
}
