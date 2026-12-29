package gg.maul.gametest;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

final class VisibleTexts {
    private VisibleTexts() {}

    static List<VisibleText> find(Minecraft game) {
        var texts = new ArrayList<VisibleText>();
        if (game.level != null) game.gui.hud.extractRenderState(createGraphics(game, texts));
        texts.addAll(findOnScreen(game));
        return texts;
    }

    static List<VisibleText> findOnScreen(Minecraft game) {
        var texts = new ArrayList<VisibleText>();
        var screen = game.gui.screen();
        if (screen != null) screen.extractRenderStateWithTooltipAndSubtitles(createGraphics(game, texts));
        return texts;
    }

    private static GuiGraphicsExtractor createGraphics(Minecraft game, List<VisibleText> texts) {
        var state = new GuiRenderState() {
            @Override
            public void addText(GuiTextRenderState state) {
                var line = new StringBuilder();
                text(state).accept((_, _, character) -> {
                    line.appendCodePoint(character);
                    return true;
                });
                if (state.bounds() != null) texts.add(new VisibleText(line.toString(), state.bounds()));
            }
        };

        var mouseX = (int) game.mouseHandler.getScaledXPos(game.getWindow());
        var mouseY = (int) game.mouseHandler.getScaledYPos(game.getWindow());

        return new GuiGraphicsExtractor(game, state, mouseX, mouseY) {
            @Override
            public void itemDecorations(Font font, ItemStack item, int x, int y, String count) {
                super.itemDecorations(font, item, x, y, count);
                var area = new ScreenRectangle(x, y, 16, 16).transformMaxBounds(pose());
                texts.add(new VisibleText(item.getHoverName().getString(), area));
            }
        };
    }

    private static FormattedCharSequence text(GuiTextRenderState state) {
        try {
            var text = GuiTextRenderState.class.getDeclaredField("text");
            text.setAccessible(true);
            return (FormattedCharSequence) text.get(state);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
