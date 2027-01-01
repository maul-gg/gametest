# AGENTS.md

gametest is a Gradle plugin that tests Minecraft with a headless client.

## Structure

| Package  | What it is                                                     |
| -------- | -------------------------------------------------------------- |
| The root | The API that game tests import. Everything else goes elsewhere |
| `gradle` | The Gradle task, which starts the servers and the runner       |
| `runner` | Plays the tests. Starts or reuses a client for each player     |
| `game`   | Runs inside Minecraft and answers the runner's queries         |

## Rules

### Code

- Write no comments, in code or in configuration.
