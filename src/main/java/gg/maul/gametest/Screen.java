package gg.maul.gametest;

import gg.maul.gametest.game.text.DrawnText;
import gg.maul.gametest.game.text.ScreenTexts;
import gg.maul.gametest.runner.Client;
import java.util.List;
import net.minecraft.client.Minecraft;

public final class Screen {
    private final Client client;

    Screen(Client client) {
        this.client = client;
    }

    public String waitFor(ScreenArea area, String text) {
        return client.waitForText(
                text,
                game -> ScreenTexts.findNext(game, area, text),
                game -> ScreenTexts.find(game, area));
    }

    public String visibleText(ScreenArea area) {
        return client.query(game -> String.join("\n", ScreenTexts.find(game, area)));
    }

    public Position positionOf(String text) {
        return client.waitForText(text, game -> {
            var matches = findMatches(game, text);
            return matches.stream()
                    .filter(match -> match.text().equals(matches.getFirst().text()))
                    .reduce((_, last) -> last)
                    .map(match -> position(game, match, text));
        }, ScreenTexts::findAll);
    }

    public Position positionOf(String text, int number) {
        return client.waitForText(text, game -> findMatches(game, text).stream()
                .skip(number - 1)
                .findFirst()
                .map(match -> position(game, match, text)), ScreenTexts::findAll);
    }

    public void takeScreenshot(String title) {
        client.takeScreenshot(title);
    }

    private static List<DrawnText> findMatches(Minecraft game, String text) {
        return ScreenTexts.findInMenu(game).stream().filter(line -> line.text().contains(text)).toList();
    }

    private static Position position(Minecraft game, DrawnText line, String text) {
        var area = line.area();
        var textStart = game.font.width(line.text().substring(0, line.text().indexOf(text)));
        var x = Math.min(area.left() + 1 + textStart, area.right() - 1);
        var y = area.top() + 4;

        var scale = game.getWindow().getGuiScale();
        return new Position((int) (x * scale), (int) (y * scale));
    }
}
