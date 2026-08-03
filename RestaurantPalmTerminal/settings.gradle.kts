pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "RestaurantPalmTerminal"
include(":app")

// When you're ready to wire in your real PalmID module, add it as a sibling
// module here, e.g.:
// include(":palmid")
// project(":palmid").projectDir = File("../PalmID/app")
// then add `implementation(project(":palmid"))` in app/build.gradle.kts
