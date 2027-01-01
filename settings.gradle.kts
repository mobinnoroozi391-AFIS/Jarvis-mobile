pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    // Use a newer D8/R8 than the one bundled with AGP 8.9.2.
    // LiteRT-LM 0.21.0 contains Java 25 class files (major version 69).
    // R8 9.3.1 understands that class-file version while keeping the
    // existing Android Gradle Plugin and Kotlin toolchain unchanged.
    buildscript {
        repositories {
            google()
            mavenCentral()
        }
        dependencies {
            classpath("com.android.tools:r8:9.3.1")
        }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "JARVIS Mobile"
include(":app")
