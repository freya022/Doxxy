rootProject.name = "doxxy"

@Suppress("UnstableApiUsage")
dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        mavenCentral()

        exclusiveContent {
            forRepository {
                maven("https://jitpack.io")
            }

            filter {
                includeModule("com.github.freya022", "remark-java")
            }
        }

        exclusiveContent {
            forRepository {
                maven("https://jitpack.io")
            }

            filter {
                includeModule("io.github.freya022", "JDA")
            }
        }

        exclusiveContent {
            forRepository {
                maven("https://repo.freya02.dev/snapshots") {
                    mavenContent { snapshotsOnly() }
                }
            }

            filter {
                includeVersionByRegex("""\Qio.github.freya022\E""", ".+", "[a-f0-9]{40}-SNAPSHOT")
            }
        }
    }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

include(":doxxy-commons")
include(":doxxy-docs")
include(":doxxy-bot")
include(":doxxy-backend")
include(":doxxy-github-client")
