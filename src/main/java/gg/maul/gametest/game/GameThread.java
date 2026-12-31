package gg.maul.gametest.game;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LoadingOverlay;

final class GameThread {
    private GameThread() {}

    static <T> T run(Query<T> query) throws InterruptedException, ExecutionException, TimeoutException {
        while (Minecraft.getInstance() == null || !Minecraft.getInstance().isGameLoadFinished()) Thread.sleep(50);

        var game = Minecraft.getInstance();
        while (!submit(game, () -> isLoaded(game))) Thread.sleep(50);
        return submit(game, () -> query.run(game));
    }

    private static <T> T submit(Minecraft game, Callable<T> callable)
            throws InterruptedException, ExecutionException, TimeoutException {
        var task = new FutureTask<>(callable);
        for (var attempt = 0; attempt < 300; attempt++) {
            game.execute(task);
            try {
                return task.get(100, TimeUnit.MILLISECONDS);
            } catch (TimeoutException _) {}
        }
        throw new TimeoutException("The game has not responded for 30 seconds");
    }

    private static boolean isLoaded(Minecraft game) {
        if (game.gui.overlay() instanceof LoadingOverlay overlay && isFadingOut(overlay)) game.gui.setOverlay(null);
        return game.gui.overlay() == null;
    }

    private static boolean isFadingOut(LoadingOverlay overlay) {
        long start = Reflection.read(LoadingOverlay.class, "fadeOutStart", overlay);
        return start != -1;
    }
}
