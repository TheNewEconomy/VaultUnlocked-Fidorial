pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://repo.euphyllia.moe/repository/maven-public/")
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "VaultUnlocked-Fidorial"


val fidorialSource = providers.gradleProperty("fidorialSource").orNull
if (!fidorialSource.isNullOrBlank()) {
    includeBuild(fidorialSource) {
        dependencySubstitution {
            substitute(module("fr.fidorial:fidorial-api")).using(project(":fidorial-api"))
        }
    }
}
