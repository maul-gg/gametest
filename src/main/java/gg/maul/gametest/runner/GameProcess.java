package gg.maul.gametest.runner;

import gg.maul.gametest.game.QueryServer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

final class GameProcess {
    private static final boolean REUSED = Boolean.parseBoolean(System.getenv("GAMETEST_REUSE_CLIENTS"));

    private final String player;
    private final Path directory;
    private final Path log;
    private final Path session;
    private final String options = System.getenv("GAMETEST_OPTIONS");
    private final String resourcePack = System.getenv("GAMETEST_RESOURCE_PACK");
    private long logStart;

    GameProcess(String player) throws IOException {
        this.player = player;
        directory = Files.createDirectories(Path.of(System.getenv("GAMETEST_CLIENT_DIRECTORY"), player));
        log = directory.resolve("log.txt");
        session = directory.resolve("session.txt");
    }

    Connection connect() throws IOException {
        var configuration = configuration();
        var running = findRunning(configuration);
        if (running != null) {
            logStart = Files.size(log);
            return running;
        }

        var address = start();
        Files.writeString(session, address + '\n' + configuration);
        return Connection.open(address);
    }

    void saveLog(Path file) throws IOException {
        var content = Files.readAllBytes(log);
        Files.write(file, Arrays.copyOfRange(content, (int) logStart, content.length));
    }

    private Connection findRunning(String configuration) throws IOException {
        if (Files.notExists(session)) return null;

        var lines = Files.readString(session).split("\n", 2);
        try {
            var connection = Connection.open(lines[0]);
            if (lines[1].equals(configuration)) return connection;

            connection.stopGame();
            return null;
        } catch (IOException _) {
            return null;
        }
    }

    private String start() throws IOException {
        Files.deleteIfExists(directory.resolve("servers.dat"));
        Files.writeString(directory.resolve("options.txt"), options);
        Files.writeString(directory.resolve("java.security"), "jdk.jar.disabledAlgorithms=RSA");

        var builder = new ProcessBuilder(command()).directory(directory.toFile()).redirectError(log.toFile());
        builder.environment().put("SDL_VIDEO_DRIVER", "offscreen");

        var process = builder.start();
        if (!REUSED) Runtime.getRuntime().addShutdownHook(new Thread(process::destroyForcibly));

        try (var output = process.inputReader()) {
            var address = output.readLine();
            if (address == null) throw new IOException("Minecraft has not started, see " + log);
            return address;
        }
    }

    private String configuration() throws IOException {
        var owner = REUSED ? "" : "Runner " + ProcessHandle.current().pid();
        return String.join("\n", command()) + '\n' + options + '\n' + resourcePackVersion() + '\n' + owner;
    }

    private List<String> command() {
        var command = new ArrayList<>(List.of(
                System.getProperty("java.home") + "/bin/java", "-XX:StackShadowPages=32",
                "-Djava.security.properties=java.security",
                "-cp", System.getProperty("java.class.path"), QueryServer.class.getName(),
                "--username", player, "--accessToken", "", "--version", "", "--offlineDeveloperMode"));
        if (System.getProperty("os.name").startsWith("Mac")) command.add(1, "-XstartOnFirstThread");
        if (resourcePack != null) {
            command.addAll(List.of("--resourcePackDir", Path.of(resourcePack).getParent().toString()));
        }
        return command;
    }

    private String resourcePackVersion() throws IOException {
        if (resourcePack == null) return "";

        try (var files = Files.walk(Path.of(resourcePack))) {
            return files.map(file -> file + " " + file.toFile().lastModified())
                    .sorted()
                    .collect(Collectors.joining("\n"));
        } catch (UncheckedIOException e) {
            throw e.getCause();
        }
    }
}
