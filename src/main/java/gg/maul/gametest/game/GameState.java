package gg.maul.gametest.game;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

record GameState(String options) {
    private static final Path OPTIONS = Path.of("options.txt");
    private static final Path SERVER_LIST = Path.of("servers.dat");

    static GameState save(Minecraft game) throws IOException {
        game.options.save();
        return new GameState(Files.readString(OPTIONS));
    }

    void restore(Minecraft game) throws IOException {
        KeyMapping.releaseAll();
        game.disconnectFromWorld(Component.empty());
        game.gui.setScreen(new TitleScreen());
        game.gui.hud.getChat().discardDraft();
        if (game.gui.hud.isHidden()) game.gui.hud.toggle();
        game.mouseHandler.onMove(game.getWindow().handle(), 0, 0, 0, 0);

        Files.writeString(OPTIONS, options);
        game.options.load();
        game.options.setCameraType(CameraType.FIRST_PERSON);
        Files.deleteIfExists(SERVER_LIST);
    }
}
