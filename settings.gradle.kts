pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "fenix-reels"

include(":shared:core")
include(":shared:security")
include(":shared:network")
include(":shared:media")
include(":shared:skills")
include(":shared:router")
include(":shared:database")
include(":desktop:app")
include(":desktop:server")
include(":desktop:worker")
