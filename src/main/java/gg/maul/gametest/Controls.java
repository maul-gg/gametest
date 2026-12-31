package gg.maul.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import gg.maul.gametest.runner.Client;
import java.time.Duration;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonInfo;
import org.lwjgl.sdl.SDLKeyboard;

public final class Controls {
    private final Client client;

    Controls(Client client) {
        this.client = client;
    }

    public void click(Position position) {
        moveMouse(position);
        press("mouse.left");
    }

    public void moveMouse(Position position) {
        client.run(game -> game.mouseHandler.onMove(game.getWindow().handle(), position.x(), position.y(), 0, 0));
        client.waitForTick();
    }

    public void press(String key) {
        hold(key, Duration.ZERO);
    }

    public void hold(String key, Duration duration) {
        sendInput(key, InputConstants.PRESS);
        client.waitForTick();
        Client.pause(duration);
        sendInput(key, InputConstants.RELEASE);
    }

    public void type(String text) {
        client.waitUntil(game -> {
            if (game.gui.screen() == null) return false;

            game.keyboardHandler.textInput(game.getWindow().handle(), text);
            return true;
        });
    }

    public void walk(Direction direction, Duration duration) {
        hold(direction.key(), duration);
    }

    public void turnTo(float yaw, float pitch) {
        client.waitUntil(game -> {
            if (game.player == null) return false;

            game.player.absSnapRotationTo(yaw, pitch);
            return true;
        });
        client.waitForTick();
    }

    private void sendInput(String name, int event) {
        client.run(game -> {
            var window = game.getWindow().handle();
            if (name.startsWith("mouse")) {
                var button = requireKey("key." + name);
                game.mouseHandler.onButton(window, new MouseButtonInfo(button, 0), event);
            } else {
                var key = requireKey("key.keyboard." + name);
                var keycode = SDLKeyboard.SDL_GetKeyFromScancode(key, (short) 0, false);
                game.keyboardHandler.keyPress(window, event, new KeyEvent(key, keycode, 0, false));
            }
        });
    }

    private static int requireKey(String name) {
        try {
            return InputConstants.getKey(name).getValue();
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("There is no key named " + name, e);
        }
    }
}
