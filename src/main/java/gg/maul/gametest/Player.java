package gg.maul.gametest;

import gg.maul.gametest.runner.Client;
import gg.maul.gametest.runner.Clients;
import java.io.IOException;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.main.GameConfig;
import net.minecraft.client.quickplay.QuickPlay;

public final class Player {
    public final Controls controls;
    public final Screen screen;

    private final Client client;

    public Player(String name) throws IOException {
        client = Clients.connect(name);
        controls = new Controls(client);
        screen = new Screen(client);
    }

    public void connect(String address) {
        client.run(game -> QuickPlay.connect(game, new GameConfig.QuickPlayMultiplayerData(address), null));

        client.waitUntil(game -> {
            if (game.player == null || game.gui.screen() != null) return false;

            game.gui.toastManager().clear();
            return true;
        });
    }

    public void chat(String message) {
        controls.press("t");
        controls.type(message);
        controls.press("enter");
    }

    public Status status() {
        return waitForStatus(_ -> true);
    }

    public Status waitForStatus(Predicate<Status> expected) {
        return client.waitFor(
                game -> game.player == null ? null : Status.of(game.player),
                expected,
                game -> game.player == null ? List.of() : List.of(Status.of(game.player).toString()));
    }
}
