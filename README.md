# gametest

A Gradle plugin for testing Minecraft with a headless client.

## Installation

Add the [Gradle Plugin Portal](https://plugins.gradle.org) to your `settings.gradle.kts`:

```kotlin
pluginManagement {
    repositories {
        gradlePluginPortal()
    }
}
```

Then add the plugin to your `build.gradle.kts`:

```kotlin
plugins {
    id("gg.maul.gametest") version "0.1.0"
}
```

Gradle must run on JDK 25. On Linux without a desktop, also install `libegl1` and `libgl1`.
