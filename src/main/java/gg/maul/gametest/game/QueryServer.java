package gg.maul.gametest.game;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;
import net.minecraft.client.main.Main;

public final class QueryServer {
    public static final String STOP = "stop";

    private static final Duration IDLE_TIMEOUT = Duration.ofMinutes(10);

    private final ServerSocket socket;
    private final String token = UUID.randomUUID().toString();

    private QueryServer() throws IOException {
        socket = new ServerSocket(0, 1, InetAddress.getLoopbackAddress());
        socket.setSoTimeout((int) IDLE_TIMEOUT.toMillis());
    }

    static void main(String[] arguments) throws IOException {
        var server = new QueryServer();
        System.out.println(server.socket.getLocalPort() + " " + server.token);
        System.setOut(System.err);

        new Thread(server::serveAll, "Game test queries").start();
        Main.main(arguments);
        System.exit(1);
    }

    private void serveAll() {
        try {
            while (true) {
                try (var runner = socket.accept()) {
                    serve(runner);
                }
            }
        } catch (SocketTimeoutException _) {
            Runtime.getRuntime().halt(0);
        } catch (Throwable e) {
            e.printStackTrace();
            Runtime.getRuntime().halt(1);
        }
    }

    private void serve(Socket runner) throws Exception {
        var queries = new ObjectInputStream(runner.getInputStream());
        if (!queries.readUTF().equals(token)) return;

        var results = new ObjectOutputStream(runner.getOutputStream());
        results.flush();

        var initialState = GameThread.run(GameState::save);
        try {
            while (true) {
                var query = queries.readObject();
                if (query.equals(STOP)) Runtime.getRuntime().halt(0);

                results.writeObject(answer((Query<?>) query));
                results.flush();
            }
        } catch (EOFException | SocketException _) {}

        GameThread.run(game -> {
            initialState.restore(game);
            return null;
        });
    }

    private static Object answer(Query<?> query) throws InterruptedException, TimeoutException {
        try {
            return GameThread.run(query);
        } catch (ExecutionException e) {
            return e;
        }
    }
}
