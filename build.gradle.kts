plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.detekt)
    alias(libs.plugins.spotless)
}

spotless {
    kotlin {
        target("app/src/**/*.kt")
        targetExclude("**/build/**")
        ktlint("1.5.0").editorConfigOverride(
            mapOf(
                "ktlint_code_style" to "ktlint_official",
                "ktlint_function_naming_ignore_when_annotated_with" to "Composable",
                "ktlint_standard_no-wildcard-imports" to "disabled",
                "ktlint_standard_class-signature" to "disabled",
                "ktlint_standard_function-signature" to "disabled",
                "ktlint_standard_function-expression-body" to "disabled",
                "ktlint_standard_multiline-expression-wrapping" to "disabled",
                "ktlint_standard_chain-method-continuation" to "disabled",
                "ktlint_standard_property-wrapping" to "disabled",
                "ktlint_standard_trailing-comma-on-call-site" to "disabled",
                "ktlint_standard_trailing-comma-on-declaration-site" to "disabled",
                "ktlint_standard_no-empty-first-line-in-class-body" to "disabled",
                "ktlint_standard_no-empty-first-line-in-method-body" to "disabled",
                "ktlint_standard_string-template-indent" to "disabled",
                "ktlint_standard_multiline-string-closing-quotes" to "disabled",
                "ktlint_standard_blank-line-before-declaration" to "disabled",
                "ktlint_standard_if-else-bracing" to "disabled",
                "ktlint_standard_string-template" to "disabled",
                "ktlint_standard_argument-list-wrapping" to "disabled",
                "ktlint_standard_parameter-list-wrapping" to "disabled",
                "max_line_length" to "120",
            ),
        )
    }
    kotlinGradle {
        target("*.kts", "app/*.kts")
        ktlint("1.5.0")
    }
}

detekt {
    buildUponDefaultConfig = true
    allRules = false
    config.setFrom(files("$rootDir/config/detekt/detekt.yml"))
    source.setFrom(files("app/src/main/java", "app/src/test/java"))
}
