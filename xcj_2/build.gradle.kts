plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
}

tasks.register("validateGameContent") {
    group = "verification"
    description = "Runs static content lint rules LINT-01 through LINT-08 on app/src/main/assets/game_data"
    dependsOn(":tools:content-validator:run")
}
