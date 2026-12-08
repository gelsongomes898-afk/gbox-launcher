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

rootProject.name = "gbox-terminal"

include(":app")

include(":core:common")
include(":core:designsystem")
include(":core:model")
include(":core:pty")
include(":core:bootstrap")
include(":core:filesystem")
include(":core:shizuku")

include(":feature:terminal")
include(":feature:editor")
include(":feature:preview")
include(":feature:workspace")
include(":feature:settings")
