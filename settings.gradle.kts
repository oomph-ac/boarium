rootProject.name = "boarium"

include(":proxy")
include(":boar")
include(":app")

// Builds against the Boar checkout beside this one when there is one, in place of the published snapshot. -PboarDir names another folder.
val boarDir = providers.gradleProperty("boarDir").orNull
val localBoar = file(boarDir ?: "../Boar")
require(boarDir == null || localBoar.isDirectory) { "boarDir: $localBoar is not a folder" }
if (localBoar.isDirectory) {
    includeBuild(localBoar) {
        // Naming the modules lets Gradle skip configuring Boar for tasks that do not need it.
        dependencySubstitution {
            substitute(module("ac.boar:common")).using(project(":common"))
            substitute(module("ac.boar:bedrock")).using(project(":bedrock"))
            substitute(module("ac.boar:api")).using(project(":api"))
        }
    }
}
