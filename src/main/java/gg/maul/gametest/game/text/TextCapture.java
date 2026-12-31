package gg.maul.gametest.game.text;

import gg.maul.gametest.game.Reflection;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

final class TextCapture {
    private final List<DrawnText> texts = new ArrayList<>();

    private TextCapture() {}

    static List<DrawnText> capture(Minecraft game, Consumer<GuiGraphicsExtractor> drawing) {
        var capture = new TextCapture();
        drawing.accept(capture.createGraphics(game));
        return capture.texts;
    }

    static String toString(FormattedCharSequence text) {
        var line = new StringBuilder();
        text.accept((_, _, character) -> {
            line.appendCodePoint(character);
            return true;
        });
        return line.toString();
    }

    private GuiGraphicsExtractor createGraphics(Minecraft game) {
        var mouseX = (int) game.mouseHandler.getScaledXPos(game.getWindow());
        var mouseY = (int) game.mouseHandler.getScaledYPos(game.getWindow());

        return new GuiGraphicsExtractor(game, createState(), mouseX, mouseY) {
            @Override
            public void itemDecorations(Font font, ItemStack item, int x, int y, String count) {
                super.itemDecorations(font, item, x, y, count);
                var area = new ScreenRectangle(x, y, 16, 16).transformMaxBounds(pose());
                texts.add(new DrawnText(item.getHoverName().getString(), area));
            }
        };
    }

    private GuiRenderState createState() {
        return new GuiRenderState() {
            @Override
            public void addText(GuiTextRenderState state) {
                FormattedCharSequence text = Reflection.read(GuiTextRenderState.class, "text", state);
                if (state.bounds() != null) texts.add(new DrawnText(TextCapture.toString(text), state.bounds()));
            }
        };
    }
}
