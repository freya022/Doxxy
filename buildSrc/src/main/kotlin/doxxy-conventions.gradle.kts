plugins {
    kotlin("jvm")
}

group = "dev.freya02"
version = "2.5"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll(
            "-Xname-based-destructuring=complete",
            "-Xreturn-value-checker=check",
        )
    }
}
