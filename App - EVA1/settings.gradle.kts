// En este archivo configuré los repositorios desde donde Android Studio descarga las librerías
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

// Aquí le puse el nombre principal al proyecto y enlacé el módulo app
rootProject.name = "Restaurant"
include(":app")
