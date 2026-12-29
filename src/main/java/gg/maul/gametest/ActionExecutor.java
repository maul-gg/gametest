package gg.maul.gametest;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.main.Main;

final class ActionExecutor {
    static void main(String[] arguments) throws IOException {
        var results = new ObjectOutputStream(System.out);
        results.flush();
        System.setOut(System.err);

        new Thread(() -> executeAll(results)).start();
        Main.main(arguments);
        System.exit(1);
    }

    private static void executeAll(ObjectOutputStream results) {
        try (var actions = new ObjectInputStream(System.in)) {
            while (true) {
                results.writeObject(execute((Action<?>) actions.readObject()));
                results.flush();
            }
        } catch (EOFException e) {
            Runtime.getRuntime().halt(0);
        } catch (Throwable e) {
            e.printStackTrace();
            Runtime.getRuntime().halt(1);
        }
    }

    private static Object execute(Action<?> action) throws InterruptedException {
        while (!isLoaded(Minecraft.getInstance())) Thread.sleep(50);

        var game = Minecraft.getInstance();
        try {
            return game.submit(() -> (Object) action.apply(game)).get(30, TimeUnit.SECONDS);
        } catch (ExecutionException | TimeoutException e) {
            return e;
        }
    }

    private static boolean isLoaded(Minecraft game) {
        return game != null && game.isGameLoadFinished() && game.gui.overlay() == null;
    }
}
