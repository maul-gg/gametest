package gg.maul.gametest.game.text;

import gg.maul.gametest.ScreenArea;
import gg.maul.gametest.game.Reflection;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;

public final class ScreenTexts {
    private ScreenTexts() {}

    public static List<String> findAll(Minecraft game) {
        var texts = new ArrayList<DrawnText>();
        if (game.level != null) texts.addAll(TextCapture.capture(game, game.gui.hud::extractRenderState));
        texts.addAll(findInMenu(game));

        var lines = new ArrayList<>(lines(texts));
        if (game.level != null) lines.addAll(WorldTexts.find(game));
        return lines;
    }

    public static List<String> find(Minecraft game, ScreenArea area) {
        if (game.level == null && area != ScreenArea.OPEN_MENU) return List.of();

        return switch (area) {
            case CHAT -> ChatTexts.find(game);
            case CHAT_INPUT -> findInChatInput(game);
            case SIDEBAR -> findInHud(game, "extractScoreboardSidebar");
            case TITLE -> findInHud(game, "extractTitle");
            case ACTION_BAR -> findInHud(game, "extractOverlayMessage");
            case BOSS_BAR -> findInHud(game, "extractBossOverlay");
            case TAB_LIST -> findInTabList(game);
            case HOTBAR -> findInHud(game, "extractHotbarAndDecorations");
            case OPEN_MENU -> game.gui.screen() instanceof ChatScreen ? List.of() : lines(findInMenu(game));
            case WORLD -> WorldTexts.find(game);
        };
    }

    public static Optional<String> findNext(Minecraft game, ScreenArea area, String text) {
        if (area == ScreenArea.CHAT) return ChatTexts.findNext(game, text);

        return find(game, area).stream().filter(line -> line.contains(text)).findFirst();
    }

    public static List<DrawnText> findInMenu(Minecraft game) {
        var screen = game.gui.screen();
        if (screen == null) return List.of();

        return TextCapture.capture(game, screen::extractRenderStateWithTooltipAndSubtitles);
    }

    private static List<String> findInChatInput(Minecraft game) {
        if (!(game.gui.screen() instanceof ChatScreen chat)) return List.of();

        EditBox input = Reflection.read(ChatScreen.class, "input", chat);
        CommandSuggestions suggestions = Reflection.read(ChatScreen.class, "commandSuggestions", chat);

        var texts = new ArrayList<>(List.of(input.getValue()));
        texts.addAll(lines(TextCapture.capture(game, suggestions::extractRenderState)));
        return texts;
    }

    private static List<String> findInHud(Minecraft game, String extraction) {
        return lines(TextCapture.capture(game, graphics ->
                Reflection.call(Hud.class, extraction, game.gui.hud, graphics)));
    }

    private static List<String> findInTabList(Minecraft game) {
        var key = game.options.keyPlayerList;
        var wasDown = key.isDown();
        key.setDown(true);
        try {
            return lines(TextCapture.capture(game, game.gui.hud.getTabList()::extractRenderState));
        } finally {
            key.setDown(wasDown);
        }
    }

    private static List<String> lines(List<DrawnText> texts) {
        return texts.stream().map(DrawnText::text).distinct().toList();
    }
}
