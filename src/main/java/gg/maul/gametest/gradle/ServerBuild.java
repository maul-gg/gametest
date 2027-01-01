package gg.maul.gametest.gradle;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;
import org.gradle.api.GradleException;
import org.gradle.tooling.CancellationTokenSource;
import org.gradle.tooling.GradleConnectionException;
import org.gradle.tooling.GradleConnector;
import org.gradle.tooling.ProjectConnection;
import org.gradle.tooling.ResultHandler;

final class ServerBuild implements AutoCloseable {
    private static final Duration START_TIMEOUT = Duration.ofMinutes(5);

    private final ProjectConnection gradle;
    private final List<String> readyTexts;
    private final Path log;
    private final OutputStream output;
    private final CancellationTokenSource cancellation = GradleConnector.newCancellationTokenSource();
    private final CompletableFuture<Void> stopped = new CompletableFuture<>();

    private ServerBuild(ProjectConnection gradle, List<String> readyTexts, Path log) throws IOException {
        this.gradle = gradle;
        this.readyTexts = readyTexts;
        this.log = log;
        output = Files.newOutputStream(log);
    }

    static ServerBuild start(
            File gradleHome, File project, List<String> tasks, List<String> readyTexts, Path log) throws IOException {
        Files.createDirectories(log.getParent());
        var gradle = GradleConnector.newConnector().useInstallation(gradleHome).forProjectDirectory(project).connect();
        var build = new ServerBuild(gradle, readyTexts, log);
        build.run(tasks);
        return build;
    }

    void waitUntilReady() throws IOException, InterruptedException {
        var end = System.nanoTime() + START_TIMEOUT.toNanos();
        while (!isReady()) {
            if (stopped.isDone() || System.nanoTime() > end) {
                throw new GradleException("The servers have not started, see " + log);
            }
            Thread.sleep(100);
        }
    }

    @Override
    public void close() throws IOException {
        cancellation.cancel();
        stopped.join();
        gradle.close();
        output.close();
    }

    private void run(List<String> tasks) {
        gradle.newBuild()
                .forTasks(tasks.toArray(String[]::new))
                .withArguments("-Pgametest", "--parallel")
                .setStandardOutput(output)
                .setStandardError(output)
                .withCancellationToken(cancellation.token())
                .run(new ResultHandler<>() {
                    @Override
                    public void onComplete(Void result) {
                        stopped.complete(null);
                    }

                    @Override
                    public void onFailure(GradleConnectionException failure) {
                        stopped.complete(null);
                    }
                });
    }

    private boolean isReady() throws IOException {
        var printed = Files.readString(log);
        return readyTexts.stream().allMatch(text ->
                printed.split(Pattern.quote(text), -1).length > Collections.frequency(readyTexts, text));
    }
}
