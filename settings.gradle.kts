pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        // Locally staged Robolectric runtimes keep JVM tests deterministic when
        // Maven Central rate-limits CI runners (HTTP 429).
        mavenLocal()
        google()
        mavenCentral()
    }
}

rootProject.name = "Doraeffectz"
include(":app")
include(":baselineprofile")
