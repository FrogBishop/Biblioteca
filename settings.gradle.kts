pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/")
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
        maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.9.8"
    // Bridges the remapping Loom used before 26.1 and the unobfuscated Loom used after.
    id("dev.kikugie.loom-back-compat") version "0.4.2"
}

val allVersions = listOf(
    "20w14infinite",
    "1.16.5", "1.17", "1.17.1",
    "1.18", "1.18.1", "1.18.2",
    "1.19", "1.19.1", "1.19.2", "1.19.3", "1.19.4",
    "1.20", "1.20.1", "1.20.2", "1.20.3",
    "1.20.4", "1.20.5", "1.20.6",
    "1.21", "1.21.1", "1.21.2", "1.21.3", "1.21.4",
    "1.21.5", "1.21.6", "1.21.7", "1.21.8",
    "1.21.9", "1.21.10", "1.21.11",
    "26.1", "26.1.1", "26.1.2", "26.2", "26.3", "26.4", "26.4.1",
)

// Render and networking ABIs change within the former broad groups. Each release
// gets an exact-version full artifact and a matching no-render artifact.
val selected = when {
    System.getenv("SC_VERSIONS") != null -> System.getenv("SC_VERSIONS")!!
        .split(',').map { it.trim() }.filter { it.isNotEmpty() }
    else -> allVersions
}.toMutableList().apply {
    require(all { it in allVersions }) { "Unknown Minecraft node in SC_VERSIONS" }
    if ("26.3" !in this) add("26.3")
}

stonecutter {
    create(rootProject) {
        for (node in selected.distinct()) {
            // This April Fools snapshot predates the stable 1.16 dimension/network APIs.
            version(node, if (node == "20w14infinite") "1.16-alpha.20.13.inf" else node)
        }
        vcsVersion = "26.3"
    }
}

rootProject.name = "biblioteca"
