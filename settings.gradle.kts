pluginManagement {
    // Declaramos explícitamente los plugins y versiones que usaremos
    plugins {
        id("com.google.gms.google-services") version "4.4.0"
        id("org.jetbrains.kotlin.jvm") version "1.9.10"
        id("org.jetbrains.kotlin.android") version "1.9.10"
        id("org.jetbrains.kotlin.kapt") version "1.9.10"
        id("org.jetbrains.kotlin.plugin.compose") version "1.9.10" // <-- Compose Compiler Gradle plugin requerido
    }
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "TechBolt-Tecsup"
include(":app")
