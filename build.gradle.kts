import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

plugins {
    `maven-publish`
    `java-library`
    id("com.gradleup.shadow") version "9.0.0-rc3"
}

group = "net.cfh.vault"
val vuApiVersion: String = providers.gradleProperty("plugin_version").get()
val vuRelVersion: String = ".0"
version = vuApiVersion.plus(vuRelVersion)
description = "VaultUnlocked is a Chat, Permissions & Economy API to allow plugins to more easily" +
        " hook into these systems without needing to hook each individual system themselves."
val vuWebsite: String = "https://cfh.dev"
val javaVersion = 25

repositories {
    mavenCentral()
    maven("https://repo.euphyllia.moe/repository/maven-public/") {
        name = "Fidorial"
    }
    maven("https://repo.codemc.io/repository/creatorfromhell/") {
        name = "VaultUnlocked"
    }
}

dependencies {
    compileOnly(libs.jetbrains.annotations)
    compileOnly(libs.jspecify)
    compileOnly("fr.fidorial:fidorial-api:${providers.gradleProperty("fidorial_api_version").get()}")
    shadow(libs.vault.unlocked.api)
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(javaVersion)
    }
    withSourcesJar()
}

tasks.named<ProcessResources>("processResources") {
    val replaceProperties = mapOf(
        "plugin_version" to version.toString(),
        "plugin_main_entrypoint" to providers.gradleProperty("plugin_main_entrypoint").get(),
        "plugin_author" to providers.gradleProperty("plugin_author").get()
    )
    filesMatching("fidorial.json") {
        expand(replaceProperties)
    }
    inputs.properties(replaceProperties)
}

tasks.withType<Jar> {
    manifest {
        attributes["Specification-Title"] = rootProject.name
        attributes["Specification-Version"] = version
        attributes["Implementation-Title"] = project.name
        attributes["Implementation-Version"] = providers.environmentVariable("COMMIT_SHA_SHORT")
            .map { "${version}-${it}" }.getOrElse(version.toString())
    }
}

tasks.named<ShadowJar>("shadowJar") {
    archiveFileName.set("VaultUnlocked-Fidorial-${version}.jar")
    archiveClassifier.set("")
    // Fidorial classes and Brigadier are provided by the server, never shaded.
    configurations = listOf(project.configurations.shadow.get())
}

tasks.named<Jar>("jar") {
    archiveFileName.set("original-VaultUnlocked-Fidorial-${version}.jar")
}

tasks.named("assemble") {
    dependsOn(tasks.named("shadowJar"))
}

publishing {
    publications.create<MavenPublication>("maven") {
        from(components["shadow"])
        pom {
            name = project.name
            description = project.description
            url = vuWebsite
            organization {
                name = "The New Economy"
                url = "https://tnemc.net"
            }
            licenses {
                license {
                    name = "GNU Lesser General Public License, Version 3 (LGPL-3.0)"
                    url = "https://www.gnu.org/licenses/lgpl-3.0.html"
                }
            }
            developers {
                developer {
                    id = "creatorfromhell"
                    name = "Daniel \"creatorfromhell\" Vidmar"
                    url = "https://cfh.dev"
                    organization = "The New Economy"
                    organizationUrl = "https://tnemc.net"
                    timezone = "America/New_York"
                    roles.add("Developer")
                }
            }
            scm {
                connection = "scm:git:git://github.com/TheNewEconomy/VaultUnlocked-Fidorial.git"
                developerConnection = "scm:git:git@github.com:TheNewEconomy/VaultUnlocked-Fidorial.git"
                url = "https://github.com/TheNewEconomy/VaultUnlocked-Fidorial"
            }
            issueManagement {
                system = "GitHub"
                url = "https://github.com/TheNewEconomy/VaultUnlocked-Fidorial/issues"
            }
        }
    }
    repositories {
        maven {
            name = "CodeMC"
            url = uri("https://repo.codemc.io/repository/creatorfromhell/")
            val mavenUsername = System.getenv("GRADLE_PROJECT_MAVEN_USERNAME")
            val mavenPassword = System.getenv("GRADLE_PROJECT_MAVEN_PASSWORD")
            if (mavenUsername != null && mavenPassword != null) {
                credentials {
                    username = mavenUsername
                    password = mavenPassword
                }
            }
        }
    }
}
