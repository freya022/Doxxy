plugins {
    id("doxxy-conventions")
    id("doxxy-app-conventions")

    alias(libs.plugins.kotlinx.serialization)
}

dependencies {
    implementation(projects.doxxy.doxxyCommons)
    implementation(projects.doxxy.doxxyDocs)
    implementation(projects.doxxy.doxxyGithubClient)

    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.debug)

    implementation(libs.bundles.slf4j)
    implementation(libs.logback.classic)
    implementation(libs.kotlinLogging)

    implementation(libs.jda) {
        exclude(module = "opus-java")
        exclude(module = "tink")
    }
    implementation(libs.botcommands)
    implementation(libs.botcommands.jda.ktx)
    runtimeOnly(libs.botcommands.method.accessors.classfile)

    implementation(libs.postgresql)
    implementation(libs.hikaricp)
    implementation(libs.flyway.core)
    runtimeOnly(libs.flyway.database.postgresql)

    implementation(libs.java.string.similarity)

    implementation(libs.kotlinx.serialization.json)

    implementation(libs.jackson.dataformat.toml)

    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.ktor.client.content.negotiation)

    implementation(libs.ktor.serialization.kotlinx.json)

    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.server.netty)

    implementation(libs.jsoup)

    implementation(libs.remark.java)

    implementation(libs.javaparser.symbol.solver.core)

    testImplementation(libs.bundles.junit)
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.mockk)
    runtimeOnly(libs.bytebuddy)
}

tasks.withType<Test> {
    useJUnitPlatform()
}

jib {
    from {
        image = "docker://doxxy-bot-eclipse-temurin:27-jre"
    }

    to {
        image = "ghcr.io/freya022/doxxy-bot"
    }

    container {
        mainClass = "dev.freya02.doxxy.bot.Main"
        jvmFlags = listOf("-XX:+EnableDynamicAgentLoading", "--enable-native-access=ALL-UNNAMED")
    }
}
