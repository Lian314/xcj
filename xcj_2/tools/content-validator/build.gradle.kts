plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
    application
}

kotlin {
    jvmToolchain(17)
}

application {
    mainClass.set("com.xcj2.tools.validator.ContentValidatorMainKt")
}

dependencies {
    implementation(project(":core-model"))
    implementation(project(":core-data"))
    implementation(project(":core-script"))
    implementation(libs.kotlinx.serialization.json)
    testImplementation(libs.junit5.jupiter)
    testRuntimeOnly(libs.junit5.platform.launcher)
}

tasks.named<JavaExec>("run") {
    args = listOf(rootProject.file("app/src/main/assets/game_data").absolutePath)
}

tasks.test {
    useJUnitPlatform()
}
