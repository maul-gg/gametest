package gg.maul.gametest.runner;

import java.io.IOException;
import java.util.Map;
import java.util.TreeMap;

public final class Clients {
    private static final Map<String, Client> CLIENTS = new TreeMap<>();

    private Clients() {}

    public static synchronized Client connect(String player) throws IOException {
        var client = CLIENTS.get(player);
        if (client == null) {
            client = new Client(player, TestRunner.directory().resolve(player));
            CLIENTS.put(player, client);
        }
        return client;
    }

    static synchronized void saveFailures() {
        CLIENTS.forEach((player, client) -> {
            try {
                client.saveFailure();
            } catch (IOException | IllegalStateException e) {
                System.out.println("There is no complete record of " + player + ": " + e.getMessage());
            }
        });
    }

    static synchronized void closeAll() {
        CLIENTS.values().forEach(Client::close);
        CLIENTS.clear();
    }
}
