package gg.maul.gametest.runner;

import gg.maul.gametest.game.Action;
import gg.maul.gametest.game.Query;
import gg.maul.gametest.game.Screenshots;
import gg.maul.gametest.game.text.ScreenTexts;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.client.gui.screens.DisconnectedScreen;

public final class Client {
    private static final Duration TIMEOUT = Duration.ofSeconds(15);

    private final GameProcess game;
    private final Connection connection;
    private final Path output;

    Client(String player, Path output) throws IOException {
        this.output = output;
        game = new GameProcess(player);
        connection = game.connect();
    }

    public void run(Action action) {
        query(game -> {
            action.run(game);
            return null;
        });
    }

    @SuppressWarnings("unchecked")
    public <T> T query(Query<T> query) {
        try {
            var result = connection.send(query);
            if (result instanceof Exception failure) throw new IllegalStateException(failure);
            return (T) result;
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("The game has closed", e);
        }
    }

    public void waitUntil(Query<Boolean> condition) {
        waitFor(condition, done -> done, ScreenTexts::findAll);
    }

    public <T> T waitFor(Query<T> query, Predicate<T> condition, Query<List<String>> shown) {
        return waitFor("Timed out", query, condition, shown);
    }

    public <T> T waitForText(String text, Query<Optional<T>> query, Query<List<String>> shown) {
        var problem = "Timed out waiting for \"" + text + '"';
        return waitFor(problem, game -> query.run(game).orElse(null), _ -> true, shown);
    }

    public void waitForTick() {
        var tick = query(game -> game.gui.hud.getGuiTicks());
        while (query(game -> game.gui.hud.getGuiTicks()).equals(tick)) pause(Duration.ofMillis(5));
    }

    public void takeScreenshot(String title) {
        waitForTick();

        var file = output.resolve(title + ".png").toFile();
        run(game -> Screenshots.save(game, file));
        waitUntil(_ -> file.exists());
    }

    public static void pause(Duration duration) {
        try {
            Thread.sleep(duration);
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }

    void saveFailure() throws IOException {
        Files.createDirectories(output);
        game.saveLog(output.resolve("failure.log"));
        takeScreenshot("failure");
    }

    void close() {
        try {
            connection.close();
        } catch (IOException _) {}
    }

    private <T> T waitFor(String problem, Query<T> query, Predicate<T> condition, Query<List<String>> shown) {
        var end = System.nanoTime() + TIMEOUT.toNanos();
        while (System.nanoTime() < end) {
            var disconnected = query(game -> game.gui.screen() instanceof DisconnectedScreen);
            var result = query(query);
            if (result != null && condition.test(result)) return result;
            if (disconnected) throw failure("Disconnected", ScreenTexts::findAll);

            waitForTick();
        }

        throw failure(problem, shown);
    }

    private IllegalStateException failure(String problem, Query<List<String>> shown) {
        var lines = String.join("\n", query(shown));
        return new IllegalStateException(problem + ", found" + (lines.isBlank() ? " nothing" : ":\n" + lines));
    }
}
