package gg.maul.gametest.runner;

import gg.maul.gametest.game.QueryServer;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.time.Duration;

final class Connection implements AutoCloseable {
    private static final Duration HANDSHAKE_TIMEOUT = Duration.ofSeconds(10);

    private final Socket socket;
    private final ObjectOutputStream queries;
    private final ObjectInputStream results;

    private Connection(Socket socket, String token) throws IOException {
        this.socket = socket;
        queries = new ObjectOutputStream(socket.getOutputStream());
        queries.writeUTF(token);
        queries.flush();

        socket.setSoTimeout((int) HANDSHAKE_TIMEOUT.toMillis());
        results = new ObjectInputStream(socket.getInputStream());
        socket.setSoTimeout(0);
    }

    static Connection open(String address) throws IOException {
        var parts = address.split(" ");
        var socket = new Socket(InetAddress.getLoopbackAddress(), Integer.parseInt(parts[0]));
        try {
            return new Connection(socket, parts[1]);
        } catch (IOException e) {
            socket.close();
            throw e;
        }
    }

    Object send(Object query) throws IOException, ClassNotFoundException {
        queries.writeObject(query);
        queries.flush();
        return results.readObject();
    }

    void stopGame() throws IOException {
        queries.writeObject(QueryServer.STOP);
        close();
    }

    @Override
    public void close() throws IOException {
        try (socket) {
            socket.shutdownOutput();
            socket.getInputStream().readAllBytes();
        }
    }
}
