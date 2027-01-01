import gg.maul.gametest.gradle.GameTest
import gg.maul.gametest.gradle.MinecraftClasspath

plugins {
    `java-base`
}

val plugin = files(GameTest::class.java.protectionDomain.codeSource.location)
val gameTests = sourceSets.create("gametest")
dependencies.add(gameTests.compileOnlyConfigurationName, plugin)

val gameTest = tasks.register<GameTest>("gametest") {
    group = "verification"
    description = "Plays game tests with real Minecraft clients."

    tests.from(gameTests.java)
    classpath.from(plugin, gameTests.output, MinecraftClasspath.init(project))
    outputDirectory = layout.buildDirectory.dir("gametest")
    clientDirectory = layout.projectDirectory.dir(".gradle/gametest")
    startServers = true
    reuseClients = true
    serverProject = layout.settingsDirectory
    gradleHome = gradle.gradleHomeDir

    option("skipMultiplayerWarning", true)
    option("tutorialStep", "none")
    option("soundCategory_master", 0.0)
}

extensions.add("gametest", gameTest.get())
