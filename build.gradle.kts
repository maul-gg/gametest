import org.gradle.plugin.compatibility.compatibility

plugins {
    `kotlin-dsl`
    alias(libs.plugins.axion.release)
    alias(libs.plugins.fabric.loom)
    alias(libs.plugins.plugin.publish)
}

scmVersion {
    versionCreator("simple")
    snapshotCreator { _, position -> "-${position.shortRevision}" }
}

group = "gg.maul"
version = scmVersion.version

dependencies {
    minecraft(libs.minecraft)
}

loom {
    runs.configureEach {
        generateRunConfig = false
    }
}

gradlePlugin {
    website = "https://github.com/maul-gg/gametest"
    vcsUrl = "https://github.com/maul-gg/gametest.git"

    plugins.configureEach {
        displayName = "gametest"
        description = "A Gradle plugin for testing Minecraft with a headless client."
        tags = listOf("minecraft", "testing")

        compatibility {
            features {
                configurationCache = true
            }
        }
    }
}
