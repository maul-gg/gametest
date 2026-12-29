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

## Usage

Add a Java file to `src/gametest/java`:

```java
import gg.maul.gametest.Player;

void main() throws Exception {
    var tester = new Player("Tester");
    tester.join("localhost");
    tester.takeScreenshot("joined");
}
```

See [`Player`](src/main/java/gg/maul/gametest/Player.java) for everything a player can do.

### Configuration reference

| Setting               | What it sets                                            | Default                     |
| --------------------- | ------------------------------------------------------- | --------------------------- |
| `resourcePack`        | Folder or zip of the resource pack to play with         | None                        |
| `option(name, value)` | A Minecraft setting, named as in `options.txt`          | No sound, no tutorial       |
| `outputDirectory`     | Folder for the screenshots and logs                     | `build/gametest`            |

## Run

Start your server in offline mode. Then run:

```bash
./gradlew gametest               # all game tests
./gradlew gametest --test=Name   # one game test
```

The first run downloads Minecraft 26.4.1 from Mojang, about 200 MB.

Find the screenshots and logs in `build/gametest`, in a folder for each player.
