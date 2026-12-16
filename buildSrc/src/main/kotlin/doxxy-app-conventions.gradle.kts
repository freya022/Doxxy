import com.google.cloud.tools.jib.gradle.JibTask

plugins {
    kotlin("jvm")
    id("com.google.cloud.tools.jib")
}

tasks.withType<JibTask>().configureEach {
    notCompatibleWithConfigurationCache("because https://github.com/GoogleContainerTools/jib/issues/3132")
}
