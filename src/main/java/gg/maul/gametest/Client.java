package gg.maul.gametest;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

final class Client {
    private final Path log;
    private final ObjectOutputStream actions;
    private final ObjectInputStream results;

    private Client(Process game, Path log) throws IOException {
        this.log = log;
        actions = new ObjectOutputStream(game.getOutputStream());
        results = new ObjectInputStream(game.getInputStream());
    }

    static Client start(String name) throws IOException {
        var directory = Files.createDirectories(Path.of(System.getenv("GAMETEST_OUTPUT_DIRECTORY"), name));
        Files.deleteIfExists(directory.resolve("servers.dat"));
        Files.writeString(directory.resolve("options.txt"), System.getenv("GAMETEST_OPTIONS"));
        Files.writeString(directory.resolve("java.security"), "jdk.jar.disabledAlgorithms=RSA");

        var command = new ArrayList<>(List.of(
                System.getProperty("java.home") + "/bin/java", "-XX:StackShadowPages=32",
                "-Djava.security.properties=java.security",
                "-cp", System.getProperty("java.class.path"), ActionExecutor.class.getName(),
                "--username", name, "--accessToken", "", "--version", "", "--offlineDeveloperMode",
                "--resourcePackDir", System.getenv("GAMETEST_RESOURCE_PACK_DIRECTORY")));
        if (System.getProperty("os.name").startsWith("Mac")) command.add(1, "-XstartOnFirstThread");

        var log = directory.resolve("log.txt");
        var builder = new ProcessBuilder(command).directory(directory.toFile()).redirectError(log.toFile());
        builder.environment().put("SDL_VIDEO_DRIVER", "offscreen");

        return new Client(builder.start(), log);
    }

    @SuppressWarnings("unchecked")
    <T> T run(Action<T> action) {
        try {
            actions.writeObject(action);
            actions.flush();

            var result = results.readObject();
            if (result instanceof Exception failure) throw new IllegalStateException(failure);
            return (T) result;
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("The game has closed, see " + log, e);
        }
    }
}
