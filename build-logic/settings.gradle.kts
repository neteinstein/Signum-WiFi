pluginManagement {
    // Explicit, so a repository added by an init script cannot hide the Plugin Portal (kotlin-dsl). The
    // mirror comes first: the Portal redirects the Kotlin artifacts kotlin-dsl needs to Maven Central.
    repositories {
        maven("https://maven-central.storage-download.googleapis.com/maven2/") { name = "MavenCentralMirror" }
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        // Google's mirror of Maven Central first: Central answers CI runners with 429 Too Many Requests
        // often enough to fail a release. Central stays as the fallback.
        maven("https://maven-central.storage-download.googleapis.com/maven2/") { name = "MavenCentralMirror" }
        mavenCentral()
        gradlePluginPortal()
    }
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "build-logic"
include(":convention")
