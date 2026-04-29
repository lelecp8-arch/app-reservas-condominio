pluginManagement {
    repositories {
        google()
        // Esta linha é essencial
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        // E esta linha também é essencial
        mavenCentral()
    }
}

rootProject.name = "AppCondominio"
include(":app")