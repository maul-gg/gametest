package gg.maul.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.main.GameConfig;
import net.minecraft.client.quickplay.QuickPlay;
import org.lwjgl.sdl.SDLKeyboard;

public final class Player {
    private final Client client;

    public Player(String name) throws IOException {
        client = Client.start(name);
    }

    public void join(String address) {
        run(game -> {
            QuickPlay.connect(game, new GameConfig.QuickPlayMultiplayerData(address), null);
            return null;
        });

        await("the server", game -> {
            if (game.player == null || game.gui.screen() != null) return Optional.empty();

            game.gui.toastManager().clear();
            return Optional.of(true);
        });
    }

    public void chat(String message) {
        press("t");
        type(message);
        press("enter");
    }

    public void type(String text) {
        await("a screen to type in", game -> {
            if (game.gui.screen() == null) return Optional.empty();

            game.keyboardHandler.textInput(game.getWindow().handle(), text);
            return Optional.of(true);
        });
    }

    public void press(String key) {
        press(key, Duration.ZERO);
    }

    public void press(String key, Duration duration) {
        sendInput(key, InputConstants.PRESS);
        pause(duration);
        sendInput(key, InputConstants.RELEASE);
    }

    public void click(String text) {
        hover(text);
        press("mouse.left");
    }

    public void click(String text, int number) {
        hover(text, number);
        press("mouse.left");
    }

    public void hover(String text) {
        await('"' + text + '"', game -> {
            var matches = findOnScreen(game, text);
            if (matches.isEmpty()) return Optional.empty();

            var line = matches.getFirst().text();
            var last = matches.stream().filter(match -> match.text().equals(line)).toList().getLast();
            return Optional.of(moveMouse(game, last, text));
        });
    }

    public void hover(String text, int number) {
        await('"' + text + "\" number " + number, game -> findOnScreen(game, text).stream()
                .skip(number - 1)
                .findFirst()
                .map(match -> moveMouse(game, match, text)));
    }

    public String waitFor(String text) {
        return await('"' + text + '"', game -> VisibleTexts.find(game).stream()
                .map(VisibleText::text)
                .filter(line -> line.contains(text))
                .findFirst());
    }

    public String visibleText() {
        return run(game -> VisibleTexts.find(game).stream()
                .map(VisibleText::text)
                .distinct()
                .collect(Collectors.joining("\n")));
    }

    public void takeScreenshot(String name) {
        var file = new File("screenshots", name + ".png");
        run(game -> {
            Screenshots.save(game, file);
            return null;
        });

        await("the screenshot", _ -> file.exists() ? Optional.of(true) : Optional.empty());
    }

    private static List<VisibleText> findOnScreen(Minecraft game, String text) {
        return VisibleTexts.findOnScreen(game).stream().filter(line -> line.text().contains(text)).toList();
    }

    private static boolean moveMouse(Minecraft game, VisibleText line, String text) {
        var area = line.area();
        var window = game.getWindow();
        var textStart = game.font.width(line.text().substring(0, line.text().indexOf(text)));
        var x = Math.min(area.left() + 1 + textStart, area.right() - 1);
        var y = area.top() + 4;

        game.mouseHandler.onMove(window.handle(), x * window.getGuiScale(), y * window.getGuiScale(), 0, 0);
        return true;
    }

    private void sendInput(String name, int event) {
        run(game -> {
            var window = game.getWindow().handle();
            if (name.startsWith("mouse")) {
                var button = requireKey("key." + name);
                game.mouseHandler.onButton(window, new MouseButtonInfo(button, 0), event);
            } else {
                var key = requireKey("key.keyboard." + name);
                var keycode = SDLKeyboard.SDL_GetKeyFromScancode(key, (short) 0, false);
                game.keyboardHandler.keyPress(window, event, new KeyEvent(key, keycode, 0, false));
            }
            return null;
        });
    }

    private static int requireKey(String name) {
        try {
            return InputConstants.getKey(name).getValue();
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("There is no key named " + name, e);
        }
    }

    private <T> T await(String what, Action<Optional<T>> action) {
        var end = System.nanoTime() + Duration.ofSeconds(15).toNanos();
        while (System.nanoTime() < end) {
            var result = run(game -> action.apply(game).orElse(null));
            if (result != null) return result;
        }

        throw new IllegalStateException("Waited too long for " + what + ", but the screen shows:\n" + visibleText());
    }

    private <T> T run(Action<T> action) {
        var result = client.run(action);
        pause(Duration.ofMillis(100));
        return result;
    }

    private static void pause(Duration duration) {
        try {
            Thread.sleep(duration);
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }
}
