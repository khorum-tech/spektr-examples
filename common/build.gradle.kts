plugins {
    kotlin("jvm")
}

// Plain Kotlin: no framework, so the Spring examples and any later ones can share these classes.
dependencies {
    implementation(platform(libs.jackson.bom))
    implementation(libs.jakarta.xml.bind.api)
    implementation(libs.jackson.annotations)
    implementation(libs.kotlin.logging)
}
